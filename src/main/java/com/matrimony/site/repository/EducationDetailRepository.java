package com.matrimony.site.repository;

import com.matrimony.site.entity.EducationDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EducationDetailRepository extends JpaRepository<EducationDetail, Long> {

    List<EducationDetail> findByUserId(Long userId);

    Optional<EducationDetail> findByIdAndUserId(Long id, Long userId);
}
