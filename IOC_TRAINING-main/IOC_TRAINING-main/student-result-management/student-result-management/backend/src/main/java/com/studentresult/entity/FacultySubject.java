package com.studentresult.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "faculty_subjects", uniqueConstraints = @UniqueConstraint(columnNames = {"faculty_id", "subject_id"}))
@Getter @Setter @NoArgsConstructor
public class FacultySubject {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "faculty_id")
    private Faculty faculty;
    @ManyToOne(optional = false) @JoinColumn(name = "subject_id")
    private Subject subject;
}
