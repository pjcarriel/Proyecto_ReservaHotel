package com.example.backend_reservashotel.infrastructure.config;

import com.example.backend_reservashotel.infrastructure.securities.JWTServices;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SecurityRolesTests.RutasPrueba.class)
@Import({SecurityConfig.class, JWTServices.class, SecurityRolesTests.RutasPrueba.class})
@TestPropertySource(properties = {
        "app.cors.allowed-origins=http://localhost:4200",
        "jwt.secret=8hwE1MqQ7W2sRFAqqDOJo+p2QJCJTXwxtoIex32R8bA=",
        "jwt.expiration=60000"
})
class SecurityRolesTests {
    @Autowired private MockMvc mvc;
    @Autowired private JWTServices jwt;

    @ParameterizedTest
    @CsvSource({
            "GET,/api/v1/tipo-habitacion", "POST,/api/v1/tipo-habitacion",
            "GET,/api/v1/habitacion", "DELETE,/api/v1/habitacion/1",
            "GET,/api/v1/usuario", "POST,/api/v1/reserva", "GET,/api/v1/huesped"
    })
    void sinTokenDevuelve401(String metodo, String ruta) throws Exception {
        mvc.perform(request(HttpMethod.valueOf(metodo), ruta))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.result").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"GET", "POST", "PUT", "PATCH", "DELETE"})
    void usuariosSoloPermitenAdmin(String metodo) throws Exception {
        String ruta = metodo.equals("GET") || metodo.equals("POST") ? "/api/v1/usuario" : "/api/v1/usuario/1";
        mvc.perform(request(HttpMethod.valueOf(metodo), ruta).header("Authorization", token("RECEPCIONISTA")))
                .andExpect(status().isForbidden());
        mvc.perform(request(HttpMethod.valueOf(metodo), ruta).header("Authorization", token("ADMIN")))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @CsvSource({
            "GET,/api/v1/tipo-habitacion", "GET,/api/v1/tipo-habitacion/1",
            "POST,/api/v1/tipo-habitacion", "PUT,/api/v1/tipo-habitacion/1",
            "GET,/api/v1/habitacion", "GET,/api/v1/habitacion/1",
            "POST,/api/v1/habitacion", "PUT,/api/v1/habitacion/1",
            "POST,/api/v1/huesped", "POST,/api/v1/reserva", "PATCH,/api/v1/reserva/1/cancelar"
    })
    void ambosRolesPermitenConsultarCrearYEditar(String metodo, String ruta) throws Exception {
        for (String rol : new String[]{"ADMIN", "RECEPCIONISTA"}) {
            mvc.perform(request(HttpMethod.valueOf(metodo), ruta).header("Authorization", token(rol)))
                    .andExpect(status().isOk());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/v1/tipo-habitacion/1", "/api/v1/habitacion/1"})
    void soloAdminEliminaTiposYHabitaciones(String ruta) throws Exception {
        mvc.perform(request(HttpMethod.DELETE, ruta).header("Authorization", token("RECEPCIONISTA")))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.message").value("Acceso denegado"));
        mvc.perform(request(HttpMethod.DELETE, ruta).header("Authorization", token("ADMIN")))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"token.invalido.123", "", "no-es-jwt"})
    void tokenInvalidoDevuelve401(String token) throws Exception {
        mvc.perform(request(HttpMethod.GET, "/api/v1/habitacion").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenExpiradoDevuelve401() throws Exception {
        JWTServices expirado = new JWTServices("8hwE1MqQ7W2sRFAqqDOJo+p2QJCJTXwxtoIex32R8bA=", -1000);
        mvc.perform(request(HttpMethod.GET, "/api/v1/tipo-habitacion")
                        .header("Authorization", "Bearer " + expirado.generar("prueba", "ADMIN")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rolDesconocidoDevuelve403() throws Exception {
        mvc.perform(request(HttpMethod.GET, "/api/v1/habitacion").header("Authorization", token("OTRO")))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginYEstadoSonPublicos() throws Exception {
        mvc.perform(request(HttpMethod.POST, "/api/v1/auth/login")).andExpect(status().isOk());
        mvc.perform(request(HttpMethod.GET, "/api/v1/health")).andExpect(status().isOk());
    }

    @Test
    void preflightDeAngularNoNecesitaToken() throws Exception {
        mvc.perform(options("/api/v1/habitacion")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "DELETE")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    private String token(String rol) {
        return "Bearer " + jwt.generar("prueba-" + rol, rol);
    }

    // Respuestas sin reglas de negocio para comprobar la cadena HTTP y los JWT reales.
    @RestController
    static class RutasPrueba {
        @RequestMapping({"/api/v1/tipo-habitacion", "/api/v1/tipo-habitacion/{id}",
                "/api/v1/habitacion", "/api/v1/habitacion/{id}",
                "/api/v1/usuario", "/api/v1/usuario/{id}",
                "/api/v1/huesped", "/api/v1/reserva", "/api/v1/reserva/{id}/cancelar",
                "/api/v1/auth/login", "/api/v1/health"})
        public String responder() { return "ok"; }
    }
}
