package org.erenaltun.iskolaylastirmauygulamasi.controller;

import lombok.RequiredArgsConstructor;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.GenericResponse;
import org.erenaltun.iskolaylastirmauygulamasi.Dto.GsmLineDto;
import org.erenaltun.iskolaylastirmauygulamasi.entity.GsmLine;
import org.erenaltun.iskolaylastirmauygulamasi.repository.GsmLineRepository;
import org.erenaltun.iskolaylastirmauygulamasi.service.ınt.IGsmLineService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gsm")
@RequiredArgsConstructor
public class GsmController {

    private final IGsmLineService gsmLineService;

    // Tüm hatları listeleme
    @GetMapping
    public GenericResponse<List<GsmLineDto>> getAllGsmLines() {
        return GenericResponse.<List<GsmLineDto>>builder()
                .success(true)
                .data(gsmLineService.AllGsmLines())
                .build();
    }

    // Yeni hat ekleme
    @PostMapping
    public GenericResponse<GsmLineDto> createGsm(@RequestBody GsmLineDto dto) {
        try {
            GsmLineDto savedDto = gsmLineService.insertGsm(dto);
            return GenericResponse.<GsmLineDto>builder()
                    .success(true)
                    .message("GSM Hattı başarıyla kaydedildi.")
                    .data(savedDto)
                    .build();
        } catch (Exception e) {
            return GenericResponse.<GsmLineDto>builder()
                    .success(false)
                    .message("Hata: " + e.getMessage())
                    .build();
        }
    }

    // Mevcut hattı güncelleme
    @PutMapping("/{id}")
    public GenericResponse<GsmLineDto> updateGsm(@PathVariable Long id, @RequestBody GsmLineDto dto) {
        try {
            GsmLineDto updatedDto = gsmLineService.updateGsm(id, dto);
            return GenericResponse.<GsmLineDto>builder()
                    .success(true)
                    .message("GSM Hattı başarıyla güncellendi.")
                    .data(updatedDto)
                    .build();
        } catch (Exception e) {
            return GenericResponse.<GsmLineDto>builder()
                    .success(false)
                    .message("Güncelleme hatası: " + e.getMessage())
                    .build();
        }
    }

    // Hattı silme
    @DeleteMapping("/{id}")
    public GenericResponse<Void> deleteGsm(@PathVariable Long id) {
        try {
            gsmLineService.deleteGsm(id);
            return GenericResponse.<Void>builder()
                    .success(true)
                    .message("GSM Hattı sistemden silindi.")
                    .build();
        } catch (Exception e) {
            return GenericResponse.<Void>builder()
                    .success(false)
                    .message("Silme hatası: " + e.getMessage())
                    .build();
        }
    }
}