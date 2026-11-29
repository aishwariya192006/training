package com.studentresult.service;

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

/** Writes activity log (admin) and per-student notifications into the notifications table. */
@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository repo;

    public void log(String message) {
        save(null, message);
    }

    public void notifyUser(User user, String message) {
        save(user, message);
    }

    private void save(User user, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setMessage(message);
        n.setCreatedAt(LocalDateTime.now());
        repo.save(n);
    }
}
