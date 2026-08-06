package org.erenaltun.iskolaylastirmauygulamasi.Mapper;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.TasinabilirCihazlarDto;;
import org.erenaltun.iskolaylastirmauygulamasi.entity.Device;
import org.erenaltun.iskolaylastirmauygulamasi.entity.Zimmet;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DeviceMapper {

    // Artık parametre olarak Zimmet değil, DEVICE alıyoruz!
    @Mapping(source = "id", target = "id")
    @Mapping(source = "donanimTipi", target = "donanimTipi")
    @Mapping(source = "lokasyon", target = "lokasyon")
    @Mapping(source = "agAdresi", target = "agAdresi")
    @Mapping(source = "donanimAdresiKablolu", target = "donanimAdresiKablolu")
    @Mapping(source = "makineAdi", target = "makineAdi")
    @Mapping(source = "seriNumarasi", target = "seriNumarasi")
    @Mapping(source = "markasi", target = "markasi")
    @Mapping(source = "modeli", target = "modeli")
    @Mapping(source = "destekAlinanTedarikci", target = "destekAlinanTedarikci")
    @Mapping(source = "onay", target = "onay")


    @Mapping(target = "notlar", expression = "java(getAktifNot(device))")
    @Mapping(target = "sorumluKisi", expression = "java(getAktifSorumlu(device))")
    @Mapping(target = "sorumluKisiUnvan", expression = "java(getAktifUnvan(device))")
    @Mapping(target = "tcKimlikNo", expression = "java(getAktifTc(device))") // Yeni eklenen kural
    TasinabilirCihazlarDto toDto(Device device); // METOT İMZASI SADECE BURADA, EN ALTTA 1 KERE YAZILIR
    List<TasinabilirCihazlarDto> toDtoList(List<Device> devices);

    // --- YARDIMCI METOTLAR ---

    // 1. Cihazın geçmişi içinden sadece "AKTİF" olan zimmeti bulur
    default Zimmet getAktifZimmet(Device device) {
        if (device.getZimmetGecmisi() == null) return null;

        return device.getZimmetGecmisi().stream()
                .filter(Zimmet::isAktifMi) // Sadece şu an cihazı kullanan kişiyi bul
                .findFirst()
                .orElse(null);
    }

    // 2. Aktif zimmetin notunu getirir
    default String getAktifNot(Device device) {
        Zimmet z = getAktifZimmet(device);
        return (z != null && z.getNotlar() != null) ? z.getNotlar() : "";
    }

    // 3. Aktif zimmetin sahibinin Ad Soyadını getirir
    default String getAktifSorumlu(Device device) {
        Zimmet z = getAktifZimmet(device);
        if (z != null && z.getPerson() != null && z.getPerson().getAd() != null) {
            return z.getPerson().getAd() + " " + z.getPerson().getSoyad();
        }
        return "YEDEK";
    }

    // 4. Aktif zimmetin sahibinin unvanını getirir
    default String getAktifUnvan(Device device) {
        Zimmet z = getAktifZimmet(device);
        if (z != null && z.getPerson() != null && z.getPerson().getUnvan() != null) {
            return z.getPerson().getUnvan();
        }
        return "";
    }
    default String getAktifTc(Device device) {
        Zimmet z = getAktifZimmet(device);
        if (z != null && z.getPerson() != null && z.getPerson().getTcKimlikNo() != null) {
            return z.getPerson().getTcKimlikNo();
        }
        return "BİLİNMİYOR"; // veya "" bırakabilirsin
    }
}