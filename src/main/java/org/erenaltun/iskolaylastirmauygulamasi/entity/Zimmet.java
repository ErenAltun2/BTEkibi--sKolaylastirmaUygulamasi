package org.erenaltun.iskolaylastirmauygulamasi.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Zimmet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @JoinColumn(name = "device_id")
    private Device device;

    @ManyToOne @JoinColumn(name = "person_id")
    private Person person;

    private LocalDateTime verilmeTarihi;
    private LocalDateTime iadeTarihi;   // ← eklendi, null = hâlâ üzerinde
    private boolean aktifMi = true;
    private String notlar;
}
