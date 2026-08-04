package com.matrimony.site.serviceImpl;

import com.matrimony.site.entity.FamilyDetail;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.FamilyDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FamilyDetailServiceImpl {

    @Autowired
    private FamilyDetailRepository familyDetailRepository;

    public FamilyDetail saveFamilyDetail(FamilyDetail familyDetail, User user) {
        List<FamilyDetail> existing = familyDetailRepository.findByUserId(user.getId());
        if (!existing.isEmpty()) {
            return updateFamilyDetail(existing.get(0).getId(), familyDetail, user);
        }
        familyDetail.setId(null);
        familyDetail.setUser(user);
        return familyDetailRepository.save(familyDetail);
    }

    @Transactional(readOnly = true)
    public List<FamilyDetail> getAllFamilyDetails() {
        return familyDetailRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<FamilyDetail> getFamilyDetailsByUser(Long userId) {
        return familyDetailRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Optional<FamilyDetail> getFamilyDetailById(Long id) {
        return familyDetailRepository.findById(id);
    }

    public FamilyDetail updateFamilyDetail(Long id, FamilyDetail familyDetail, User user) {
        FamilyDetail existing = familyDetailRepository.findByIdAndUserId(id, user.getId()).orElse(null);
        if (existing == null) {
            return null;
        }

        existing.setFatherName(familyDetail.getFatherName());
        existing.setMotherName(familyDetail.getMotherName());
        existing.setFatherOccupation(familyDetail.getFatherOccupation());
        existing.setMotherOccupation(familyDetail.getMotherOccupation());
        existing.setSiblingDetails(familyDetail.getSiblingDetails());
        existing.setFamilyType(familyDetail.getFamilyType());
        existing.setFamilyValues(familyDetail.getFamilyValues());
        existing.setFamilyLocation(familyDetail.getFamilyLocation());
        existing.setFamilyStatus(familyDetail.getFamilyStatus());
        existing.setFamilyContact(familyDetail.getFamilyContact());

        return familyDetailRepository.save(existing);
    }

    public boolean deleteFamilyDetail(Long id, User user) {
        if (familyDetailRepository.findByIdAndUserId(id, user.getId()).isPresent()) {
            familyDetailRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
