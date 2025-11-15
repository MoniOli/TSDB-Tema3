package com.microservice.Course.PruebaAceptacion;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.Course.controller.CourseController;
import com.microservice.Course.entity.Course;
import com.microservice.Course.http.response.StudentByCourseResponse;
import com.microservice.Course.service.ICourseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseController.class)
class CourseAcceptanceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ICourseService courseService;

    @Test
    void crearCurso_deberiaRetornar201YCursoCreado() throws Exception {
        Course courseToCreate = new Course();
        courseToCreate.setName("Matemáticas");
        courseToCreate.setTeacher("Profesor X");

        Course courseSaved = new Course();
        courseSaved.setId(1L);
        courseSaved.setName("Matemáticas");
        courseSaved.setTeacher("Profesor X");

        when(courseService.save(any(Course.class))).thenReturn(courseSaved);

        mockMvc.perform(
                        post("/api/course")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(courseToCreate))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Matemáticas"))
                .andExpect(jsonPath("$.teacher").value("Profesor X"));
    }

    @Test
    void obtenerCursoPorId_existente_deberiaRetornar200YCurso() throws Exception {
        Long id = 1L;

        Course existing = new Course();
        existing.setId(id);
        existing.setName("Historia");
        existing.setTeacher("Profesor Y");

        when(courseService.findById(id)).thenReturn(existing);

        mockMvc.perform(get("/api/course/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Historia"))
                .andExpect(jsonPath("$.teacher").value("Profesor Y"));
    }

    @Test
    void obtenerCursoPorId_noExistente_deberiaRetornar404ConMensaje() throws Exception {
        Long idInexistente = 999L;

        when(courseService.findById(idInexistente)).thenReturn(null);

        mockMvc.perform(get("/api/course/{id}", idInexistente))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Curso no encontrado"));
    }

    @Test
    void actualizarCurso_existente_deberiaRetornar200YCursoActualizado() throws Exception {
        Long id = 1L;

        Course existing = new Course();
        existing.setId(id);
        existing.setName("Biología");
        existing.setTeacher("Profesor Z");

        Course updatedData = new Course();
        updatedData.setName("Biología Avanzada");
        updatedData.setTeacher("Dra. Jane Doe");

        Course updatedSaved = new Course();
        updatedSaved.setId(id);
        updatedSaved.setName("Biología Avanzada");
        updatedSaved.setTeacher("Dra. Jane Doe");

        when(courseService.findById(id)).thenReturn(existing);
        when(courseService.save(any(Course.class))).thenReturn(updatedSaved);

        mockMvc.perform(
                        put("/api/course/{id}", id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updatedData))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Biología Avanzada"))
                .andExpect(jsonPath("$.teacher").value("Dra. Jane Doe"));
    }

    @Test
    void actualizarCurso_noExistente_deberiaRetornar404ConMensaje() throws Exception {
        Long idInexistente = 999L;

        when(courseService.findById(idInexistente)).thenReturn(null);

        Course updatedData = new Course();
        updatedData.setName("Cualquier");
        updatedData.setTeacher("Cualquiera");

        mockMvc.perform(
                        put("/api/course/{id}", idInexistente)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updatedData))
                )
                .andExpect(status().isNotFound())
                .andExpect(content().string("Curso no encontrado"));
    }

    @Test
    void eliminarCurso_existente_deberiaRetornar200YMensaje() throws Exception {
        Long id = 1L;

        Course existing = new Course();
        existing.setId(id);
        existing.setName("Química");
        existing.setTeacher("Profesor Q");

        when(courseService.findById(id)).thenReturn(existing);
        doNothing().when(courseService).deleteById(id);

        mockMvc.perform(delete("/api/course/{id}", id))
                .andExpect(status().isOk())
                .andExpect(content().string("Curso eliminado correctamente"));
    }

    @Test
    void eliminarCurso_noExistente_deberiaRetornar404ConMensaje() throws Exception {
        Long idInexistente = 999L;

        when(courseService.findById(idInexistente)).thenReturn(null);

        mockMvc.perform(delete("/api/course/{id}", idInexistente))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Curso no encontrado"));
    }

    @Test
    void obtenerEstudiantesPorCurso_cuandoNoHay_deberiaRetornar404ConMensaje() throws Exception {
        Long courseId = 10L;

        when(courseService.findStudentsByCourseId(courseId)).thenReturn(null);

        mockMvc.perform(get("/api/course/{courseId}/students", courseId))
                .andExpect(status().isNotFound())
                .andExpect(content().string("No se encontraron estudiantes para este curso"));
    }

    @Test
    void obtenerEstudiantesPorCurso_conEstudiantes_deberiaRetornar200() throws Exception {
        Long courseId = 1L;

        StudentByCourseResponse response = StudentByCourseResponse.builder()
                .courseName("Programación")
                .teacher("Profesor Z")
                .studentDTOList(Collections.emptyList())
                .build();

        when(courseService.findStudentsByCourseId(courseId)).thenReturn(response);

        mockMvc.perform(get("/api/course/{courseId}/students", courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseName").value("Programación"))
                .andExpect(jsonPath("$.teacher").value("Profesor Z"))
                .andExpect(jsonPath("$.studentDTOList").isArray());
    }
}
