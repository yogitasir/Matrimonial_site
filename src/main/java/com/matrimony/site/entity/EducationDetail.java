package com.matrimony.site.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "education_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EducationDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    private String highestEducation;
    private String institution;
    private String fieldOfStudy;
    private String graduationYear;
    private String occupation;
    private String companyName;
    private String annualIncome;
    private String skills;
}
