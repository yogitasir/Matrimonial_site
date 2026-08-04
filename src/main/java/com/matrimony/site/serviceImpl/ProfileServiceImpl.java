package com.matrimony.site.serviceImpl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.matrimony.site.entity.Profile;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.ProfileRepository;
import com.matrimony.site.util.ProfileUtil;

@Service
@Transactional
public class ProfileServiceImpl implements ProfileUtil {

    @Autowired
    private ProfileRepository profileRepository;

    @Override
    public Profile saveProfile(Profile profile,
                               User user,
                               MultipartFile photo,
                               MultipartFile aadhaarPdf,
                               MultipartFile panPdf) {

        Optional<Profile> existing = profileRepository.findByUserId(user.getId());
        if (existing.isPresent()) {
            return updateProfile(existing.get().getId(), profile, user, photo, aadhaarPdf, panPdf);
        }

        profile.setId(null);
        profile.setUser(user);
        applyFiles(profile, photo, aadhaarPdf, panPdf);

        return profileRepository.save(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Profile> getAllProfiles() {
        return profileRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Profile getProfileById(Long id) {
        return profileRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Profile> getProfileByUserId(Long userId) {
        return profileRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Profile> getOwnedProfileById(Long id, Long userId) {
        return profileRepository.findByIdWithUser(id)
                .filter(profile -> profile.getUser().getId().equals(userId));
    }

    @Override
    public Profile updateProfile(Long id,
                                 Profile profile,
                                 User user,
                                 MultipartFile photo,
                                 MultipartFile aadhaarPdf,
                                 MultipartFile panPdf) {

        Profile existingProfile = profileRepository.findByIdWithUser(id).orElse(null);
        if (existingProfile == null || !existingProfile.getUser().getId().equals(user.getId())) {
            return null;
        }

        copyProfileFields(existingProfile, profile);
        applyFiles(existingProfile, photo, aadhaarPdf, panPdf);

        return profileRepository.save(existingProfile);
    }

    @Override
    public boolean deleteProfile(Long id, User user) {
        Profile existingProfile = profileRepository.findByIdWithUser(id).orElse(null);
        if (existingProfile != null && existingProfile.getUser().getId().equals(user.getId())) {
            profileRepository.deleteById(id);
            return true;
        }
        return false;
    }

    private void copyProfileFields(Profile target, Profile source) {
        target.setFname(source.getFname());
        target.setMname(source.getMname());
        target.setLname(source.getLname());
        target.setGender(source.getGender());
        target.setCaste(source.getCaste());
        target.setDob(source.getDob());
        target.setHeight(source.getHeight());
        target.setWeight(source.getWeight());
        target.setBloodGroup(source.getBloodGroup());
        target.setDisability(source.getDisability());
        target.setLens(source.getLens());
        target.setSpectacles(source.getSpectacles());
        target.setComplexion(source.getComplexion());
        target.setPersonality(source.getPersonality());
        target.setMobile(source.getMobile());
        target.setAddressLine1(source.getAddressLine1());
        target.setAddressLine2(source.getAddressLine2());
        target.setLandmark(source.getLandmark());
        target.setCity(source.getCity());
        target.setDistrict(source.getDistrict());
        target.setState(source.getState());
        target.setCountry(source.getCountry());
        target.setPincode(source.getPincode());
        target.setAadhaarNumber(source.getAadhaarNumber());
        target.setPanNumber(source.getPanNumber());
    }

    private void applyFiles(Profile profile,
                            MultipartFile photo,
                            MultipartFile aadhaarPdf,
                            MultipartFile panPdf) {
        try {
            if (photo != null && !photo.isEmpty()) {
                profile.setPhoto(photo.getBytes());
                profile.setPhotoContentType(photo.getContentType());
            }
            if (aadhaarPdf != null && !aadhaarPdf.isEmpty()) {
                profile.setAadhaarPdf(aadhaarPdf.getBytes());
            }
            if (panPdf != null && !panPdf.isEmpty()) {
                profile.setPanPdf(panPdf.getBytes());
            }
        } catch (Exception e) {
            throw new RuntimeException("Error while saving files", e);
        }
    }
}
