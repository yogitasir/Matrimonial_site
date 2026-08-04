package com.matrimony.site.serviceImpl;

import com.matrimony.site.dto.FullProfileResponse;
import com.matrimony.site.entity.*;
import com.matrimony.site.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ConnectedProfileService {

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private ConnectionRequestRepository connectionRequestRepository;

    @Autowired
    private EducationDetailRepository educationDetailRepository;

    @Autowired
    private FamilyDetailRepository familyDetailRepository;

    @Autowired
    private HoroscopeDetailRepository horoscopeDetailRepository;

    public Optional<FullProfileResponse> getFullProfile(Long viewerUserId, Long profileId) {
        Profile profile = profileRepository.findByIdWithUser(profileId).orElse(null);
        if (profile == null) {
            return Optional.empty();
        }

        User owner = profile.getUser();
        if (!canViewFullProfile(viewerUserId, owner.getId())) {
            return Optional.empty();
        }

        return Optional.of(toFullProfileResponse(profile));
    }

    public boolean canViewFullProfile(Long viewerUserId, Long profileOwnerUserId) {
        if (viewerUserId.equals(profileOwnerUserId)) {
            return true;
        }
        return connectionRequestRepository.findActiveBetweenUsers(
                viewerUserId,
                profileOwnerUserId,
                List.of(ConnectionRequestStatus.ACCEPTED)
        ).isPresent();
    }

    private FullProfileResponse toFullProfileResponse(Profile profile) {
        User user = profile.getUser();
        Long userId = user.getId();

        Integer age = profile.getDob() != null
                ? Period.between(profile.getDob(), LocalDate.now()).getYears()
                : null;

        String displayName = buildDisplayName(profile);

        FullProfileResponse response = new FullProfileResponse();
        response.setId(profile.getId());
        response.setDisplayName(displayName);
        response.setAge(age);
        response.setGender(profile.getGender());
        response.setCommunity(profile.getCaste());
        response.setPhotoUrl("/profile/photo/" + profile.getId());

        response.setFname(profile.getFname());
        response.setMname(profile.getMname());
        response.setLname(profile.getLname());
        response.setDob(profile.getDob());
        response.setHeight(profile.getHeight());
        response.setWeight(profile.getWeight());
        response.setBloodGroup(profile.getBloodGroup());
        response.setDisability(profile.getDisability());
        response.setLens(profile.getLens());
        response.setSpectacles(profile.getSpectacles());
        response.setComplexion(profile.getComplexion());
        response.setPersonality(profile.getPersonality());
        response.setMobile(profile.getMobile());

        response.setAddressLine1(profile.getAddressLine1());
        response.setAddressLine2(profile.getAddressLine2());
        response.setLandmark(profile.getLandmark());
        response.setCity(profile.getCity());
        response.setDistrict(profile.getDistrict());
        response.setState(profile.getState());
        response.setCountry(profile.getCountry());
        response.setPincode(profile.getPincode());

        response.setAadhaarMasked(maskAadhaar(profile.getAadhaarNumber()));
        response.setPanMasked(maskPan(profile.getPanNumber()));

        educationDetailRepository.findByUserId(userId).stream().findFirst()
                .ifPresent(ed -> response.setEducation(mapEducation(ed)));
        familyDetailRepository.findByUserId(userId).stream().findFirst()
                .ifPresent(fd -> response.setFamily(mapFamily(fd)));
        horoscopeDetailRepository.findByUserId(userId).stream().findFirst()
                .ifPresent(hd -> response.setHoroscope(mapHoroscope(hd)));

        return response;
    }

    private String buildDisplayName(Profile profile) {
        String middle = profile.getMname() != null && !profile.getMname().isBlank()
                ? " " + profile.getMname()
                : "";
        return profile.getFname() + middle + " " + profile.getLname();
    }

    private FullProfileResponse.EducationInfo mapEducation(EducationDetail ed) {
        return new FullProfileResponse.EducationInfo(
                ed.getHighestEducation(),
                ed.getInstitution(),
                ed.getFieldOfStudy(),
                ed.getGraduationYear(),
                ed.getOccupation(),
                ed.getCompanyName(),
                ed.getAnnualIncome(),
                ed.getSkills()
        );
    }

    private FullProfileResponse.FamilyInfo mapFamily(FamilyDetail fd) {
        return new FullProfileResponse.FamilyInfo(
                fd.getFatherName(),
                fd.getMotherName(),
                fd.getFatherOccupation(),
                fd.getMotherOccupation(),
                fd.getSiblingDetails(),
                fd.getFamilyType(),
                fd.getFamilyValues(),
                fd.getFamilyLocation(),
                fd.getFamilyStatus(),
                fd.getFamilyContact()
        );
    }

    private FullProfileResponse.HoroscopeInfo mapHoroscope(HoroscopeDetail hd) {
        return new FullProfileResponse.HoroscopeInfo(
                hd.getHoroscopeAvailable(),
                hd.getDateOfBirth(),
                hd.getBirthTimeKnown(),
                hd.getTimeOfBirth(),
                hd.getPlaceOfBirth(),
                hd.getManglikStatus(),
                hd.getMoonSign(),
                hd.getHoroscopeMatchingPreference()
        );
    }

    private String maskAadhaar(String aadhaar) {
        if (aadhaar == null || aadhaar.length() < 4) {
            return null;
        }
        return "XXXX-XXXX-" + aadhaar.substring(aadhaar.length() - 4);
    }

    private String maskPan(String pan) {
        if (pan == null || pan.length() < 4) {
            return null;
        }
        return "XXXXX" + pan.substring(5);
    }
}
