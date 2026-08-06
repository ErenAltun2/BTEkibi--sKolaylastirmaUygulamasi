package org.erenaltun.iskolaylastirmauygulamasi.service.ınt;

import org.erenaltun.iskolaylastirmauygulamasi.Dto.TasinabilirCihazlarDto;
import org.erenaltun.iskolaylastirmauygulamasi.entity.Device;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IDeviceService {
    List<TasinabilirCihazlarDto> getAllDevices();

    TasinabilirCihazlarDto getDeviceById(Long id);

    TasinabilirCihazlarDto getDeviceBySeriNo(String seriNo);
    List<TasinabilirCihazlarDto> getDevicesByPersonel(String ad, String soyad, String unvan);
    TasinabilirCihazlarDto createDevice(TasinabilirCihazlarDto dto);
    TasinabilirCihazlarDto updateDevice(Long id, TasinabilirCihazlarDto dto);
    void deleteDevice(Long id);

    List<TasinabilirCihazlarDto> getDevicesByTip(String donanimTipi);

    List<TasinabilirCihazlarDto> getDevicesByPersonelTc(String tc);

}