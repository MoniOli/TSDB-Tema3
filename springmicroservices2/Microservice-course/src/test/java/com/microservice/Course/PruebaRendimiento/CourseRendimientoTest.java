package com.microservice.Course.PruebaRendimiento;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CourseRendimientoTest {

    @Autowired
    private MockMvc mockMvc;

    private int iterations;

    @BeforeEach
    void setUp() {
        // Número de veces que vas a llamar al endpoint
        iterations = 100;
    }

    @Test
    void testFindAllPerformance() throws Exception {
        long start = System.currentTimeMillis();

        for (int i = 0; i < iterations; i++) {
            mockMvc.perform(MockMvcRequestBuilders.get("/api/course"))
                    .andExpect(status().isOk());
        }

        long end = System.currentTimeMillis();
        long totalTime = end - start;

        System.out.println("Tiempo total para " + iterations + " peticiones: " + totalTime + " ms");
        System.out.println("Promedio por petición: " + (totalTime / (double) iterations) + " ms");

        // Si quieres, puedes poner un límite “máximo aceptable”
        // Por ejemplo: 100 peticiones en menos de 5 segundos:
        long maxAllowed = 5000; // ms
        assert totalTime < maxAllowed : "El endpoint es demasiado lento";
    }
}



