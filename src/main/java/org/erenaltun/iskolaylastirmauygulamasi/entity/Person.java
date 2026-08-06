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
public class Person {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ad;
    private String soyad;
    private String eposta;
    private String tcKimlikNo;
    private String lokasyon;
    private String kullaniciAdi;
    private String unvan;
    private String gsmNo;

    @OneToMany(mappedBy = "person")
    private List<Zimmet> uzerindekiCihazlar;

    @OneToMany(mappedBy = "person", cascade = CascadeType.ALL)
    private List<GsmLine> gsmHatlari;
}
