package com.matrimony.site.specification;

import com.matrimony.site.entity.Profile;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public final class ProfileSpecifications {

    private ProfileSpecifications() {
    }

    public static Specification<Profile> hasGender(String gender) {
        if (gender == null || gender.isBlank()) {
            return null;
        }
        return (root, query, cb) -> cb.equal(cb.lower(root.get("gender")), gender.trim().toLowerCase());
    }

    public static Specification<Profile> minAge(Integer minAge) {
        if (minAge == null) {
            return null;
        }
        LocalDate maxDob = LocalDate.now().minusYears(minAge);
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("dob"), maxDob);
    }

    public static Specification<Profile> maxAge(Integer maxAge) {
        if (maxAge == null) {
            return null;
        }
        LocalDate minDob = LocalDate.now().minusYears(maxAge);
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dob"), minDob);
    }

    public static Specification<Profile> hasCommunity(String community) {
        if (community == null || community.isBlank() || "all".equalsIgnoreCase(community.trim())) {
            return null;
        }
        return (root, query, cb) -> cb.equal(cb.lower(root.get("caste")), community.trim().toLowerCase());
    }

    public static Specification<Profile> matchesLocation(String location) {
        if (location == null || location.isBlank()) {
            return null;
        }
        String pattern = "%" + location.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("city")), pattern),
                cb.like(cb.lower(root.get("state")), pattern),
                cb.like(cb.lower(root.get("district")), pattern),
                cb.like(cb.lower(root.get("country")), pattern)
        );
    }

    public static Specification<Profile> hasPhoto() {
        return (root, query, cb) -> cb.isNotNull(root.get("phototype"));
    }
}
