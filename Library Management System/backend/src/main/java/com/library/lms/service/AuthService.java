package com.library.lms.service;

import com.library.lms.dto.AuthDtos.*;
import com.library.lms.entity.User;
import com.library.lms.enums.AccountStatus;
import com.library.lms.enums.MembershipTier;
import com.library.lms.enums.Role;
import com.library.lms.exception.DuplicateResourceException;
import com.library.lms.exception.ResourceNotFoundException;
import com.library.lms.repository.UserRepository;
import com.library.lms.security.JwtService;
import com.library.lms.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuditLogService auditLogService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("An account with email " + request.email() + " already exists");
        }
        MembershipTier tier = request.membershipTier() != null ? request.membershipTier() : MembershipTier.STANDARD;
        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setPhone(request.phone());
        user.setRole(Role.MEMBER);
        user.setMembershipCode("MEM-TMP-" + UUID.randomUUID().toString().substring(0, 8));
        user.setMembershipTier(tier);
        user.setMaxBorrowLimit(tier.getDefaultBorrowLimit());
        user.setLoanDaysAllowed(tier.getDefaultLoanDays());
        user.setAccountStatus(AccountStatus.ACTIVE);

        User saved = userRepository.saveAndFlush(user);
        saved.setMembershipCode(String.format("MEM-%d-%04d", LocalDate.now().getYear(), saved.getId()));
        saved = userRepository.save(saved);

        auditLogService.log(saved.getId(), "MEMBER_REGISTERED", "USER", saved.getId(),
                "Registered " + saved.getMembershipCode() + " (" + tier + ")");
        return new AuthResponse(jwtService.generateToken(new UserPrincipal(saved)), toProfile(saved));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password()));
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return new AuthResponse(jwtService.generateToken(new UserPrincipal(user)), toProfile(user));
    }

    @Transactional(readOnly = true)
    public UserProfileDto getProfile(Long userId) {
        return toProfile(userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found")));
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> listUsers() {
        return userRepository.findAllByOrderByFullNameAsc().stream().map(this::toProfile).toList();
    }

    @Transactional
    public UserProfileDto updateMemberStatusAndTier(Long actorId, Long userId, MemberUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + userId));
        user.setMembershipTier(request.membershipTier());
        user.setMaxBorrowLimit(request.membershipTier().getDefaultBorrowLimit());
        user.setLoanDaysAllowed(request.membershipTier().getDefaultLoanDays());
        user.setAccountStatus(request.accountStatus());
        User saved = userRepository.save(user);
        auditLogService.log(actorId, "MEMBER_UPDATED", "USER", saved.getId(),
                saved.getMembershipCode() + " tier=" + saved.getMembershipTier() + " status=" + saved.getAccountStatus());
        return toProfile(saved);
    }

    public UserProfileDto toProfile(User u) {
        return new UserProfileDto(
                u.getId(),
                u.getFullName(),
                u.getEmail(),
                u.getPhone(),
                u.getRole(),
                u.getMembershipCode(),
                u.getMembershipTier(),
                u.getMaxBorrowLimit(),
                u.getLoanDaysAllowed(),
                u.getAccountStatus());
    }
}
