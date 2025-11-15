package com.microservice.student.PruebaSistema;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.student.persistence.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudentSistemaTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        // Limpiar la BD antes de cada prueba
        studentRepository.deleteAll();
    }

    @Test
    void testSystemFlow() throws Exception {

        // 1) Crear nuevo estudiante
        String newStudentJson = """
                {
                  "name": "Ana",
                  "lastName": "Lopez",
                  "email": "ana@example.com",
                  "courseId": 3
                }
                """;

        String postResponse = mockMvc.perform(post("/api/student/create")  // coincide con el Controller
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newStudentJson))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name", is("Ana")))   // campo "name" (no "nombre")
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extraer ID generado del JSON de respuesta
        Long studentId = objectMapper.readTree(postResponse).get("id").asLong();

        // Aquí puedes continuar con:
        // 2) GET /api/student/all
        // 3) PUT /api/student/update/{id}
        // 4) GET /api/student/search/{id}
        // 5) DELETE /api/student/delete/{id}
        // 6) Verificar 404 al buscar de nuevo
    }
}
