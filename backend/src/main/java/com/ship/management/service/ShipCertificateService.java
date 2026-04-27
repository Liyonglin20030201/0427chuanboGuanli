package com.ship.management.service;

import com.ship.management.entity.Ship;
import com.ship.management.entity.ShipCertificate;
import com.ship.management.repository.ShipCertificateRepository;
import com.ship.management.repository.ShipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ShipCertificateService {

    @Autowired
    private ShipCertificateRepository certificateRepository;

    @Autowired
    private ShipRepository shipRepository;

    @Value("${file.upload.path}")
    private String uploadPath;

    public List<ShipCertificate> findByShipId(Long shipId) {
        return certificateRepository.findByShipId(shipId);
    }

    public Optional<ShipCertificate> findById(Long id) {
        return certificateRepository.findById(id);
    }

    @Transactional
    public ShipCertificate save(ShipCertificate certificate, Long shipId) {
        Ship ship = shipRepository.findById(shipId)
                .orElseThrow(() -> new RuntimeException("船舶不存在"));
        certificate.setShip(ship);
        
        updateCertificateStatus(certificate);
        
        return certificateRepository.save(certificate);
    }

    @Transactional
    public ShipCertificate update(Long id, ShipCertificate certificateDetails) {
        ShipCertificate certificate = certificateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("证书不存在"));

        certificate.setCertificateNumber(certificateDetails.getCertificateNumber());
        certificate.setCertificateType(certificateDetails.getCertificateType());
        certificate.setCertificateName(certificateDetails.getCertificateName());
        certificate.setIssueDate(certificateDetails.getIssueDate());
        certificate.setExpiryDate(certificateDetails.getExpiryDate());
        certificate.setIssuingAuthority(certificateDetails.getIssuingAuthority());
        certificate.setDescription(certificateDetails.getDescription());
        
        updateCertificateStatus(certificate);
        
        return certificateRepository.save(certificate);
    }

    @Transactional
    public void deleteById(Long id) {
        certificateRepository.deleteById(id);
    }

    @Transactional
    public String uploadAttachment(Long certificateId, MultipartFile file) throws IOException {
        ShipCertificate certificate = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new RuntimeException("证书不存在"));

        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String originalFileName = file.getOriginalFilename();
        String extension = originalFileName != null && originalFileName.contains(".") 
                ? originalFileName.substring(originalFileName.lastIndexOf(".")) 
                : "";
        String fileName = UUID.randomUUID().toString() + extension;
        String filePath = uploadPath + fileName;

        file.transferTo(new File(filePath));

        certificate.setAttachmentPath(filePath);
        certificate.setAttachmentName(originalFileName);
        certificateRepository.save(certificate);

        return filePath;
    }

    public List<ShipCertificate> getExpiringCertificates(int days) {
        LocalDate warningDate = LocalDate.now().plusDays(days);
        return certificateRepository.findExpiringCertificates(warningDate);
    }

    public List<ShipCertificate> getExpiredCertificates() {
        return certificateRepository.findExpiredCertificates(LocalDate.now());
    }

    private void updateCertificateStatus(ShipCertificate certificate) {
        if (certificate.getExpiryDate() == null) {
            certificate.setStatus("VALID");
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate expiryDate = certificate.getExpiryDate();
        LocalDate warningDate = today.plusDays(30);

        if (expiryDate.isBefore(today)) {
            certificate.setStatus("EXPIRED");
        } else if (expiryDate.isBefore(warningDate)) {
            certificate.setStatus("WARNING");
        } else {
            certificate.setStatus("VALID");
        }
    }
}