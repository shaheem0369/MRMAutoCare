package com.mrmautocare.exception;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTests {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void businessRulesReturnHttpConflict() {
        ExtendedModelMap model = new ExtendedModelMap();
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/vehicles/save");

        String view = handler.businessError(new BusinessRuleException("Blocked"), model, response, request, new RedirectAttributesModelMap());

        assertThat(view).isEqualTo("error/500");
        assertThat(response.getStatus()).isEqualTo(409);
        assertThat(model.get("message")).isEqualTo("Blocked");
    }

    @Test
    void blockedDeletesReturnToTheEntityListWithAFlashMessage() {
        ExtendedModelMap model = new ExtendedModelMap();
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/vehicles/1001/delete");
        request.setServletPath("/vehicles/1001/delete");
        RedirectAttributesModelMap flash = new RedirectAttributesModelMap();

        String view = handler.businessError(new BusinessRuleException("Vehicle is used by a booking."), model, response, request, flash);

        assertThat(view).isEqualTo("redirect:/vehicles");
        assertThat(flash.getFlashAttributes().get("errorMessage")).isEqualTo("Vehicle is used by a booking.");
    }

    @Test
    void missingResourcesReturnHttpNotFound() {
        ExtendedModelMap model = new ExtendedModelMap();
        MockHttpServletResponse response = new MockHttpServletResponse();

        String view = handler.notFound(new ResourceNotFoundException("Missing"), model, response);

        assertThat(view).isEqualTo("error/404");
        assertThat(response.getStatus()).isEqualTo(404);
    }
}
