package com.mrmautocare.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityConfigTests {

    private final SecurityConfig config = new SecurityConfig();

    @Test
    void configuredAdministratorUsesAnEncodedPassword() {
        PasswordEncoder encoder = config.passwordEncoder();
        UserDetailsService users = config.userDetailsService(encoder, "admin", "Admin@123");

        UserDetails administrator = users.loadUserByUsername("admin");

        assertThat(administrator.getAuthorities()).extracting("authority").containsExactly("ROLE_ADMIN");
        assertThat(encoder.matches("Admin@123", administrator.getPassword())).isTrue();
        assertThat(administrator.getPassword()).doesNotContain("Admin@123");
    }
}
