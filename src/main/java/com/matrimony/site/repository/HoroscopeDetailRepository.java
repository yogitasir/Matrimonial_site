package com.matrimony.site.repository;

import com.matrimony.site.entity.HoroscopeDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HoroscopeDetailRepository extends JpaRepository<HoroscopeDetail, Long> {
    List<HoroscopeDetail> findByUserId(Long userId);
    Optional<HoroscopeDetail> findByIdAndUserId(Long id, Long userId);
}
