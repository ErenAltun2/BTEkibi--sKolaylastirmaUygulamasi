package org.erenaltun.iskolaylastirmauygulamasi.Mapper;

import org.erenaltun.iskolaylastirmauygulamasi.Dto.GsmLineDto;
import org.erenaltun.iskolaylastirmauygulamasi.entity.GsmLine;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GsmLineMapper {

    @Mapping(source = "numara",       target = "hatNumarasi")
    @Mapping(source = "operator",     target = "operator")
    @Mapping(source = "donanimTipi",  target = "donanimTipi")
    @Mapping(source = "person.id",    target = "personId")
    @Mapping(target = "personAdSoyad", expression = "java(getAdSoyad(gsmLine))") // ← birleştirme
    GsmLineDto toDto(GsmLine gsmLine);

    @Mapping(source = "hatNumarasi", target = "numara")
    @Mapping(source = "operator",    target = "operator")
    @Mapping(source = "donanimTipi", target = "donanimTipi")
    @Mapping(target = "person",      ignore = true)
    GsmLine toEntity(GsmLineDto dto);

    List<GsmLineDto> toDtoList(List<GsmLine> gsmLines);

    // Ad + Soyad birleştirme yardımcı metodu
    default String getAdSoyad(GsmLine gsmLine) {
        if (gsmLine.getPerson() == null) return null;
        String ad    = gsmLine.getPerson().getAd()    != null ? gsmLine.getPerson().getAd()    : "";
        String soyad = gsmLine.getPerson().getSoyad() != null ? gsmLine.getPerson().getSoyad() : "";
        return (ad + " " + soyad).trim();
    }
}