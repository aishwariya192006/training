package com.studentresult.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "marks", uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "subject_id"}))
@Getter @Setter @NoArgsConstructor
public class Mark {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "student_id")
    private Student student;
    @ManyToOne(optional = false) @JoinColumn(name = "subject_id")
    private Subject subject;
    @Column(name = "internal_marks", nullable = false)
    private Integer internalMarks;
    @Column(name = "external_marks", nullable = false)
    private Integer externalMarks;
    @Column(name = "total_marks")
    private Integer totalMarks;
    private String grade;
    @Column(name = "grade_point")
    private Double gradePoint;
    private String status;
    private boolean submitted = false;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
