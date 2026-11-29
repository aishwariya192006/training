package com.studentresult.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "students")
@Getter @Setter @NoArgsConstructor
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "register_number", nullable = false, unique = true, length = 30)
    private String registerNumber;
    @Column(nullable = false)
    private String name;
    private String email;
    private String phone;
    @ManyToOne(optional = false) @JoinColumn(name = "department_id")
    private Department department;
    @ManyToOne(optional = false) @JoinColumn(name = "semester_id")
    private Semester semester;
    @OneToOne @JoinColumn(name = "user_id")
    private User user;
}
