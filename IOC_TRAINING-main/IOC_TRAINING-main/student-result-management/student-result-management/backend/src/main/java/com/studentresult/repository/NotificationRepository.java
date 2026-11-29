package com.studentresult.repository;

import com.studentresult.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop10ByUserIsNullOrderByCreatedAtDesc();
    List<Notification> findTop10ByUserIdOrderByCreatedAtDesc(Long userId);
    void deleteByUserId(Long userId);
}
