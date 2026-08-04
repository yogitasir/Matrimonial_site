package com.matrimony.site.serviceImpl;

import com.matrimony.site.entity.HoroscopeDetail;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.HoroscopeDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class HoroscopeDetailServiceImpl {

    @Autowired
    private HoroscopeDetailRepository horoscopeDetailRepository;

    public HoroscopeDetail saveHoroscopeDetail(HoroscopeDetail horoscopeDetail, User user, MultipartFile kundliFile) {
        List<HoroscopeDetail> existing = horoscopeDetailRepository.findByUserId(user.getId());
        if (!existing.isEmpty()) {
            return updateHoroscopeDetail(existing.get(0).getId(), horoscopeDetail, user, kundliFile);
        }
        horoscopeDetail.setId(null);
        horoscopeDetail.setUser(user);
        if (kundliFile != null && !kundliFile.isEmpty()) {
            try {
                horoscopeDetail.setKundliPdf(kundliFile.getBytes());
                horoscopeDetail.setKundliFileName(kundliFile.getOriginalFilename());
            } catch (Exception e) {
                throw new RuntimeException("Error while saving kundli file", e);
            }
        }
        return horoscopeDetailRepository.save(horoscopeDetail);
    }

    @Transactional(readOnly = true)
    public List<HoroscopeDetail> getAllHoroscopeDetails() {
        return horoscopeDetailRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<HoroscopeDetail> getHoroscopeDetailsByUser(Long userId) {
        return horoscopeDetailRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Optional<HoroscopeDetail> getHoroscopeDetailById(Long id) {
        return horoscopeDetailRepository.findById(id);
    }

    public HoroscopeDetail updateHoroscopeDetail(Long id, HoroscopeDetail horoscopeDetail, User user, MultipartFile kundliFile) {
        HoroscopeDetail existing = horoscopeDetailRepository.findByIdAndUserId(id, user.getId()).orElse(null);
        if (existing == null) {
            return null;
        }

        existing.setHoroscopeAvailable(horoscopeDetail.getHoroscopeAvailable());
        existing.setDateOfBirth(horoscopeDetail.getDateOfBirth());
        existing.setBirthTimeKnown(horoscopeDetail.getBirthTimeKnown());
        existing.setTimeOfBirth(horoscopeDetail.getTimeOfBirth());
        existing.setPlaceOfBirth(horoscopeDetail.getPlaceOfBirth());
        existing.setManglikStatus(horoscopeDetail.getManglikStatus());
        existing.setMoonSign(horoscopeDetail.getMoonSign());
        existing.setHoroscopeMatchingPreference(horoscopeDetail.getHoroscopeMatchingPreference());

        if (kundliFile != null && !kundliFile.isEmpty()) {
            try {
                existing.setKundliPdf(kundliFile.getBytes());
                existing.setKundliFileName(kundliFile.getOriginalFilename());
            } catch (Exception e) {
                throw new RuntimeException("Error while saving kundli file", e);
            }
        }

        return horoscopeDetailRepository.save(existing);
    }

    public boolean deleteHoroscopeDetail(Long id, User user) {
        if (horoscopeDetailRepository.findByIdAndUserId(id, user.getId()).isPresent()) {
            horoscopeDetailRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
