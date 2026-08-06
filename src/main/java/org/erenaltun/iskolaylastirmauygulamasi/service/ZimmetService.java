package org.erenaltun.iskolaylastirmauygulamasi.service;
import lombok.RequiredArgsConstructor;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.ZimmetDto;
import org.erenaltun.iskolaylastirmauygulamasi.entity.Device;
import org.erenaltun.iskolaylastirmauygulamasi.entity.Person;
import org.erenaltun.iskolaylastirmauygulamasi.entity.Zimmet;
import org.erenaltun.iskolaylastirmauygulamasi.repository.DeviceRepository;
import org.erenaltun.iskolaylastirmauygulamasi.repository.PersonRepository;
import org.erenaltun.iskolaylastirmauygulamasi.repository.ZimmetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class ZimmetService {

    private final ZimmetRepository zimmetRepository;
    private final DeviceRepository deviceRepository;
    private final PersonRepository personRepository;

    public void zimmetAta(ZimmetDto dto) {
        Device device = deviceRepository.findById(dto.getDeviceId())
                .orElseThrow(() -> new RuntimeException("Cihaz bulunamadı: " + dto.getDeviceId()));

        Person person = personRepository.findById(dto.getPersonId())
                .orElseThrow(() -> new RuntimeException("Kişi bulunamadı: " + dto.getPersonId()));

        // Önce varsa aktif zimmeti kapat
        zimmetRepository.findByDeviceIdAndAktifMiTrue(device.getId())
                .ifPresent(z -> {
                    z.setAktifMi(false);
                    z.setIadeTarihi(LocalDateTime.now());
                    zimmetRepository.save(z);
                });

        // Yeni zimmet aç
        Zimmet zimmet = new Zimmet();
        zimmet.setDevice(device);
        zimmet.setPerson(person);
        zimmet.setVerilmeTarihi(LocalDateTime.now());
        zimmet.setNotlar(dto.getNotlar());
        zimmet.setAktifMi(true);
        zimmetRepository.save(zimmet);
    }

    public void zimmetIade(Long zimmetId) {
        Zimmet zimmet = zimmetRepository.findById(zimmetId)
                .orElseThrow(() -> new RuntimeException("Zimmet bulunamadı: " + zimmetId));
        zimmet.setAktifMi(false);
        zimmet.setIadeTarihi(LocalDateTime.now());
        zimmetRepository.save(zimmet);
    }
    public void zimmetIadeByDeviceId(Long deviceId) {
        Zimmet zimmet = zimmetRepository.findByDeviceIdAndAktifMiTrue(deviceId)
                .orElseThrow(() -> new RuntimeException("Bu cihaza ait aktif bir zimmet bulunamadı."));
        zimmet.setAktifMi(false);
        zimmet.setIadeTarihi(LocalDateTime.now());
        zimmetRepository.save(zimmet);
    }
}