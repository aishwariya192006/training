package com.studentresult.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "semesters")
@Getter @Setter @NoArgsConstructor
public class Semester {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "semester_number", nullable = false, unique = true)
    private Integer semesterNumber;
    @Column(nullable = false)
    private String name;
}
