package org.erenaltun.iskolaylastirmauygulamasi.Dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersonDto {
    private Long id;
    private String ad;
    private String soyad;
    private String eposta;
    private String tcKimlikNo;
    private String lokasyon;
    private String kullaniciAdi;
    private String unvan;
    private String gsmNo;

    private List<TasinabilirCihazlarDto> cihazlar;
    private List<GsmLineDto> gsmHatlari;
}
