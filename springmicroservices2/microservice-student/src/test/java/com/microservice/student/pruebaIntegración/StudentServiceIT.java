package com.microservice.student.pruebaIntegración;

import com.microservice.student.entity.Student;
import com.microservice.student.Service.StudentServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
public class StudentServiceIT {

    @Container
    private static final MySQLContainer<?> mysql =
            new MySQLContainer<>("mysql:8.0")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired
    private StudentServiceImpl service;

    @DynamicPropertySource
    static void config(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }


    @Test
    void guardarEstudianteService() {
        Student s = new Student(null, "Raquel", "Gomez", "raquel@gmail", 20L);
        Student saved = service.save(s);

        assertNotNull(saved.getId());
        assertEquals("Raquel", saved.getName());
    }


    @Test
    void listarEstudiantesService() {
        service.save(new Student(null, "Paola", "Morales", "paola@gmail", 80L));
        List<Student> students = service.findAll();

        assertTrue(students.size() >= 1);
    }


    @Test
    void buscarPorIdService() {
        Student s = service.save(new Student(null, "Amalia", "Mejia", "amalia@gmail", 50L));

        Student found = service.findById(s.getId());

        assertEquals("Amalia", found.getName());
    }


    @Test
    void actualizarEstudianteService() {
        Student s = service.save(new Student(null, "Sebastian", "Aguilar", "sebas@gmail", 60L));

        Student updatedData = new Student(null, "Sebastian Updated", "Aguilar", "sebas@gmail", 60L);

        Student updated = service.update(s.getId(), updatedData);

        assertEquals("Sebastian Updated", updated.getName());
    }


    @Test
    void eliminarEstudianteService() {
        Student s = service.save(new Student(null, "Estrella","Sargento", "estrellita@gmail", 25L));

        service.deleteById(s.getId());

        assertThrows(RuntimeException.class, () -> service.findById(s.getId()));
    }


    @Test
    void buscarPorCourseIdService() {
        service.save(new Student(null, "Guillermo", "Jimenez", "memo@gmail", 200L));

        List<Student> result = service.findByIdCourse(200L);

        assertEquals(1, result.size());
        assertEquals(200L, result.get(0).getCourseId());
    }
}
