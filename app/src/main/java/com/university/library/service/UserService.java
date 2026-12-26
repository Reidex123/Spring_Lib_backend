package com.university.library.service;

import com.university.library.domain.User;
import com.university.library.domain.enums.AccountStatus;
import com.university.library.domain.enums.FineStatus;
import com.university.library.domain.enums.LoanStatus;
import com.university.library.domain.enums.Role;
import com.university.library.dto.UserDtos.AdminUserDto;
import com.university.library.dto.UserDtos.CreateUserRequest;
import com.university.library.exception.BadRequestException;
import com.university.library.exception.ConflictException;
import com.university.library.exception.ResourceNotFoundException;
import com.university.library.repository.FineRepository;
import com.university.library.repository.LoanRepository;
import com.university.library.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private static final List<LoanStatus> ACTIVE_LOAN_STATUSES =
            List.of(LoanStatus.ACTIVE, LoanStatus.OVERDUE);

    private final UserRepository userRepository;
    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UserService(
            UserRepository userRepository,
            LoanRepository loanRepository,
            FineRepository fineRepository,
            PasswordEncoder passwordEncoder,
            AuditService auditService
    ) {
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<AdminUserDto> listUsers(Role roleFilter) {
        List<User> users = (roleFilter == null)
                ? userRepository.findAllByOrderByRoleAscFullNameAsc()
                : userRepository.findByRoleOrderByFullNameAsc(roleFilter);
        return users.stream().map(this::toAdminDto).toList();
    }

    @Transactional(readOnly = true)
    public AdminUserDto getUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
        return toAdminDto(user);
    }

    @Transactional
    public AdminUserDto createUser(CreateUserRequest request, String actorEmail) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with email " + email + " already exists.");
        }
        User user = new User(
                request.fullName().trim(),
                email,
                passwordEncoder.encode(request.password()),
                request.role(),
                AccountStatus.ACTIVE
        );
        user = userRepository.save(user);
        auditService.record(actorEmail, "USER_CREATE", "user:" + user.getId(), "SUCCESS",
                "Created " + user.getRole() + " account for " + email);
        return toAdminDto(user);
    }

    @Transactional
    public AdminUserDto updateStatus(Long targetUserId, AccountStatus newStatus, Long actorUserId, String actorEmail) {
        if (targetUserId.equals(actorUserId) && newStatus == AccountStatus.SUSPENDED) {
            throw new BadRequestException("You cannot suspend your own administrator account.");
        }
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
        user.setStatus(newStatus);
        user = userRepository.save(user);
        auditService.record(actorEmail, "USER_STATUS_CHANGE", "user:" + user.getId(), "SUCCESS",
                "Set status=" + newStatus + " for " + user.getEmail());
        return toAdminDto(user);
    }

    private AdminUserDto toAdminDto(User user) {
        long activeLoans = loanRepository.countByUserIdAndStatusIn(user.getId(), ACTIVE_LOAN_STATUSES);
        BigDecimal unpaidFines = fineRepository.sumAmountByUserIdAndStatus(user.getId(), FineStatus.UNPAID);
        return new AdminUserDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                activeLoans,
                unpaidFines,
                user.getCreatedAt()
        );
    }
}
