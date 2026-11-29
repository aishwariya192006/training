package com.studentresult.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "subjects")
@Getter @Setter @NoArgsConstructor
public class Subject {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private Integer credits;
    @ManyToOne(optional = false) @JoinColumn(name = "department_id")
    private Department department;
    @ManyToOne(optional = false) @JoinColumn(name = "semester_id")
    private Semester semester;
}
