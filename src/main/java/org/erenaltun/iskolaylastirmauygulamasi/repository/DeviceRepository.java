package org.erenaltun.iskolaylastirmauygulamasi.repository;

import org.erenaltun.iskolaylastirmauygulamasi.entity.Device;
import org.erenaltun.iskolaylastirmauygulamasi.entity.DeviceKategori;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, Long> {

    List<Device> findByLokasyonContainingIgnoreCase(String lokasyon);

    List<Device> findByKategori(DeviceKategori kategori);
    Optional<Device> findBySeriNumarasi(String seriNumarasi);

    @Query("SELECT d FROM Device d JOIN d.zimmetGecmisi z JOIN z.person p WHERE z.aktifMi = true AND p.ad = :ad AND p.soyad = :soyad AND p.unvan = :unvan")
    List<Device> findDevicesByPersonel(@Param("ad") String ad, @Param("soyad") String soyad, @Param("unvan") String unvan);

    List<Device> findByDonanimTipiIgnoreCase(String donanimTipi);

    boolean existsBySeriNumarasi(String seriNumarasi);

    @Query("SELECT d FROM Device d JOIN d.zimmetGecmisi z JOIN z.person p WHERE z.aktifMi = true AND p.tcKimlikNo = :tc")
    List<Device> findDevicesByPersonelTc(@Param("tc") String tc);
}



