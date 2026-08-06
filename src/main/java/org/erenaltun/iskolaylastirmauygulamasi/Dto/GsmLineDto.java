package org.erenaltun.iskolaylastirmauygulamasi.Dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GsmLineDto {
    private Long id;
    private String hatNumarasi; // Entity'deki 'numara' buraya gelecek
    private String operator;    // Entity'deki 'operator' buraya gelecek
    private String donanimTipi; // GSM HATTI veya DATA HATTI bilgisi için ŞART
    private String tarife;      // Kota/Paket bilgisi
    private String onay;        // Onaylı/Onaysız durumu
    private Long personId;
    private String personAdSoyad; // ← YENİ ALAN

}