package com.studentresult.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "faculty")
@Getter @Setter @NoArgsConstructor
public class Faculty {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false, unique = true, length = 30)
    private String employeeId;
    @Column(nullable = false)
    private String name;
    private String email;
    private String phone;
    @ManyToOne(optional = false) @JoinColumn(name = "department_id")
    private Department department;
    @OneToOne @JoinColumn(name = "user_id")
    private User user;
}
