package com.studentresult.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "results", uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "semester_id"}))
@Getter @Setter @NoArgsConstructor
public class ExamResult {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "student_id")
    private Student student;
    @ManyToOne(optional = false) @JoinColumn(name = "semester_id")
    private Semester semester;
    @Column(name = "total_marks")
    private Integer totalMarks;
    private Double sgpa;
    private Double cgpa;
    private String status;
    private boolean published = false;
    @Column(name = "published_at")
    private LocalDateTime publishedAt;
}
