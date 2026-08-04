package com.matrimony.site.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "family_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FamilyDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    private String fatherName;
    private String motherName;
    private String fatherOccupation;
    private String motherOccupation;
    private String siblingDetails;
    private String familyType;
    private String familyValues;
    private String familyLocation;
    private String familyStatus;
    private String familyContact;
}
