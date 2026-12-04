package com.library.lms.dto;

import com.library.lms.enums.AccountStatus;
import com.library.lms.enums.MembershipTier;
import com.library.lms.enums.Role;
import jakarta.validation.constraints.*;

public class AuthDtos {

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record RegisterRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, max = 100) String password,
            @Size(max = 30) String phone,
            MembershipTier membershipTier
    ) {}

    public record MemberUpdateRequest(
            @NotNull MembershipTier membershipTier,
            @NotNull AccountStatus accountStatus
    ) {}

    public record UserProfileDto(
            Long id,
            String fullName,
            String email,
            String phone,
            Role role,
            String membershipCode,
            MembershipTier membershipTier,
            Integer maxBorrowLimit,
            Integer loanDaysAllowed,
            AccountStatus accountStatus
    ) {}

    public record AuthResponse(
            String accessToken,
            UserProfileDto user
    ) {}
}
