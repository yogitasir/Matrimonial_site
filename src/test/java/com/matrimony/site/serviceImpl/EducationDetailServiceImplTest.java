package com.matrimony.site.serviceImpl;

import com.matrimony.site.entity.EducationDetail;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.EducationDetailRepository;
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
class EducationDetailServiceImplTest {

    @Mock
    private EducationDetailRepository educationDetailRepository;

    @InjectMocks
    private EducationDetailServiceImpl educationDetailService;

    @Test
    void saveEducationDetailShouldAttachUserAndPersist() {
        User user = new User();
        user.setId(2L);

        EducationDetail educationDetail = new EducationDetail();
        educationDetail.setHighestEducation("MBA");
        educationDetail.setInstitution("IIM");

        when(educationDetailRepository.save(any(EducationDetail.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EducationDetail saved = educationDetailService.saveEducationDetail(educationDetail, user);

        assertEquals(user.getId(), saved.getUser().getId());
        verify(educationDetailRepository).save(educationDetail);
    }
}
