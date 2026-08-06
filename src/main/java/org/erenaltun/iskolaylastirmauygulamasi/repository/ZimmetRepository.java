package org.erenaltun.iskolaylastirmauygulamasi.repository;

import org.erenaltun.iskolaylastirmauygulamasi.entity.Zimmet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ZimmetRepository extends JpaRepository<Zimmet, Long> {
    Optional<Zimmet> findByDeviceIdAndAktifMiTrue(Long deviceId);
}
