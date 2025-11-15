package com.microservice.student.pruebaIntegración;


import com.microservice.student.entity.Student;
import com.microservice.student.persistence.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class StudentRepositoryIT {

    @Container
    private static final MySQLContainer<?> mysql =
            new MySQLContainer<>("mysql:8.0")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired
    private StudentRepository repository;

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }


    @Test
    void guardarEstudiante() {
        Student s = new Student(null, "Monica", "Carrera", "moni@mail", 10L);
        Student saved = repository.save(s);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Monica");
    }


    @Test
    void listarEstudiantes() {
        repository.save(new Student(null, "Pablo", "Palacios", "pablo@mail", 20L));
        repository.save(new Student(null, "Dixie", "Peña", "dixie@mail", 30L));

        List<Student> list = (List<Student>) repository.findAll();

        assertThat(list).hasSizeGreaterThanOrEqualTo(2);
    }


    @Test
    void buscarPorId() {
        Student s = repository.save(new Student(null, "Carlos", "Hernández", "carlitos@mail", 10L));

        Optional<Student> found = repository.findById(s.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Carlos");
    }


    @Test
    void actualizarEstudiante() {
        Student s = repository.save(new Student(null, "Monica", "Carrera", "moni@mail", 15L));

        s.setName("Monica Actualizada");
        Student updated = repository.save(s);

        assertThat(updated.getName()).isEqualTo("Monica Actualizada");
    }


    @Test
    void eliminarEstudiante() {
        Student s = repository.save(new Student(null, "Marcos", "Velazquez", "marcos@mail", 40L));

        repository.deleteById(s.getId());

        Optional<Student> found = repository.findById(s.getId());
        assertThat(found).isEmpty();
    }


    @Test
    void buscarPorCourseId() {
        repository.save(new Student(null, "Monse", "Diaz", "monse@mail", 99L));

        List<Student> list = repository.findAllStudent(99L);

        assertThat(list).hasSize(1);
        assertThat(list.get(0).getCourseId()).isEqualTo(99L);
    }
}