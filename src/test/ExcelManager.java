package org.erenaltun.iskolaylastirmauygulamasi.service;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.erenaltun.iskolaylastirmauygulamasi.entity.Device;
import org.erenaltun.iskolaylastirmauygulamasi.entity.DeviceKategori;
import org.erenaltun.iskolaylastirmauygulamasi.entity.GsmLine;
import org.erenaltun.iskolaylastirmauygulamasi.entity.Person;
import org.erenaltun.iskolaylastirmauygulamasi.entity.Zimmet;
import org.erenaltun.iskolaylastirmauygulamasi.repository.DeviceRepository;
import org.erenaltun.iskolaylastirmauygulamasi.repository.GsmLineRepository;
import org.erenaltun.iskolaylastirmauygulamasi.repository.PersonRepository;
import org.erenaltun.iskolaylastirmauygulamasi.repository.ZimmetRepository;
import org.erenaltun.iskolaylastirmauygulamasi.service.ınt.IExcelManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExcelManager implements IExcelManager {

    private final DeviceRepository deviceRepository;
    private final PersonRepository personRepository;
    private final GsmLineRepository gsmLineRepository;
    private final ZimmetRepository zimmetRepository;
    private final EntityManager entityManager;

    // ══════════════════════════════════════════════════════
    // IMPORT
    // ══════════════════════════════════════════════════════

    @Transactional
    public void clearDatabaseForPostgreSQL() {
        entityManager.createNativeQuery(
                "TRUNCATE TABLE zimmet, gsm_line, device, person RESTART IDENTITY CASCADE"
        ).executeUpdate();
    }
    @Transactional
    public void importExcel(MultipartFile file) throws Exception {
        clearDatabaseForPostgreSQL();

        try (InputStream is = file.getInputStream();
             Workbook wb = WorkbookFactory.create(is)) {
            importPersoneller(wb.getSheet("ANK - Personel AD Bilgileri"));
            importCihazlarVeGsmHatlari(wb.getSheet("Ankara - Taşınabilir Cihazlar"));
            importSistemOdasi(wb.getSheet("SİSTEM ODASINA AİT"));
        }
    }

    @Override
    public void importPersoneller(Sheet sheet) {
        if (sheet == null) return;
        List<Person> list = new ArrayList<>();

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String ad = str(row, 5);
            if (ad == null || ad.isBlank()) continue;

            String tc = str(row, 1);

            if (tc != null && !tc.isBlank() &&
                    personRepository.findByTcKimlikNo(tc).isPresent()) {
                continue;
            }

            Person p = new Person();
            p.setAd(ad);
            p.setSoyad(str(row, 6));
            p.setTcKimlikNo(tc);
            // DÜZELTME 1: GSM Numarası artık Excel'den okunup kaydediliyor
            p.setGsmNo(str(row, 2));
            p.setKullaniciAdi(str(row, 3));
            p.setEposta(str(row, 4));
            p.setLokasyon(str(row, 7));
            p.setUnvan(str(row, 8));
            list.add(p);
        }
        personRepository.saveAll(list);
    }

    @Override
    public void importCihazlarVeGsmHatlari(Sheet sheet) {
        if (sheet == null) return;

        List<Device> devices = new ArrayList<>();
        List<GsmLine> gsmLines = new ArrayList<>();
        boolean gsmBolumu = false;

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            // GSM Bölümü Kontrolü
            if ("NUMARA".equals(str(row, 6))) {
                gsmBolumu = true;
                continue;
            }

            String donanimTipi = str(row, 1);
            if (donanimTipi == null || donanimTipi.isBlank()) continue;

            if (!gsmBolumu) {
                // TAŞINABİLİR CİHAZLAR
                Device d = new Device();
                d.setDonanimTipi(donanimTipi);
                d.setLokasyon(str(row, 2));
                d.setAgAdresi(str(row, 3));
                d.setDonanimAdresiKablolu(str(row, 4));
                d.setMakineAdi(str(row, 5));
                d.setSeriNumarasi(str(row, 6));
                d.setMarkasi(str(row, 7));
                d.setModeli(str(row, 8));
                d.setDestekAlinanTedarikci(str(row, 10));
                d.setOnay(str(row, 12));
                d.setKategori(DeviceKategori.TASINABILIR);

                // PERSONEL EŞLEŞTİRME
                String sorumluIsim = str(row, 9);
                if (sorumluIsim != null && !sorumluIsim.isBlank() &&
                        !sorumluIsim.toUpperCase().contains("YEDEK") &&
                        !sorumluIsim.toUpperCase().contains("SANTRAL")) {

                    Person personel = findPersonByName(sorumluIsim);

                    if (personel != null) {
                        // Sadece Zimmet objesi oluşturuyoruz.
                        // Unvanı device'a kopyalamıyoruz, personel nesnesinde zaten var!
                        Zimmet z = new Zimmet();
                        z.setPerson(personel);
                        z.setDevice(d);
                        z.setAktifMi(true);
                        z.setVerilmeTarihi(LocalDateTime.now());

                        if (d.getZimmetGecmisi() == null) d.setZimmetGecmisi(new ArrayList<>());
                        d.getZimmetGecmisi().add(z);
                    }
                }
                devices.add(d);
            } else {
                // GSM & DATA HATLARI
                GsmLine gsm = new GsmLine();
                gsm.setDonanimTipi(donanimTipi);
                gsm.setNumara(str(row, 6));    // col 6 → hat numarası
                gsm.setOperator(str(row, 7));  // col 7 → TURKCELL
                gsm.setTarife(str(row, 8));
                gsm.setOnay("ONAYLI");

                String gsmSorumlu = str(row, 9);
                if (gsmSorumlu != null && !gsmSorumlu.isBlank()) {
                    Person pGsm = findPersonByName(gsmSorumlu);
                    if (pGsm != null) gsm.setPerson(pGsm);
                }
                gsmLines.add(gsm);
            }
        }
        if (!devices.isEmpty()) deviceRepository.saveAll(devices);
        if (!gsmLines.isEmpty()) gsmLineRepository.saveAll(gsmLines);
    }

    private Person findPersonByName(String tamIsim) {
        if (tamIsim == null || tamIsim.isBlank()) return null;

        String[] parcalar = tamIsim.trim().split(" ");

        // Eğer sadece tek kelime varsa ad kabul et, soyadı boş bırak
        if (parcalar.length < 2) {
            return personRepository.findByAdIgnoreCaseAndSoyadIgnoreCase(tamIsim.trim(), "");
        }

        // En sondaki kelimeyi Soyad, geri kalan her şeyi Ad kabul et (Örn: "Eren Can Altun")
        String soyad = parcalar[parcalar.length - 1];
        String ad = tamIsim.replace(soyad, "").trim();

        return personRepository.findByAdIgnoreCaseAndSoyadIgnoreCase(ad, soyad);
    }

    public void importSistemOdasi(Sheet sheet) {
        if (sheet == null) return;
        List<Device> devices = new ArrayList<>();

        DeviceKategori mevcutKategori = DeviceKategori.SISTEM_ODASI_DEPO;

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String colA = str(row, 0);
            String colB = str(row, 1);

            if ("SİSTEM ODASINDA ÇALIŞANLAR".equals(colA)) {
                mevcutKategori = DeviceKategori.SISTEM_ODASI_AKTIF;
                continue;
            }

            if ("SIRA NO".equals(colA) || "İNVEST BARKOD".equals(colB)) continue;

            String cinsi = str(row, 2);
            if (cinsi == null || cinsi.isBlank()) continue;

            String seriNo = str(row, 6);

            if (seriNo != null && !seriNo.isBlank() &&
                    deviceRepository.existsBySeriNumarasi(seriNo)) {
                continue;
            }

            Device device = new Device();
            device.setKategori(mevcutKategori);
            device.setDonanimTipi(cinsi);
            device.setMarkasi(str(row, 3));
            device.setModeli(str(row, 4));
            device.setUrunKodu(str(row, 5));
            device.setSeriNumarasi(seriNo);
            device.setLokasyon(str(row, 7));
            if (colB != null && !colB.isBlank()) {
                device.setDestekAlinanTedarikci("İnvest Barkod: " + colB);
            }
            devices.add(device);
        }
        deviceRepository.saveAll(devices);
    }

    // ══════════════════════════════════════════════════════
    // EXPORT
    // ══════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    public byte[] exportInventoryToExcel() throws Exception {
        try (Workbook wb = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            CellStyle headerStyle = buildHeaderStyle(wb);
            CellStyle titleStyle  = buildTitleStyle(wb);

            exportCihazlarSheet(wb, headerStyle);
            exportPersonelSheet(wb, headerStyle);
            exportSistemOdasiSheet(wb, headerStyle, titleStyle);

            wb.write(out);
            return out.toByteArray();
        }
    }

    public void exportCihazlarSheet(Workbook wb, CellStyle headerStyle) {
        Sheet sheet = wb.createSheet("Ankara - Taşınabilir Cihazlar");

        String[] headers = {
                "", "Donanım Tipi", "Lokasyon", "Ağ Adresi", "Donanım Adresi -Kablolu",
                "Makine Adı", "Seri Numarası", "Markası", "Modeli", "Donanımın Sorumlusu",
                "Destek Alınan Tedarikçi Sözleşme Bilgileri (Bakım süresi, kapsamı vb.)",
                "Sorumlu Kişinin Unvanı",
                "Donanımın Kurum Tarafından Onaylı Olup Olmadığı Bilgisi", "Notlar"
        };
        writeHeaderRow(sheet, headerStyle, headers, 0);

        int rowNum = 1;
        for (Device d : deviceRepository.findByKategori(DeviceKategori.TASINABILIR)) {
            String sorumlu = "", sorumluUnvan = "", zimmetNot = "";

            // DÜZELTME 2: Santral ve Yedek cihazlar Export'ta boş çıkıyordu, düzeltildi
            // Cihaz ARIZALI veya KAYIP ise zimmet otomatik iade alınmıştır;
            // Excel'de sorumlu "YEDEK (DEPODA)", unvan cihazın durumu olarak yazılır.
            String cihazDurum = nullSafe(d.getDurum()).toUpperCase();
            boolean arızaliVeyaKayip = cihazDurum.equals("ARIZALI") || cihazDurum.equals("KAYIP");

            if (arızaliVeyaKayip) {
                sorumlu      = "YEDEK (DEPODA)";
                sorumluUnvan = cihazDurum; // "ARIZALI" veya "KAYIP"
            } else if (d.getZimmetGecmisi() != null && !d.getZimmetGecmisi().isEmpty()) {
                Zimmet aktif = d.getZimmetGecmisi().stream()
                        .filter(Zimmet::isAktifMi).findFirst().orElse(null);
                if (aktif != null && aktif.getPerson() != null) {
                    Person p = aktif.getPerson();
                    sorumlu      = (nullSafe(p.getAd()) + " " + nullSafe(p.getSoyad())).trim();
                    sorumluUnvan = nullSafe(p.getUnvan());
                    zimmetNot    = nullSafe(aktif.getNotlar());
                } else {
                    sorumlu = "YEDEK (DEPODA)";
                }
            } else {
                if (d.getDonanimTipi() != null && d.getDonanimTipi().toUpperCase().contains("TELEFON")) {
                    sorumlu = "SANTRAL";
                } else {
                    sorumlu = "YEDEK (DEPODA)";
                }
            }

            Row row = sheet.createRow(rowNum++);
            row.createCell(1).setCellValue(nullSafe(d.getDonanimTipi()));
            row.createCell(2).setCellValue(nullSafe(d.getLokasyon()));
            row.createCell(3).setCellValue(nullSafe(d.getAgAdresi()));
            row.createCell(4).setCellValue(nullSafe(d.getDonanimAdresiKablolu()));
            row.createCell(5).setCellValue(nullSafe(d.getMakineAdi()));
            row.createCell(6).setCellValue(nullSafe(d.getSeriNumarasi()));
            row.createCell(7).setCellValue(nullSafe(d.getMarkasi()));
            row.createCell(8).setCellValue(nullSafe(d.getModeli()));
            row.createCell(9).setCellValue(sorumlu);
            row.createCell(10).setCellValue(nullSafe(d.getDestekAlinanTedarikci()));
            row.createCell(11).setCellValue(sorumluUnvan);
            row.createCell(12).setCellValue(nullSafe(d.getOnay()));
            row.createCell(13).setCellValue(zimmetNot);
        }

        // GSM hatları
        rowNum++;
        Row gsmHeaderRow = sheet.createRow(rowNum++);
        String[] gsmCols = {"", "", "", "", "", "", "NUMARA", "", "TARİFE", "AD SOYAD"};
        for (int i = 0; i < gsmCols.length; i++) {
            Cell c = gsmHeaderRow.createCell(i);
            c.setCellValue(gsmCols[i]);
            if (!gsmCols[i].isBlank()) c.setCellStyle(headerStyle);
        }
        int sira = 1;
        for (GsmLine gsm : gsmLineRepository.findAll()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(sira++);
            row.createCell(1).setCellValue(nullSafe(gsm.getDonanimTipi())); // GSM / DATA HATTI
            row.createCell(6).setCellValue(nullSafe(gsm.getNumara()));    // col 6 → numara
            row.createCell(7).setCellValue(nullSafe(gsm.getOperator()));  // col 7 → TURKCELL
            row.createCell(8).setCellValue(nullSafe(gsm.getTarife()));

            if (gsm.getPerson() != null) {
                row.createCell(9).setCellValue(
                        (nullSafe(gsm.getPerson().getAd()) + " " + nullSafe(gsm.getPerson().getSoyad())).trim());
            }

            // DÜZELTME: getNotlar yerine getOnay kullanıyoruz veya boş bırakıyoruz
            row.createCell(10).setCellValue(nullSafe(gsm.getOnay()));
        }

        sheet.setColumnWidth(0, 4 * 256);
        int[] widths = {20, 15, 18, 22, 20, 18, 15, 15, 22, 55, 25, 45, 35};
        for (int i = 0; i < widths.length; i++) sheet.setColumnWidth(i + 1, widths[i] * 256);
    }

    public void exportPersonelSheet(Workbook wb, CellStyle headerStyle) {
        Sheet sheet = wb.createSheet("ANK - Personel AD Bilgileri");

        String[] headers = {"SIRA NO", "TC KİMLİK NO", "GSM NO", "KULLANICI ADI",
                "E-POSTA ADRESİ", "ADI", "SOYADI", "LOKASYON", "UNVAN"};
        writeHeaderRow(sheet, headerStyle, headers, 0);

        int rowNum = 1;
        long s = 1;
        for (Person p : personRepository.findAll()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(s++);
            row.createCell(1).setCellValue(nullSafe(p.getTcKimlikNo()));
            // DÜZELTME 3: Personelin GSM numarası artık direkt tablodan çekiliyor
            row.createCell(2).setCellValue(nullSafe(p.getGsmNo()));
            row.createCell(3).setCellValue(nullSafe(p.getKullaniciAdi()));
            row.createCell(4).setCellValue(nullSafe(p.getEposta()));
            row.createCell(5).setCellValue(nullSafe(p.getAd()));
            row.createCell(6).setCellValue(nullSafe(p.getSoyad()));
            row.createCell(7).setCellValue(nullSafe(p.getLokasyon()));
            row.createCell(8).setCellValue(nullSafe(p.getUnvan()));
        }

        int[] widths = {10, 18, 15, 20, 30, 15, 15, 12, 25};
        for (int i = 0; i < widths.length; i++) sheet.setColumnWidth(i, widths[i] * 256);
    }

    public void exportSistemOdasiSheet(Workbook wb, CellStyle headerStyle, CellStyle titleStyle) {
        Sheet sheet = wb.createSheet("SİSTEM ODASINA AİT");

        String[] colHeaders = {"SIRA NO", "İNVEST\nBARKOD", "CİNSİ", "MARKA",
                "MODEL", "ÜRÜN KODU", "SERİ NUMARASI", "DURUMU"};
        int[] widths = {10, 16, 30, 20, 20, 18, 22, 30};

        int rowNum = 0;

        Row title1Row = sheet.createRow(rowNum++);
        Cell title1Cell = title1Row.createCell(0);
        title1Cell.setCellValue("SİSTEM ODASINA AİT  DEPODA BULUNAN CİHAZLAR");
        title1Cell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

        writeHeaderRow(sheet, headerStyle, colHeaders, rowNum++);

        long sira = 1;
        for (Device d : deviceRepository.findByKategori(DeviceKategori.SISTEM_ODASI_DEPO)) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(sira++);
            row.createCell(1).setCellValue(extractBarkod(d.getDestekAlinanTedarikci()));
            row.createCell(2).setCellValue(nullSafe(d.getDonanimTipi()));
            row.createCell(3).setCellValue(nullSafe(d.getMarkasi()));
            row.createCell(4).setCellValue(nullSafe(d.getModeli()));
            // DÜZELTME 4: Sistem odası ürün kodu artık Export'a yansıyor
            row.createCell(5).setCellValue(nullSafe(d.getUrunKodu()));
            row.createCell(6).setCellValue(nullSafe(d.getSeriNumarasi()));
            row.createCell(7).setCellValue(nullSafe(d.getLokasyon()));
        }

        rowNum += 2;

        Row title2Row = sheet.createRow(rowNum++);
        Cell title2Cell = title2Row.createCell(0);
        title2Cell.setCellValue("SİSTEM ODASINDA ÇALIŞANLAR");
        title2Cell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 7));

        writeHeaderRow(sheet, headerStyle, colHeaders, rowNum++);

        sira = 1;
        for (Device d : deviceRepository.findByKategori(DeviceKategori.SISTEM_ODASI_AKTIF)) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(sira++);
            row.createCell(1).setCellValue(extractBarkod(d.getDestekAlinanTedarikci()));
            row.createCell(2).setCellValue(nullSafe(d.getDonanimTipi()));
            row.createCell(3).setCellValue(nullSafe(d.getMarkasi()));
            row.createCell(4).setCellValue(nullSafe(d.getModeli()));
            // DÜZELTME 4: Sistem odası ürün kodu artık Export'a yansıyor
            row.createCell(5).setCellValue(nullSafe(d.getUrunKodu()));
            row.createCell(6).setCellValue(nullSafe(d.getSeriNumarasi()));
            row.createCell(7).setCellValue(nullSafe(d.getLokasyon()));
        }

        for (int i = 0; i < widths.length; i++) sheet.setColumnWidth(i, widths[i] * 256);
    }

    // ══════════════════════════════════════════════════════
    // HELPERS
    // ══════════════════════════════════════════════════════

    public void writeHeaderRow(Sheet sheet, CellStyle style, String[] headers, int rowIndex) {
        Row row = sheet.createRow(rowIndex);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(headers[i]);
            if (!headers[i].isBlank()) cell.setCellStyle(style);
        }
    }

    public String extractBarkod(String destekField) {
        if (destekField == null) return "";
        if (destekField.startsWith("İnvest Barkod: "))
            return destekField.replace("İnvest Barkod: ", "");
        return "";
    }

    public CellStyle buildHeaderStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setWrapText(true);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    public CellStyle buildTitleStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    public String str(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                double d = cell.getNumericCellValue();
                yield d == Math.floor(d) ? String.valueOf((long) d) : String.valueOf(d);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default      -> null;
        };
    }

    public String nullSafe(String s) { return s == null ? "" : s; }
}