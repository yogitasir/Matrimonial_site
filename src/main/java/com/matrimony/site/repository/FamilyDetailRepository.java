package com.matrimony.site.repository;

import com.matrimony.site.entity.FamilyDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FamilyDetailRepository extends JpaRepository<FamilyDetail, Long> {

    List<FamilyDetail> findByUserId(Long userId);

    Optional<FamilyDetail> findByIdAndUserId(Long id, Long userId);
}
