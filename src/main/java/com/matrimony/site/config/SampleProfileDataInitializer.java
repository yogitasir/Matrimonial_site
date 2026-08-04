package com.matrimony.site.config;

import com.matrimony.site.entity.Profile;
import com.matrimony.site.entity.ProfileFor;
import com.matrimony.site.entity.Role;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.ProfileRepository;
import com.matrimony.site.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Base64;
import java.util.List;

@Component
public class SampleProfileDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleProfileDataInitializer.class);
    private static final String MARKER_EMAIL = "sample.arjun@matrimony.demo";

    private static final String PLACEHOLDER_JPEG = "/9j/4AAQSkZJRgABAQAAAQABAAD/2wBDAAgGBgcGBQgHBwcJCQgKDBQNDAsLDBkSEw8UHRofHh0aHBwgJC4nICIsIxwcKDcpLDAxNDQ0Hyc5PTgyPC4zNDL/2wBDAQkJCQwLDBgNDRgyIRwhMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjL/wAARCAABAAEDASIAAhEBAxEB/8QAFQABAQAAAAAAAAAAAAAAAAAAAAn/xAAUEAEAAAAAAAAAAAAAAAAAAAAA/8QAFQEBAQAAAAAAAAAAAAAAAAAAAAX/xAAUEQEAAAAAAAAAAAAAAAAAAAAA/9oADAMBAAIRAxEAPwCwAA8A/9k=";

    private static final List<String> PHOTO_URLS = List.of(
            "https://lh3.googleusercontent.com/aida-public/AB6AXuDh-f-KODG7L_MWYhkqsbMSfSHJJfyXKUNJM_fxumsCjhl-YoAUz0y0LECiuIAxjDQJXNpZBLI1U-ERkRuRZwyrlTRl5VJjpOTbuF4VeCw1zZXtZ6wNUlxDHuGHCa_VpcNA2JjTkJitlo5W3HNZ5F4LJaCxBEW2f8hTH4B5LK0T85ZbymgNp9YvIYV3MzqFHYcgXp7IWXK75pDzn1zzbXEnCLD_z4RptMKGsQEDwf63NPZp-Im7wD08LKrbDoGRMA447VF30zgx-LLh",
            "https://lh3.googleusercontent.com/aida-public/AB6AXuABsWN2B3VVxGVBeE3__38Hc2SLNCmCbgCzLXkKCozGK5jJ8hayukNR2RP_3OMhI12KKVhd0PLe3QVZqwDtpqUCXx6ClULt343hRm2vsIZYWmwKUxOtkqKHXkhe1qPw0K9cN2TBNiopKH2WHfYapZNboEfSE-6GmreAF4EtvplPfwtbwocrJyu1kVK1YEAdSYM0t3Cxw1WvXxgP4TP9cMh65CMiTBOre3NZtbfRhztmB6kHl552atfWCrjDSWYdPDolaZLo8wLYbLRQ",
            "https://lh3.googleusercontent.com/aida-public/AB6AXuDgNWp5ZKwdTZXPI2PGTAuZmBH57JpENZh_D5LmKrIufLfU4kTl3cbga7OJCzoNt5pX09Agdu8SnAt7VV83tXnNtGusaHxdrDAtH8y7VRibQ2eIFq7Ehgshl68w3uI_xRa_HqW-61NycW0ygcVlehdXRcSnUHF2Xyn-1KaoNyNke2A6rf7UbumKELmYuApmsol1ECmxMHUXCluK9xI0KGwK2-KeOD9D2Y7zXqU9Y-IgwZNgbSf94OVHRCDykNUa9tjGmTbKvEAJQfGJ",
            "https://lh3.googleusercontent.com/aida-public/AB6AXuDj44_63WZk5zXSoqOPXJYRs2HLEYc_79ne8R0Mp7-h99BcTCNAF5kKMMS6dXMg_dCKCBkHnx7moOIiXaHkmPgMWyiTrPRq6Up4KdaFW0G6WVPbrHAO0FQ1AC84kzmzOftg8oYbPTmb4WbC1U2sniwKCbaROntfeidVlRBnYc-3i94InzmgPn_3twNu1A3F8ekehVysvFr8f8MkKLqI1ZNDCWNl-KZnw1_dGyS3c0I2NYFnbfpfQa2dFKoPlppTAjUThwAVIyBy69sY",
            "https://lh3.googleusercontent.com/aida-public/AB6AXuDrtP9Eev-ZcyHHvcM3_ax-VKnEE2yB--clcIH5lJdpmntQhZpMof9CbSxD7Q-8tAn_6Fz7GhW-yC7o4xjclNfrkrAQ_hUE-GK7RcmF5nwItljzTfkckghAjf6eKfH8_h_5ToDah9tHghMZJFgXrszT9jvaRJgUxjNZLbWbmwOSPCexNnzbZ3SNHsapWwho11z-KWy8aVXL_Qc4gutrYh1gqyR5Ofn4LYok2hAn4VOZeXDjBPMHOOCj6sVr5c4wCgT8d9Z96DkHq7xL"
    );

    @Value("${app.sample-profiles.enabled:true}")
    private boolean enabled;

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    public SampleProfileDataInitializer(UserRepository userRepository,
                                        ProfileRepository profileRepository,
                                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!enabled || userRepository.existsByEmail(MARKER_EMAIL)) {
            return;
        }

        SampleProfile[] samples = {
                sample("Arjun", "Shah", "sample.arjun@matrimony.demo", "Male", 29, "Hindu", "Mumbai", "Maharashtra", "India", 0, true),
                sample("Priya", "Sharma", "sample.priya@matrimony.demo", "Female", 27, "Hindu", "Delhi", "Delhi", "India", 1, true),
                sample("Kabir", "Khan", "sample.kabir@matrimony.demo", "Male", 32, "Muslim", "Bangalore", "Karnataka", "India", 2, true),
                sample("Meera", "Patel", "sample.meera@matrimony.demo", "Female", 26, "Hindu", "London", "England", "UK", 3, false),
                sample("Rohan", "Desai", "sample.rohan@matrimony.demo", "Male", 31, "Hindu", "Pune", "Maharashtra", "India", 4, true),
                sample("Sneha", "Singh", "sample.sneha@matrimony.demo", "Female", 28, "Sikh", "Chandigarh", "Punjab", "India", 0, true),
                sample("Vikram", "Menon", "sample.vikram@matrimony.demo", "Male", 34, "Hindu", "Kochi", "Kerala", "India", 1, false),
                sample("Ananya", "Iyer", "sample.ananya@matrimony.demo", "Female", 25, "Hindu", "Chennai", "Tamil Nadu", "India", 2, true),
                sample("Aditya", "Thomas", "sample.aditya@matrimony.demo", "Male", 30, "Christian", "Kochi", "Kerala", "India", 3, true),
                sample("Fatima", "Ali", "sample.fatima@matrimony.demo", "Female", 29, "Muslim", "Hyderabad", "Telangana", "India", 4, true)
        };

        for (SampleProfile sample : samples) {
            createSampleProfile(sample);
        }

        log.info("Created {} sample matrimony profiles for homepage search", samples.length);
    }

    private void createSampleProfile(SampleProfile sample) {
        User user = new User();
        user.setFirstName(sample.firstName());
        user.setLastName(sample.lastName());
        user.setEmail(sample.email());
        user.setPassword(passwordEncoder.encode("Sample@123"));
        user.setProfileFor(ProfileFor.MYSELF);
        user.setRole(Role.USER);
        user.setEmailVerified(true);
        user.setEmailVerifiedAt(java.time.LocalDateTime.now());
        user = userRepository.save(user);

        Profile profile = new Profile();
        profile.setUser(user);
        profile.setFname(sample.firstName());
        profile.setLname(sample.lastName());
        profile.setGender(sample.gender());
        profile.setCaste(sample.community());
        profile.setDob(LocalDate.now().minusYears(sample.age()));
        profile.setHeight(170);
        profile.setWeight(65);
        profile.setMobile("9876543210");
        profile.setAddressLine1("Sample Address Line 1");
        profile.setCity(sample.city());
        profile.setDistrict(sample.city());
        profile.setState(sample.state());
        profile.setCountry(sample.country());
        profile.setPincode("400001");
        if (sample.verified()) {
            profile.setAadhaarNumber("123456789012");
        }

        byte[] photo = downloadPhoto(PHOTO_URLS.get(sample.photoIndex() % PHOTO_URLS.size()));
        profile.setPhoto(photo);
        profile.setPhotoContentType("image/jpeg");

        profileRepository.save(profile);
    }

    private byte[] downloadPhoto(String url) {
        return Base64.getDecoder().decode(PLACEHOLDER_JPEG);
    }

    private SampleProfile sample(String firstName,
                                 String lastName,
                                 String email,
                                 String gender,
                                 int age,
                                 String community,
                                 String city,
                                 String state,
                                 String country,
                                 int photoIndex,
                                 boolean verified) {
        return new SampleProfile(firstName, lastName, email, gender, age, community, city, state, country, photoIndex, verified);
    }

    private record SampleProfile(
            String firstName,
            String lastName,
            String email,
            String gender,
            int age,
            String community,
            String city,
            String state,
            String country,
            int photoIndex,
            boolean verified
    ) {
    }
}
