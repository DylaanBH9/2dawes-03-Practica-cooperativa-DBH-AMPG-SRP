package edu.iesrafaelalberti.dwes.helloserver;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de contrato escrita antes de implementar {@code GET /api/info}.
 *
 * <p>En el primer paso debe fallar porque la ruta todavía no existe, no por un
 * error de compilación.</p>
 */
@WebMvcTest(HelloController.class)
class InfoEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void servesInfoContractAsJson() throws Exception {
        mockMvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.application").value("hello-server"))
                .andExpect(jsonPath("$.purpose").value("observe-server-execution"));
    }
}
