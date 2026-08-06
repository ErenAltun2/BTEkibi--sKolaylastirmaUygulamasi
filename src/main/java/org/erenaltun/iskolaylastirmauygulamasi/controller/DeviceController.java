package org.erenaltun.iskolaylastirmauygulamasi.controller;

import lombok.RequiredArgsConstructor;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.GenericResponse;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.TasinabilirCihazlarDto;
import org.erenaltun.iskolaylastirmauygulamasi.service.ınt.IDeviceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {
    private final IDeviceService deviceService;


    @GetMapping
    public GenericResponse<List<TasinabilirCihazlarDto>> getAllDevices() {

        List<TasinabilirCihazlarDto> cihazlarResponse = deviceService.getAllDevices();

        // ResponseEntity sarmalayıcısına gerek kalmadan doğrudan nesneyi dönüyoruz
        return GenericResponse.<List<TasinabilirCihazlarDto>>builder()
                .success(true)
                .message("Cihaz listesi başarıyla getirildi.")
                .data(cihazlarResponse)
                .build();
    }

    // ID'ye göre tek bir cihaz getir (GET /api/cihazlar/5)
    @GetMapping("/{id}")
    public GenericResponse<TasinabilirCihazlarDto> getDeviceById(@PathVariable Long id) {
        return GenericResponse.<TasinabilirCihazlarDto>builder()
                .success(true)
                .message("Cihaz başarıyla getirildi.")
                .data(deviceService.getDeviceById(id))
                .build();
    }

    // Seri Numarasına göre arama yap (GET /api/cihazlar/seri-no/NB12345)
    @GetMapping("/seri-no/{seriNo}")
    public GenericResponse<TasinabilirCihazlarDto> getDeviceBySeriNo(@PathVariable String seriNo) {
        return GenericResponse.<TasinabilirCihazlarDto>builder()
                .success(true)
                .message("Seri numarasına göre cihaz başarıyla getirildi.")
                .data(deviceService.getDeviceBySeriNo(seriNo))
                .build();
    }

    // Personele göre cihazları filtrele (GET /api/cihazlar/personel?ad=Eren&soyad=Altun&unvan=Mühendis)
    @GetMapping("/personel")
    public GenericResponse<List<TasinabilirCihazlarDto>> getDevicesByPersonel(
            @RequestParam String ad,
            @RequestParam String soyad,
            @RequestParam String unvan) {
        return GenericResponse.<List<TasinabilirCihazlarDto>>builder()
                .success(true)
                .message("Personele ait cihazlar başarıyla getirildi.")
                .data(deviceService.getDevicesByPersonel(ad, soyad, unvan))
                .build();
    }

    // Yeni cihaz ekle (POST /api/cihazlar) - Veri JSON formatında RequestBody'den gelir
    @PostMapping("/insertDevice")
    public GenericResponse<TasinabilirCihazlarDto> createDevice(@RequestBody TasinabilirCihazlarDto dto) {
        return GenericResponse.<TasinabilirCihazlarDto>builder()
                .success(true)
                .message("Yeni cihaz başarıyla eklendi.")
                .data(deviceService.createDevice(dto))
                .build();
    }

    // Var olan cihazı güncelle (PUT /api/cihazlar/5)
    @PutMapping("/{id}")
    public GenericResponse<TasinabilirCihazlarDto> updateDevice(@PathVariable Long id, @RequestBody TasinabilirCihazlarDto dto) {
        return GenericResponse.<TasinabilirCihazlarDto>builder()
                .success(true)
                .message("Cihaz başarıyla güncellendi.")
                .data(deviceService.updateDevice(id, dto))
                .build();
    }

    // Cihazı sil (DELETE /api/cihazlar/5)
    @DeleteMapping("/{id}")
    public GenericResponse<Void> deleteDevice(@PathVariable Long id) {
        deviceService.deleteDevice(id);
        return GenericResponse.<Void>builder()
                .success(true)
                .message("Cihaz başarıyla silindi.")
                .data(null)
                .build();
    }

    @GetMapping("/tip/{donanimTipi}")
    public GenericResponse<List<TasinabilirCihazlarDto>> getDevicesByTip(
            @PathVariable String donanimTipi) {
        return GenericResponse.<List<TasinabilirCihazlarDto>>builder()
                .success(true)
                .message("Filtrelenmiş cihazlar getirildi.")
                .data(deviceService.getDevicesByTip(donanimTipi))
                .build();
    }

    @GetMapping("/personel/tc/{tc}")
    public GenericResponse<List<TasinabilirCihazlarDto>> getDevicesByTc(@PathVariable String tc) {
        return GenericResponse.<List<TasinabilirCihazlarDto>>builder()
                .success(true)
                .message("Personele ait cihazlar getirildi.")
                .data(deviceService.getDevicesByPersonelTc(tc))
                .build();
    }
}
