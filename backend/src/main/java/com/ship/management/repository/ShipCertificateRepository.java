package com.ship.management.repository;

import com.ship.management.entity.ShipCertificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShipCertificateRepository extends JpaRepository<ShipCertificate, Long> {
    List<ShipCertificate> findByShipId(Long shipId);
    List<ShipCertificate> findByStatus(String status);
    
    @Query("SELECT c FROM ShipCertificate c WHERE c.expiryDate <= :warningDate ORDER BY c.expiryDate ASC")
    List<ShipCertificate> findExpiringCertificates(LocalDate warningDate);
    
    @Query("SELECT c FROM ShipCertificate c WHERE c.expiryDate < :today ORDER BY c.expiryDate ASC")
    List<ShipCertificate> findExpiredCertificates(LocalDate today);
}