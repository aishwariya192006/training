package com.studentresult.service;

import com.studentresult.security.JwtService;
import com.studentresult.dto.Dtos.*;
import com.studentresult.entity.*;
import com.studentresult.exception.ApiException;
import com.studentresult.repository.*;
import com.studentresult.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepo;
    private final StudentRepository studentRepo;
    private final FacultyRepository facultyRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest req) {
        User user = userRepo.findByUsername(req.username().trim())
                .filter(u -> u.isActive() && encoder.matches(req.password(), u.getPassword()))
                .orElseThrow(() -> new ApiException(401, "Invalid username or password"));

        Long profileId = null;
        if (user.getRole() == Role.STUDENT) {
            profileId = studentRepo.findByUserUsername(user.getUsername()).map(Student::getId).orElse(null);
        } else if (user.getRole() == Role.FACULTY) {
            profileId = facultyRepo.findByUserUsername(user.getUsername()).map(Faculty::getId).orElse(null);
        }
        String token = jwtService.generate(user.getUsername(), user.getRole().name());
        return new LoginResponse(token, user.getRole().name(), user.getUsername(), user.getName(), profileId);
    }
}
