package org.erenaltun.iskolaylastirmauygulamasi.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GsmLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numara;      // DTO'daki hatNumarasi ile eşleşecek
    private String operator;    // DTO'daki operator ile eşleşecek
    private String tarife;      // DTO'daki tarife ile eşleşecek
    private String onay;        // DTO'daki onay ile eşleşecek
    private String donanimTipi; // GS     // Örn: "Yedek sim kart alındı"

    // Bu hattı kullanan kişi ile ilişki kuruyoruz
    @ManyToOne
    @JoinColumn(name = "person_id")
    private Person person;
}