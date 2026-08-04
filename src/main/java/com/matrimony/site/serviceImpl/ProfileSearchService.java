package com.matrimony.site.serviceImpl;

import com.matrimony.site.dto.PagedProfileResponse;
import com.matrimony.site.dto.ProfileCardResponse;
import com.matrimony.site.entity.Profile;
import com.matrimony.site.repository.ProfileRepository;
import com.matrimony.site.specification.ProfileSpecifications;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProfileSearchService {

    @Autowired
    private ProfileRepository profileRepository;

    public PagedProfileResponse searchProfiles(
            String lookingFor,
            Integer minAge,
            Integer maxAge,
            String community,
            String location,
            String sort,
            int page,
            int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 24);

        String gender = mapLookingForToGender(lookingFor);
        Sort sortOrder = "recently-active".equalsIgnoreCase(sort)
                ? Sort.by(Sort.Direction.DESC, "updatedAt")
                : Sort.by(Sort.Direction.DESC, "createdAt");

        Pageable pageable = PageRequest.of(safePage, safeSize, sortOrder);
        Specification<Profile> spec = buildSpecification(gender, minAge, maxAge, community, location);

        Page<Profile> result = profileRepository.findAll(spec, pageable);
        List<ProfileCardResponse> cards = result.getContent().stream()
                .map(this::toCard)
                .toList();

        return new PagedProfileResponse(
                cards,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private String mapLookingForToGender(String lookingFor) {
        if (lookingFor == null || lookingFor.isBlank()) {
            return null;
        }
        return switch (lookingFor.trim().toUpperCase()) {
            case "GROOM", "MALE" -> "Male";
            case "BRIDE", "FEMALE" -> "Female";
            default -> null;
        };
    }

    private Specification<Profile> buildSpecification(
            String gender,
            Integer minAge,
            Integer maxAge,
            String community,
            String location) {

        List<Specification<Profile>> specs = new ArrayList<>();
        specs.add(ProfileSpecifications.hasPhoto());

        Specification<Profile> genderSpec = ProfileSpecifications.hasGender(gender);
        if (genderSpec != null) {
            specs.add(genderSpec);
        }

        Specification<Profile> minAgeSpec = ProfileSpecifications.minAge(minAge);
        if (minAgeSpec != null) {
            specs.add(minAgeSpec);
        }

        Specification<Profile> maxAgeSpec = ProfileSpecifications.maxAge(maxAge);
        if (maxAgeSpec != null) {
            specs.add(maxAgeSpec);
        }

        Specification<Profile> communitySpec = ProfileSpecifications.hasCommunity(community);
        if (communitySpec != null) {
            specs.add(communitySpec);
        }

        Specification<Profile> locationSpec = ProfileSpecifications.matchesLocation(location);
        if (locationSpec != null) {
            specs.add(locationSpec);
        }

        return Specification.allOf(specs);
    }

    private ProfileCardResponse toCard(Profile profile) {
        String displayName = profile.getFname();
        if (profile.getLname() != null && !profile.getLname().isBlank()) {
            displayName = displayName + " " + profile.getLname().charAt(0) + ".";
        }

        Integer age = null;
        if (profile.getDob() != null) {
            age = Period.between(profile.getDob(), LocalDate.now()).getYears();
        }

        boolean verified = profile.getAadhaarNumber() != null && !profile.getAadhaarNumber().isBlank();

        return new ProfileCardResponse(
                profile.getId(),
                displayName,
                age,
                profile.getGender(),
                profile.getCity(),
                profile.getState(),
                profile.getCaste(),
                "/profile/photo/" + profile.getId(),
                verified
        );
    }
}
