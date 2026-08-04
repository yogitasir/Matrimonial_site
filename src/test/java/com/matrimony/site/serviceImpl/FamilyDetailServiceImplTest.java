package com.matrimony.site.serviceImpl;

import com.matrimony.site.entity.FamilyDetail;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.FamilyDetailRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FamilyDetailServiceImplTest {

    @Mock
    private FamilyDetailRepository familyDetailRepository;

    @InjectMocks
    private FamilyDetailServiceImpl familyDetailService;

    @Test
    void saveFamilyDetailShouldAttachUserAndPersist() {
        User user = new User();
        user.setId(1L);

        FamilyDetail familyDetail = new FamilyDetail();
        familyDetail.setFatherName("John");
        familyDetail.setMotherName("Mary");

        when(familyDetailRepository.save(any(FamilyDetail.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FamilyDetail saved = familyDetailService.saveFamilyDetail(familyDetail, user);

        assertEquals(user.getId(), saved.getUser().getId());
        verify(familyDetailRepository).save(familyDetail);
    }
}
