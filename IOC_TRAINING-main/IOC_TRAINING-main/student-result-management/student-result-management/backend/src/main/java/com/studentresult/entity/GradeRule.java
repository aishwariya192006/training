package com.studentresult.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "grade_rules")
@Getter @Setter @NoArgsConstructor
public class GradeRule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 5)
    private String grade;
    @Column(name = "min_marks", nullable = false)
    private Integer minMarks;
    @Column(name = "grade_point", nullable = false)
    private Double gradePoint;
}
