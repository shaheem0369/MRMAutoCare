package com.mrmautocare.controller;

import com.mrmautocare.mongodb.service.JobCardService;
import com.mrmautocare.service.ServiceBookingService;
import com.mrmautocare.service.SparePartService;
import com.mrmautocare.service.VehicleService;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class JobCardControllerTests {

    @Test
    void deletesLegacyJobCardWithBlankMongoIdWithoutCreatingDoubleSlashUrl() {
        JobCardService jobCards = mock(JobCardService.class);
        JobCardController controller = new JobCardController(
                jobCards,
                mock(VehicleService.class),
                mock(ServiceBookingService.class),
                mock(SparePartService.class));

        String view = controller.deleteByQuery("", new RedirectAttributesModelMap());

        verify(jobCards).delete("");
        assertThat(view).isEqualTo("redirect:/job-cards");
    }
}
