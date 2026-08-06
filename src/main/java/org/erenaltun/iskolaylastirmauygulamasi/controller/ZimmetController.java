package org.erenaltun.iskolaylastirmauygulamasi.controller;
import lombok.RequiredArgsConstructor;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.GenericResponse;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.ZimmetDto;
import org.erenaltun.iskolaylastirmauygulamasi.service.ZimmetService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/zimmet")
@RequiredArgsConstructor
public class ZimmetController {

    private final ZimmetService zimmetService;

    // Zimmet ata
    @PostMapping
    public GenericResponse<Void> zimmetAta(@RequestBody ZimmetDto dto) {
        zimmetService.zimmetAta(dto);
        return GenericResponse.<Void>builder()
                .success(true)
                .message("Zimmet başarıyla atandı.")
                .data(null)
                .build();
    }

    // Zimmeti geri al
    @PutMapping("/{zimmetId}/iade")
    public GenericResponse<Void> zimmetIade(@PathVariable Long zimmetId) {
        zimmetService.zimmetIade(zimmetId);
        return GenericResponse.<Void>builder()
                .success(true)
                .message("Zimmet iadesi yapıldı.")
                .data(null)
                .build();
    }

    @PutMapping("/cihaz/{deviceId}/iade")
    public GenericResponse<Void> zimmetIadeByDeviceId(@PathVariable Long deviceId) {
        zimmetService.zimmetIadeByDeviceId(deviceId);
        return GenericResponse.<Void>builder()
                .success(true)
                .message("Zimmet iadesi başarıyla yapıldı.")
                .build();
    }
}