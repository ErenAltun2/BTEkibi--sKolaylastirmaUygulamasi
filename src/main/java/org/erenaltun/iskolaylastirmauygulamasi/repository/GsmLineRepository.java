package org.erenaltun.iskolaylastirmauygulamasi.repository;

import org.erenaltun.iskolaylastirmauygulamasi.Dto.GsmLineDto;
import org.erenaltun.iskolaylastirmauygulamasi.entity.GsmLine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GsmLineRepository extends JpaRepository<GsmLine,Long> {
    GsmLine findByNumara(String numara);
}
