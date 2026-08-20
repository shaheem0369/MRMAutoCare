package com.mrmautocare.controller;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AuthControllerTests {

    @Test
    void loginRouteUsesBrandedLoginView() {
        assertThat(new AuthController().login()).isEqualTo("login");
    }
}
