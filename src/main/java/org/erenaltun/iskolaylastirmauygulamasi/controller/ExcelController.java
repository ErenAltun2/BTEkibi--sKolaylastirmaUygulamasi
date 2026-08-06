package org.erenaltun.iskolaylastirmauygulamasi.controller;

import lombok.RequiredArgsConstructor;
import org.erenaltun.iskolaylastirmauygulamasi.service.ExcelManager;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/excel")
@RequiredArgsConstructor
public class ExcelController {

    private final ExcelManager excelManager;

    @PostMapping("/upload")
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) {
        try {
            excelManager.importExcel(file);
            return ResponseEntity.ok("Dosya başarıyla yüklendi ve veritabanına kaydedildi!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Hata: " + e.getMessage());
        }
    }

    @GetMapping("/indir")
    public ResponseEntity<byte[]> downloadExcel() {
        try {
            byte[] content = excelManager.exportInventoryToExcel();

            // Türkçe karakter içeren dosya adı için RFC 5987 encoding
            String fileName = "BT_Envanteri_Ankara_" +
                    java.time.LocalDateTime.now()
                            .format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy_HH-mm"))
                    + ".xlsx";
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                    .replace("+", "%20");

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + fileName + "\"; filename*=UTF-8''" + encodedFileName)
                    .header(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate")
                    .contentType(MediaType.parseMediaType(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(content);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}