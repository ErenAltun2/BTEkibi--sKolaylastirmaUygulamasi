package org.erenaltun.iskolaylastirmauygulamasi.Dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TasinabilirCihazlarDto {

    private Long id;

    private String donanimTipi;
    private String lokasyon;
    private String agAdresi;
    private String donanimAdresiKablolu;
    private String makineAdi;
    private String seriNumarasi;
    private String markasi;
    private String modeli;
    private String destekAlinanTedarikci;
    private String onay;
    private String notlar;
    private String urunKodu;
    private String kategori;

    // --- YENİ ALANLAR ---
    // "SAĞLAM", "ARIZALI" veya "KAYIP"
    // ARIZALI / KAYIP olunca ZimmetService.zimmetIadeByDeviceId otomatik çağrılır
    private String durum;

    // "YYYY-MM-DD" formatında tarih stringi
    // Frontend bugünün tarihiyle karşılaştırıp aktif/bitti/son Xg badge gösterir
    private String garantiBitisTarihi;
    // --------------------

    // Zimmet bilgileri (okuma için, yazma değil)
    private Long sorumluKisiId;
    private String sorumluKisi;
    private String sorumluKisiUnvan;
    private String tcKimlikNo;
}