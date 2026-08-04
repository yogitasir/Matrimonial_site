package com.matrimony.site.serviceImpl;

import com.matrimony.site.dto.AdminCreateUserRequest;
import com.matrimony.site.dto.AdminUpdateUserRequest;
import com.matrimony.site.dto.UserResponse;
import com.matrimony.site.entity.Role;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.EducationDetailRepository;
import com.matrimony.site.repository.FamilyDetailRepository;
import com.matrimony.site.repository.HoroscopeDetailRepository;
import com.matrimony.site.repository.ProfileRepository;
import com.matrimony.site.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AdminUserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private EducationDetailRepository educationDetailRepository;

    @Autowired
    private FamilyDetailRepository familyDetailRepository;

    @Autowired
    private HoroscopeDetailRepository horoscopeDetailRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return toResponse(user);
    }

    public UserResponse createUser(AdminCreateUserRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setProfileFor(request.getProfileFor());
        user.setRole(Role.USER);
        user.setEmailVerified(true);
        user.setEmailVerifiedAt(java.time.LocalDateTime.now());

        return toResponse(userRepository.save(user));
    }

    public UserResponse updateUser(Long id, AdminUpdateUserRequest request, String adminEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admin account cannot be modified");
        }

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getProfileFor() != null) {
            user.setProfileFor(request.getProfileFor());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String email = request.getEmail().trim().toLowerCase();
            if (!email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
                throw new IllegalArgumentException("Email already registered");
            }
            user.setEmail(email);
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return toResponse(userRepository.save(user));
    }

    public void deleteUser(Long id, String adminEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admin account cannot be deleted");
        }
        if (user.getEmail().equalsIgnoreCase(adminEmail)) {
            throw new IllegalArgumentException("You cannot delete your own account");
        }

        Long userId = user.getId();
        profileRepository.findByUserId(userId).ifPresent(profileRepository::delete);
        educationDetailRepository.findByUserId(userId).forEach(educationDetailRepository::delete);
        familyDetailRepository.findByUserId(userId).forEach(familyDetailRepository::delete);
        horoscopeDetailRepository.findByUserId(userId).forEach(horoscopeDetailRepository::delete);
        userRepository.delete(user);
    }

    private UserResponse toResponse(User user) {
        Long profileId = profileRepository.findByUserId(user.getId())
                .map(com.matrimony.site.entity.Profile::getId)
                .orElse(null);

        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getProfileFor(),
                user.getRole(),
                profileId,
                profileId == null ? null : "/profile/photo/" + profileId,
                Boolean.TRUE.equals(user.getEmailVerified()),
                user.getEmailVerifiedAt()
        );
    }
}
