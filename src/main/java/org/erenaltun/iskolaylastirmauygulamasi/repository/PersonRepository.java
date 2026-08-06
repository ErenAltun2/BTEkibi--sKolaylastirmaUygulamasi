package org.erenaltun.iskolaylastirmauygulamasi.repository;

import org.erenaltun.iskolaylastirmauygulamasi.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person, Long> {
    Optional<Person> findByAdAndSoyad(String ad, String soyad);

    // İleride TC kimlik no ile arama yapmak istersek diye hazır bulunsun
    Optional<Person> findByTcKimlikNo(String tcKimlikNo);

    Person findByAdIgnoreCaseAndSoyadIgnoreCase(String ad, String soyad);

    @Query("SELECT p FROM Person p WHERE " +
            "LOWER(CONCAT(p.ad, ' ', p.soyad)) LIKE LOWER(CONCAT('%', :arama, '%'))")
    List<Person> searchByAdSoyad(@Param("arama") String arama);

}
