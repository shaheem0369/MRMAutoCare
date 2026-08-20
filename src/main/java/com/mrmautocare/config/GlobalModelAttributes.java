package com.mrmautocare.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.Year;
import java.security.Principal;

@ControllerAdvice
public class GlobalModelAttributes {
    @Value("${mrmautocare.brand.name}")
    private String brandName;
    @Value("${mrmautocare.brand.tagline}")
    private String brandTagline;
    @Value("${mrmautocare.brand.logo-path}")
    private String brandLogo;

    @ModelAttribute("brandName") public String brandName() { return brandName; }
    @ModelAttribute("brandTagline") public String brandTagline() { return brandTagline; }
    @ModelAttribute("brandLogo") public String brandLogo() { return brandLogo; }
    @ModelAttribute("currentYear") public int currentYear() { return Year.now().getValue(); }
    @ModelAttribute("signedInUser") public String signedInUser(Principal principal) {
        return principal == null ? null : principal.getName();
    }
}
