package com.library.lms.repository;

import com.library.lms.entity.User;
import com.library.lms.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    Optional<User> findByMembershipCodeIgnoreCase(String membershipCode);
    boolean existsByEmailIgnoreCase(String email);
    List<User> findAllByOrderByFullNameAsc();
    List<User> findByRoleOrderByFullNameAsc(Role role);
}
