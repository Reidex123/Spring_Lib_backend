package com.university.library.service;

import com.university.library.domain.AuditLog;
import com.university.library.dto.SecurityDtos.AuditLogDto;
import com.university.library.repository.AuditLogRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void record(String actorEmail, String action, String target, String outcome, String details) {
        String safeActor = (actorEmail == null || actorEmail.isBlank()) ? "anonymous" : actorEmail;
        auditLogRepository.save(new AuditLog(safeActor, action, target, outcome, details));
    }

    @Transactional(readOnly = true)
    public List<AuditLogDto> getRecentLogs() {
        return auditLogRepository.findTop100ByOrderByCreatedAtDescIdDesc().stream()
                .map(l -> new AuditLogDto(
                        l.getId(),
                        l.getActorEmail(),
                        l.getAction(),
                        l.getTarget(),
                        l.getOutcome(),
                        l.getDetails(),
                        l.getCreatedAt()
                ))
                .toList();
    }
}
