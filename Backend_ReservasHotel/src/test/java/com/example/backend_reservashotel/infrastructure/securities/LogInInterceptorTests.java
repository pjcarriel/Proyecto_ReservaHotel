package com.example.backend_reservashotel.infrastructure.securities;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogInInterceptorTests {
    private final LogInInterceptor interceptor = new LogInInterceptor();

    @Test
    void guardaLaHoraDeInicioYDejaPasarLaPeticion() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/habitacion");

        assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
        assertInstanceOf(Long.class, request.getAttribute("Inicio"));
    }

    @Test
    void registraLaDuracionSinFallar() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/reserva");
        MockHttpServletResponse response = new MockHttpServletResponse();
        interceptor.preHandle(request, response, new Object());

        assertDoesNotThrow(() -> interceptor.afterCompletion(request, response, new Object(), null));
    }

    @Test
    void sinHoraDeInicioNoFalla() {
        assertDoesNotThrow(() -> interceptor.afterCompletion(
                new MockHttpServletRequest(), new MockHttpServletResponse(), new Object(), null));
    }
}
