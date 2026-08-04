package com.matrimony.site.util;


import com.matrimony.site.entity.Profile;
import com.matrimony.site.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface ProfileUtil {
    Profile saveProfile(Profile profile,
                        User user,
                        MultipartFile photo,
                        MultipartFile aadhaarPdf,
                        MultipartFile panPdf);

    List<Profile> getAllProfiles();

    Profile getProfileById(Long id);

    Optional<Profile> getProfileByUserId(Long userId);

    Optional<Profile> getOwnedProfileById(Long id, Long userId);

    Profile updateProfile(Long id,
                          Profile profile,
                          User user,
                          MultipartFile photo,
                          MultipartFile aadhaarPdf,
                          MultipartFile panPdf);

    boolean deleteProfile(Long id, User user);
}
