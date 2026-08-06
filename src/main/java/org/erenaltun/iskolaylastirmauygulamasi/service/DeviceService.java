package org.erenaltun.iskolaylastirmauygulamasi.service;

import lombok.RequiredArgsConstructor;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.TasinabilirCihazlarDto;
import org.erenaltun.iskolaylastirmauygulamasi.Mapper.DeviceMapper;
import org.erenaltun.iskolaylastirmauygulamasi.entity.Device;
import org.erenaltun.iskolaylastirmauygulamasi.entity.DeviceKategori;
import org.erenaltun.iskolaylastirmauygulamasi.repository.DeviceRepository;
import org.erenaltun.iskolaylastirmauygulamasi.service.ınt.IDeviceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeviceService implements IDeviceService {
    private final DeviceRepository deviceRepository;
    private final DeviceMapper deviceMapper;

    @Override
    public List<TasinabilirCihazlarDto> getAllDevices() {
        return deviceMapper.toDtoList(deviceRepository.findAll());
    }

    @Override
    public TasinabilirCihazlarDto getDeviceById(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cihaz bulunamadı! ID: " + id));
        return deviceMapper.toDto(device);
    }

    @Override
    public TasinabilirCihazlarDto getDeviceBySeriNo(String seriNo) {
        Device device = deviceRepository.findBySeriNumarasi(seriNo)
                .orElseThrow(() -> new RuntimeException("Bu seri numarasına ait cihaz bulunamadı: " + seriNo));
        return deviceMapper.toDto(device);
    }

    @Override
    public List<TasinabilirCihazlarDto> getDevicesByPersonel(String ad, String soyad, String unvan) {
        List<Device> devices = deviceRepository.findDevicesByPersonel(ad, soyad, unvan);
        return deviceMapper.toDtoList(devices);
    }

    @Override
    @Transactional
    public TasinabilirCihazlarDto createDevice(TasinabilirCihazlarDto dto) {
        Device newDevice = new Device();
        newDevice.setDonanimTipi(dto.getDonanimTipi());
        newDevice.setLokasyon(dto.getLokasyon());
        newDevice.setAgAdresi(dto.getAgAdresi());
        newDevice.setDonanimAdresiKablolu(dto.getDonanimAdresiKablolu());
        newDevice.setMakineAdi(dto.getMakineAdi());
        newDevice.setSeriNumarasi(dto.getSeriNumarasi());
        newDevice.setMarkasi(dto.getMarkasi());
        newDevice.setModeli(dto.getModeli());
        newDevice.setDestekAlinanTedarikci(dto.getDestekAlinanTedarikci());
        newDevice.setOnay(dto.getOnay());
        newDevice.setNotlar(dto.getNotlar());
        newDevice.setDurum(dto.getDurum() != null ? dto.getDurum() : "SAĞLAM");
        newDevice.setGarantiBitisTarihi(dto.getGarantiBitisTarihi());

        // --- YENİ EKLENEN KISIM BAŞLANGICI ---
        newDevice.setUrunKodu(dto.getUrunKodu());

        if (dto.getKategori() != null && !dto.getKategori().isBlank()) {
            newDevice.setKategori(DeviceKategori.valueOf(dto.getKategori()));
        } else {
            newDevice.setKategori(DeviceKategori.TASINABILIR); // Varsayılan değer
        }
        // --- YENİ EKLENEN KISIM BİTİŞİ ---

        Device savedDevice = deviceRepository.save(newDevice);
        return deviceMapper.toDto(savedDevice);
    }


    @Override
    @Transactional
    public TasinabilirCihazlarDto updateDevice(Long id, TasinabilirCihazlarDto dto) {
        Device existingDevice = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Güncellenecek cihaz bulunamadı! ID: " + id));

        existingDevice.setDonanimTipi(dto.getDonanimTipi());
        existingDevice.setLokasyon(dto.getLokasyon());
        existingDevice.setAgAdresi(dto.getAgAdresi());
        existingDevice.setDonanimAdresiKablolu(dto.getDonanimAdresiKablolu());
        existingDevice.setMakineAdi(dto.getMakineAdi());
        existingDevice.setSeriNumarasi(dto.getSeriNumarasi());
        existingDevice.setMarkasi(dto.getMarkasi());
        existingDevice.setModeli(dto.getModeli());
        existingDevice.setDestekAlinanTedarikci(dto.getDestekAlinanTedarikci());
        existingDevice.setOnay(dto.getOnay());
        existingDevice.setNotlar(dto.getNotlar());
        if (dto.getDurum() != null) existingDevice.setDurum(dto.getDurum());
        existingDevice.setGarantiBitisTarihi(dto.getGarantiBitisTarihi());

        // --- YENİ EKLENEN KISIM BAŞLANGICI ---
        existingDevice.setUrunKodu(dto.getUrunKodu());

        if (dto.getKategori() != null && !dto.getKategori().isBlank()) {
            existingDevice.setKategori(DeviceKategori.valueOf(dto.getKategori()));
        }
        // --- YENİ EKLENEN KISIM BİTİŞİ ---

        Device updatedDevice = deviceRepository.save(existingDevice);
        return deviceMapper.toDto(updatedDevice);
    }


    @Override
    @Transactional
    public void deleteDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Silinecek cihaz bulunamadı! ID: " + id));
        deviceRepository.delete(device);
    }

    @Override
    public List<TasinabilirCihazlarDto> getDevicesByTip(String donanimTipi) {
        List<Device> devices = deviceRepository.findByDonanimTipiIgnoreCase(donanimTipi);
        return deviceMapper.toDtoList(devices);
    }

    public List<TasinabilirCihazlarDto> getDevicesByPersonelTc(String tc) {
        List<Device> devices = deviceRepository.findDevicesByPersonelTc(tc);
        return deviceMapper.toDtoList(devices);
    }

}