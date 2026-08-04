package com.matrimony.site.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FullProfileResponse {
    private Long id;
    private String displayName;
    private Integer age;
    private String gender;
    private String community;
    private String photoUrl;

    private String fname;
    private String mname;
    private String lname;
    private LocalDate dob;
    private Integer height;
    private Integer weight;
    private String bloodGroup;
    private String disability;
    private Boolean lens;
    private Boolean spectacles;
    private String complexion;
    private String personality;
    private String mobile;

    private String addressLine1;
    private String addressLine2;
    private String landmark;
    private String city;
    private String district;
    private String state;
    private String country;
    private String pincode;

    private String aadhaarMasked;
    private String panMasked;

    private EducationInfo education;
    private FamilyInfo family;
    private HoroscopeInfo horoscope;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class EducationInfo {
        private String highestEducation;
        private String institution;
        private String fieldOfStudy;
        private String graduationYear;
        private String occupation;
        private String companyName;
        private String annualIncome;
        private String skills;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FamilyInfo {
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

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class HoroscopeInfo {
        private String horoscopeAvailable;
        private LocalDate dateOfBirth;
        private String birthTimeKnown;
        private LocalTime timeOfBirth;
        private String placeOfBirth;
        private String manglikStatus;
        private String moonSign;
        private String horoscopeMatchingPreference;
    }
}
