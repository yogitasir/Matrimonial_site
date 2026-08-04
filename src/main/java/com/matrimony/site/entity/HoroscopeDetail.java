package com.matrimony.site.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "horoscope_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HoroscopeDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    private String horoscopeAvailable;
    private LocalDate dateOfBirth;
    private String birthTimeKnown;
    private LocalTime timeOfBirth;
    private String placeOfBirth;
    private String manglikStatus;
    private String moonSign;
    private String horoscopeMatchingPreference;
    
    @Lob
    @Column(name = "kundli_pdf", columnDefinition = "LONGBLOB")
    @JsonIgnore
    private byte[] kundliPdf;
    
    private String kundliFileName;
}
