package com.campusops.tenant;

import com.campusops.tenant.dto.CreateInviteRequest;
import com.campusops.tenant.dto.CreateInviteResult;
import com.campusops.tenant.dto.InviteResponse;
import com.campusops.tenant.entity.CollegeEntity;
import com.campusops.tenant.entity.CollegeStatus;
import com.campusops.tenant.repository.CollegeRepository;
import com.campusops.tenant.service.InviteService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.flyway.enabled=false",
        "app.seed.enabled=false",
        "spring.mail.username="
})
@ActiveProfiles("test")
public class InviteFlowTests {

    @Autowired
    private InviteService inviteService;

    @Autowired
    private CollegeRepository collegeRepository;

    @Test
    public void createAndAcceptInvite() {
        CollegeEntity college = new CollegeEntity();
        college.setCollegeName("Test College");
        college.setCollegeCode("TCODE");
        college.setContactEmail("contact@test.local");
        college.setStatus(CollegeStatus.ACTIVE);
        CollegeEntity savedCollege = collegeRepository.save(college);

        CreateInviteRequest request = new CreateInviteRequest("dean@test.local", "DEAN");
        CreateInviteResult result = inviteService.create(savedCollege.getId(), request);

        InviteResponse invite = result.invite();
        Assertions.assertEquals("PENDING", invite.inviteStatus().name());
        Assertions.assertNotNull(result.inviteToken());

        // Accept using the raw token
        InviteResponse accepted = inviteService.accept(result.inviteToken());
        Assertions.assertEquals("ACCEPTED", accepted.inviteStatus().name());
    }
}
