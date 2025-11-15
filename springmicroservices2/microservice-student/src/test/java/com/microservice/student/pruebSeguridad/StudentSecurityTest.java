package com.microservice.student.pruebSeguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.student.controller.StudentController;
import com.microservice.student.Service.IStudentService;
import com.microservice.student.entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentController.class)
public class StudentSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IStudentService studentService;

    @Autowired
    private ObjectMapper objectMapper;

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setName("Monica");
        student.setLastName("Carrera");
        student.setEmail("monica@example.com");
        student.setCourseId(1L);
    }

    @Test
    void createStudent_shouldFail_ifExtraFieldProvided() throws Exception {
        // JSON con campo extra "role"
        String studentJson = """
            {
                "name": "Monica",
                "lastName": "Carrera",
                "email": "monica@example.com",
                "courseId": 1,
                "role": "admin"
            }
        """;

        mockMvc.perform(post("/api/student/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson))
                .andExpect(status().isBadRequest()); // 400 ahora sí
    }

    @Test
    void deleteStudent_shouldFail_withoutAuth() throws Exception {
        mockMvc.perform(delete("/api/student/delete/1"))
                .andExpect(status().isUnauthorized()); // 401 ahora sí
    }
}
