package com.library.library_management.service;

import com.library.library_management.entity.Fine;
import com.library.library_management.enums.FineStatus;
import com.library.library_management.exception.ResourceNotFoundException;
import com.library.library_management.repository.FineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FineService {
    private final FineRepository fineRepository;

    public FineService(FineRepository fineRepository) {
        this.fineRepository = fineRepository;
    }

    @Transactional(readOnly = true)
    public List<Fine> getAllFines() {
        return fineRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Fine> getUnpaidFines() {
        return fineRepository.findByStatus(FineStatus.UNPAID);
    }

    @Transactional(readOnly = true)
    public List<Fine> getUserFines(Long userId) {
        return fineRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public BigDecimal getUserUnpaidTotal(Long userId) {
        return fineRepository.findByUserIdAndStatus(userId, FineStatus.UNPAID).stream()
                .map(Fine::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional(readOnly = true)
    public BigDecimal getAllUnpaidTotal() {
        return fineRepository.findByStatus(FineStatus.UNPAID).stream()
                .map(Fine::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public Fine markFineAsPaid(Long fineId) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new ResourceNotFoundException("Fine not found"));
        if (fine.getStatus() == FineStatus.PAID) {
            throw new IllegalStateException("Fine has already been paid");
        }
        fine.setStatus(FineStatus.PAID);
        fine.setPaidAt(LocalDateTime.now());
        return fineRepository.save(fine);
    }
}
