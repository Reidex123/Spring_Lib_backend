package com.university.library.service;

import com.university.library.domain.Fine;
import com.university.library.domain.enums.FineStatus;
import com.university.library.dto.FineDtos.FineDto;
import com.university.library.dto.FineDtos.FinesSummaryDto;
import com.university.library.dto.FineDtos.PaymentResultDto;
import com.university.library.exception.ConflictException;
import com.university.library.exception.ForbiddenException;
import com.university.library.exception.ResourceNotFoundException;
import com.university.library.repository.FineRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FineService {

    private final FineRepository fineRepository;
    private final AuditService auditService;

    public FineService(FineRepository fineRepository, AuditService auditService) {
        this.fineRepository = fineRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public FinesSummaryDto getMyFines(Long userId) {
        List<FineDto> fines = fineRepository.findByUserIdOrderByIssuedDateDescIdDesc(userId).stream()
                .map(this::toDto)
                .toList();
        BigDecimal totalUnpaid = fineRepository.sumAmountByUserIdAndStatus(userId, FineStatus.UNPAID);
        long unpaidCount = fineRepository.countByUserIdAndStatus(userId, FineStatus.UNPAID);
        return new FinesSummaryDto(totalUnpaid, unpaidCount, unpaidCount > 0, fines);
    }

    @Transactional
    public PaymentResultDto payFine(Long userId, Long fineId, String actorEmail) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new ResourceNotFoundException("Fine record not found."));
        if (!fine.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You can only pay fines tied to your own account.");
        }
        if (fine.getStatus() != FineStatus.UNPAID) {
            throw new ConflictException("This fine has already been settled.");
        }

        fine.setStatus(FineStatus.PAID);
        fine.setPaidAt(Instant.now());
        fineRepository.save(fine);

        BigDecimal remaining = fineRepository.sumAmountByUserIdAndStatus(userId, FineStatus.UNPAID);
        long unpaidRemaining = fineRepository.countByUserIdAndStatus(userId, FineStatus.UNPAID);
        String ref = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        auditService.record(actorEmail, "FINE_PAY", "fine:" + fine.getId(), "SUCCESS",
                "Paid " + fine.getAmount() + " ref=" + ref);
        return new PaymentResultDto(1, fine.getAmount(), remaining, unpaidRemaining > 0, ref);
    }

    @Transactional
    public PaymentResultDto payAllUnpaidFines(Long userId, String actorEmail) {
        List<Fine> unpaid = fineRepository.findByUserIdAndStatusOrderByIssuedDateAscIdAsc(userId, FineStatus.UNPAID);
        if (unpaid.isEmpty()) {
            throw new ConflictException("You have no unpaid fines to settle.");
        }

        BigDecimal total = BigDecimal.ZERO;
        Instant now = Instant.now();
        for (Fine fine : unpaid) {
            fine.setStatus(FineStatus.PAID);
            fine.setPaidAt(now);
            total = total.add(fine.getAmount());
            fineRepository.save(fine);
        }

        String ref = "PAY-ALL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        auditService.record(actorEmail, "FINE_PAY_ALL", "user:" + userId, "SUCCESS",
                "Paid " + unpaid.size() + " fine(s) totaling " + total + " ref=" + ref);
        return new PaymentResultDto(unpaid.size(), total, BigDecimal.ZERO, false, ref);
    }

    private FineDto toDto(Fine f) {
        return new FineDto(
                f.getId(),
                f.getBook().getId(),
                f.getBook().getTitle(),
                f.getLoan() == null ? null : f.getLoan().getId(),
                f.getReason(),
                f.getAmount(),
                f.getStatus(),
                f.getIssuedDate(),
                f.getPaidAt()
        );
    }
}
