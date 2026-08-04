package com.matrimony.site.serviceImpl;

import com.matrimony.site.entity.EducationDetail;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.EducationDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EducationDetailServiceImpl {

    @Autowired
    private EducationDetailRepository educationDetailRepository;

    public EducationDetail saveEducationDetail(EducationDetail educationDetail, User user) {
        List<EducationDetail> existing = educationDetailRepository.findByUserId(user.getId());
        if (!existing.isEmpty()) {
            return updateEducationDetail(existing.get(0).getId(), educationDetail, user);
        }
        educationDetail.setId(null);
        educationDetail.setUser(user);
        return educationDetailRepository.save(educationDetail);
    }

    @Transactional(readOnly = true)
    public List<EducationDetail> getAllEducationDetails() {
        return educationDetailRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<EducationDetail> getEducationDetailsByUser(Long userId) {
        return educationDetailRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Optional<EducationDetail> getEducationDetailById(Long id) {
        return educationDetailRepository.findById(id);
    }

    public EducationDetail updateEducationDetail(Long id, EducationDetail educationDetail, User user) {
        EducationDetail existing = educationDetailRepository.findByIdAndUserId(id, user.getId()).orElse(null);
        if (existing == null) {
            return null;
        }

        existing.setHighestEducation(educationDetail.getHighestEducation());
        existing.setInstitution(educationDetail.getInstitution());
        existing.setFieldOfStudy(educationDetail.getFieldOfStudy());
        existing.setGraduationYear(educationDetail.getGraduationYear());
        existing.setOccupation(educationDetail.getOccupation());
        existing.setCompanyName(educationDetail.getCompanyName());
        existing.setAnnualIncome(educationDetail.getAnnualIncome());
        existing.setSkills(educationDetail.getSkills());

        return educationDetailRepository.save(existing);
    }

    public boolean deleteEducationDetail(Long id, User user) {
        if (educationDetailRepository.findByIdAndUserId(id, user.getId()).isPresent()) {
            educationDetailRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
