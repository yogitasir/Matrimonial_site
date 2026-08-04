package com.matrimony.site.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private String password;


    @Enumerated(EnumType.STRING)
    private ProfileFor profileFor;

    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;

    @Column(nullable = false)
    private Boolean emailVerified = false;

    private LocalDateTime emailVerifiedAt;

    @JsonIgnore
    private String emailOtpHash;

    @JsonIgnore
    private LocalDateTime emailOtpExpiresAt;

    @JsonIgnore
    private LocalDateTime emailOtpSentAt;
}