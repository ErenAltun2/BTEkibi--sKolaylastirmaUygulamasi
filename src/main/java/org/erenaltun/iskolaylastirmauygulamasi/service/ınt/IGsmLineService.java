package org.erenaltun.iskolaylastirmauygulamasi.service.ınt;

import org.erenaltun.iskolaylastirmauygulamasi.Dto.GenericResponse;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.GsmLineDto;
import org.erenaltun.iskolaylastirmauygulamasi.entity.GsmLine;

import java.util.List;

public interface IGsmLineService {
    List<GsmLineDto> AllGsmLines();
    GsmLineDto insertGsm(GsmLineDto dto); // String yerine DTO dönerse daha iyi olur
    GsmLineDto updateGsm(Long id, GsmLineDto dto);
    void deleteGsm(Long id);
    GsmLineDto findGsm(String number);
}
