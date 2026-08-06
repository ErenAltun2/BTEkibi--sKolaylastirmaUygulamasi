package org.erenaltun.iskolaylastirmauygulamasi.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Device {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String donanimTipi;
    private String lokasyon;
    private String agAdresi;
    private String donanimAdresiKablolu;
    private String makineAdi;
    private String seriNumarasi;
    private String markasi;
    private String modeli;
    private String destekAlinanTedarikci;
    private String onay;
    private String notlar;
    private String urunKodu;

    // Cihaz durumu: SAĞLAM | ARIZALI | KAYIP
    private String durum;

    // Garanti bitiş tarihi "YYYY-MM-DD" formatında tutulur
    // Frontend bugünün tarihiyle karşılaştırarak garanti durumunu gösterir
    private String garantiBitisTarihi;

    @Enumerated(EnumType.STRING)
    private DeviceKategori kategori;

    @OneToMany(mappedBy = "device", cascade = CascadeType.ALL)
    private List<Zimmet> zimmetGecmisi;
}