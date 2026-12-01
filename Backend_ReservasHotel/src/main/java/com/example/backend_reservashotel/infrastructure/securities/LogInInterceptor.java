package com.example.backend_reservashotel.infrastructure.securities;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.jspecify.annotations.Nullable;
import org.springframework.web.servlet.HandlerInterceptor;

// Registra en el log cada petición a la API: método, ruta, código de respuesta y duración
public class LogInInterceptor implements HandlerInterceptor {
    private static final Logger logs = LoggerFactory.getLogger(LogInInterceptor.class);
    private static final String INICIO = "Inicio";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        request.setAttribute(INICIO, System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler, @Nullable Exception ex) throws Exception {
        if (request.getAttribute(INICIO) instanceof Long starter) {
            long duration = System.currentTimeMillis() - starter;
            logs.info("{} {} -> {} ({} ms)", request.getMethod(), request.getRequestURI(),
                    response.getStatus(), duration);
        }
    }
}
