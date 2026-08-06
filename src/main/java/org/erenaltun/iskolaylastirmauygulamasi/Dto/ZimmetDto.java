package org.erenaltun.iskolaylastirmauygulamasi.Dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ZimmetDto {
    private Long deviceId;
    private Long personId;
    private String notlar;
}