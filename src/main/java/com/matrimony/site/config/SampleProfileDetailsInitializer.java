package com.matrimony.site.config;

import com.matrimony.site.entity.EducationDetail;
import com.matrimony.site.entity.FamilyDetail;
import com.matrimony.site.entity.HoroscopeDetail;
import com.matrimony.site.entity.Profile;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.EducationDetailRepository;
import com.matrimony.site.repository.FamilyDetailRepository;
import com.matrimony.site.repository.HoroscopeDetailRepository;
import com.matrimony.site.repository.ProfileRepository;
import com.matrimony.site.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Component
public class SampleProfileDetailsInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleProfileDetailsInitializer.class);
    private static final String MARKER_EMAIL = "sample.arjun@matrimony.demo";

    @Value("${app.sample-profiles.enabled:true}")
    private boolean enabled;

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final EducationDetailRepository educationDetailRepository;
    private final FamilyDetailRepository familyDetailRepository;
    private final HoroscopeDetailRepository horoscopeDetailRepository;

    public SampleProfileDetailsInitializer(UserRepository userRepository,
                                           ProfileRepository profileRepository,
                                           EducationDetailRepository educationDetailRepository,
                                           FamilyDetailRepository familyDetailRepository,
                                           HoroscopeDetailRepository horoscopeDetailRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.educationDetailRepository = educationDetailRepository;
        this.familyDetailRepository = familyDetailRepository;
        this.horoscopeDetailRepository = horoscopeDetailRepository;
    }

    @Override
    public void run(String... args) {
        if (!enabled) {
            return;
        }

        Optional<User> markerUser = userRepository.findByEmail(MARKER_EMAIL);
        if (markerUser.isEmpty()) {
            return;
        }

        if (!educationDetailRepository.findByUserId(markerUser.get().getId()).isEmpty()) {
            return;
        }

        int seeded = 0;
        for (CompleteSample sample : COMPLETE_SAMPLES) {
            Optional<User> userOpt = userRepository.findByEmail(sample.email());
            if (userOpt.isEmpty()) {
                log.warn("Sample user not found for complete profile seed: {}", sample.email());
                continue;
            }
            User user = userOpt.get();
            enrichProfile(user, sample);
            saveEducation(user, sample);
            saveFamily(user, sample);
            saveHoroscope(user, sample);
            seeded++;
        }

        if (seeded > 0) {
            log.info("Seeded complete profile details (education, family, horoscope) for {} sample users", seeded);
        }
    }

    private void enrichProfile(User user, CompleteSample sample) {
        profileRepository.findByUserId(user.getId()).ifPresent(profile -> {
            profile.setMname(sample.mname());
            profile.setHeight(sample.height());
            profile.setWeight(sample.weight());
            profile.setBloodGroup(sample.bloodGroup());
            profile.setDisability("None");
            profile.setLens(false);
            profile.setSpectacles(sample.spectacles());
            profile.setComplexion(sample.complexion());
            profile.setPersonality(sample.personality());
            profile.setMobile(sample.mobile());
            profile.setAddressLine1(sample.addressLine1());
            profile.setAddressLine2(sample.addressLine2());
            profile.setLandmark(sample.landmark());
            profile.setCity(sample.city());
            profile.setDistrict(sample.district());
            profile.setState(sample.state());
            profile.setCountry(sample.country());
            profile.setPincode(sample.pincode());
            if (sample.aadhaarNumber() != null) {
                profile.setAadhaarNumber(sample.aadhaarNumber());
            }
            if (sample.panNumber() != null) {
                profile.setPanNumber(sample.panNumber());
            }
            profileRepository.save(profile);
        });
    }

    private void saveEducation(User user, CompleteSample sample) {
        EducationDetail education = new EducationDetail();
        education.setUser(user);
        education.setHighestEducation(sample.highestEducation());
        education.setInstitution(sample.institution());
        education.setFieldOfStudy(sample.fieldOfStudy());
        education.setGraduationYear(sample.graduationYear());
        education.setOccupation(sample.occupation());
        education.setCompanyName(sample.companyName());
        education.setAnnualIncome(sample.annualIncome());
        education.setSkills(sample.skills());
        educationDetailRepository.save(education);
    }

    private void saveFamily(User user, CompleteSample sample) {
        FamilyDetail family = new FamilyDetail();
        family.setUser(user);
        family.setFatherName(sample.fatherName());
        family.setMotherName(sample.motherName());
        family.setFatherOccupation(sample.fatherOccupation());
        family.setMotherOccupation(sample.motherOccupation());
        family.setSiblingDetails(sample.siblingDetails());
        family.setFamilyType(sample.familyType());
        family.setFamilyValues(sample.familyValues());
        family.setFamilyLocation(sample.familyLocation());
        family.setFamilyStatus(sample.familyStatus());
        family.setFamilyContact(sample.familyContact());
        familyDetailRepository.save(family);
    }

    private void saveHoroscope(User user, CompleteSample sample) {
        HoroscopeDetail horoscope = new HoroscopeDetail();
        horoscope.setUser(user);
        horoscope.setHoroscopeAvailable(sample.horoscopeAvailable());
        horoscope.setDateOfBirth(sample.dob());
        horoscope.setBirthTimeKnown(sample.birthTimeKnown());
        horoscope.setTimeOfBirth(sample.timeOfBirth());
        horoscope.setPlaceOfBirth(sample.placeOfBirth());
        horoscope.setManglikStatus(sample.manglikStatus());
        horoscope.setMoonSign(sample.moonSign());
        horoscope.setHoroscopeMatchingPreference(sample.horoscopeMatchingPreference());
        horoscopeDetailRepository.save(horoscope);
    }

    private static final List<CompleteSample> COMPLETE_SAMPLES = List.of(
            new CompleteSample(
                    "sample.arjun@matrimony.demo",
                    "Rajesh",
                    178, 75, "B+", false, "Wheatish", "Calm, family-oriented, and career-focused",
                    "9820012345",
                    "12 Marine Drive Apartments", "Floor 8, Wing B", "Near Gateway of India",
                    "Mumbai", "Mumbai", "Maharashtra", "India", "400001",
                    "234567890123", "ARJNS1234A",
                    LocalDate.of(1997, 3, 15),
                    "MBA", "Indian Institute of Management Ahmedabad", "Finance",
                    "2019", "Investment Banker", "Goldman Sachs India", "35-50 LPA",
                    "Financial modelling, cricket, travel, classical music",
                    "Rajesh Shah", "Sunita Shah", "Chartered Accountant", "Homemaker",
                    "1 younger sister (married)", "Joint", "Traditional with modern outlook",
                    "Mumbai, Maharashtra", "Upper Middle Class", "9820012300",
                    "Yes", "Yes", LocalTime.of(6, 45), "Mumbai, Maharashtra",
                    "Non-Manglik", "Makar", "Preferred"
            ),
            new CompleteSample(
                    "sample.priya@matrimony.demo",
                    "Kavita",
                    165, 58, "O+", true, "Fair", "Creative, empathetic, and ambitious",
                    "9820012346",
                    "45 Saket Enclave", "Block C, Flat 302", "Opposite Select Citywalk",
                    "Delhi", "South Delhi", "Delhi", "India", "110017",
                    "345678901234", "PRYAS5678B",
                    LocalDate.of(1999, 7, 22),
                    "M.Tech", "Indian Institute of Technology Delhi", "Computer Science",
                    "2021", "Software Architect", "Microsoft India", "30-45 LPA",
                    "Cloud architecture, yoga, reading, baking",
                    "Ramesh Sharma", "Kavita Sharma", "Government Officer", "School Principal",
                    "1 elder brother (software engineer)", "Nuclear", "Moderate values, education-focused",
                    "Delhi, India", "Upper Middle Class", "9820012301",
                    "Yes", "Yes", LocalTime.of(14, 20), "Delhi, India",
                    "Non-Manglik", "Karka", "Required"
            ),
            new CompleteSample(
                    "sample.kabir@matrimony.demo",
                    "Ahmed",
                    180, 78, "A+", false, "Wheatish", "Practical, respectful, and grounded",
                    "9820012347",
                    "78 Indiranagar 100 Feet Road", "Villa 14", "Near CMH Road",
                    "Bangalore", "Bangalore Urban", "Karnataka", "India", "560038",
                    "456789012345", "KABRK9012C",
                    LocalDate.of(1994, 11, 8),
                    "B.E.", "RV College of Engineering", "Mechanical Engineering",
                    "2016", "Product Manager", "Flipkart", "25-35 LPA",
                    "Product strategy, football, Urdu poetry, trekking",
                    "Ahmed Khan", "Fatima Khan", "Business Owner", "Teacher",
                    "1 younger brother (studying abroad)", "Joint", "Religious and family-oriented",
                    "Bangalore, Karnataka", "Upper Middle Class", "9820012302",
                    "No", "No", null, "Bangalore, Karnataka",
                    null, null, "Doesn't Matter"
            ),
            new CompleteSample(
                    "sample.meera@matrimony.demo",
                    "Nilesh",
                    163, 55, "AB+", false, "Fair", "Independent, warm, and culturally rooted",
                    "9820012348",
                    "22 Kensington Garden Flat", "Apartment 5B", "Near Notting Hill Gate",
                    "London", "Kensington", "England", "UK", "100001",
                    null, null,
                    LocalDate.of(2000, 1, 30),
                    "M.Sc", "University College London", "Data Science",
                    "2022", "Data Analyst", "Deloitte UK", "GBP 45-60k",
                    "Data visualisation, theatre, hiking, Indian cooking",
                    "Nilesh Patel", "Rekha Patel", "Doctor", "Nurse",
                    "Only child", "Nuclear", "Liberal and open-minded",
                    "London, United Kingdom", "Upper Middle Class", "9820012303",
                    "Yes", "Yes", LocalTime.of(8, 10), "London, United Kingdom",
                    "Non-Manglik", "Kumbh", "Preferred"
            ),
            new CompleteSample(
                    "sample.ananya@matrimony.demo",
                    "Lakshmi",
                    162, 54, "B-", true, "Medium", "Soft-spoken, artistic, and sincere",
                    "9820012349",
                    "9 Besant Nagar 3rd Avenue", "House 21", "Near Elliots Beach",
                    "Chennai", "Chennai", "Tamil Nadu", "India", "600090",
                    "567890123456", "ANNYI3456D",
                    LocalDate.of(2001, 5, 18),
                    "B.Arch", "Anna University", "Architecture",
                    "2023", "Architect", "Hafeez Contractor", "12-18 LPA",
                    "Interior design, Bharatanatyam, sketching, coffee brewing",
                    "Venkat Iyer", "Lakshmi Iyer", "Retired Bank Manager", "Homemaker",
                    "1 younger sister (college student)", "Joint", "Traditional South Indian values",
                    "Chennai, Tamil Nadu", "Middle Class", "9820012304",
                    "Yes", "Yes", LocalTime.of(5, 55), "Chennai, Tamil Nadu",
                    "Manglik", "Vrishabh", "Required"
            )
    );

    private record CompleteSample(
            String email,
            String mname,
            int height,
            int weight,
            String bloodGroup,
            boolean spectacles,
            String complexion,
            String personality,
            String mobile,
            String addressLine1,
            String addressLine2,
            String landmark,
            String city,
            String district,
            String state,
            String country,
            String pincode,
            String aadhaarNumber,
            String panNumber,
            LocalDate dob,
            String highestEducation,
            String institution,
            String fieldOfStudy,
            String graduationYear,
            String occupation,
            String companyName,
            String annualIncome,
            String skills,
            String fatherName,
            String motherName,
            String fatherOccupation,
            String motherOccupation,
            String siblingDetails,
            String familyType,
            String familyValues,
            String familyLocation,
            String familyStatus,
            String familyContact,
            String horoscopeAvailable,
            String birthTimeKnown,
            LocalTime timeOfBirth,
            String placeOfBirth,
            String manglikStatus,
            String moonSign,
            String horoscopeMatchingPreference
    ) {
    }
}
