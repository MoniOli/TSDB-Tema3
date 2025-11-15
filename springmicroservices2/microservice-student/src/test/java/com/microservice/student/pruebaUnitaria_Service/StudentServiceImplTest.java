package com.microservice.student.pruebaUnitaria_Service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.microservice.student.Service.StudentServiceImpl;
import com.microservice.student.entity.Student;
import com.microservice.student.persistence.StudentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
//import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository repository;

    @InjectMocks
    private StudentServiceImpl service;

    //para guardar estudiante
    @Test
    void cuandoGuardoEstudiante_entoncesRetornaEstudianteGuardado() {
            Student input = new Student(null, "Monica", "Carrera", "moni@gmail.com", 1L);
            Student saved = new Student(1L, "Monica", "Carrera", "moni@gmail.com", 1L);
            when(repository.save(any(Student.class))).thenReturn(saved);

            Student result = service.save(input);

        assertNotNull(result);
        //assertEquals(1L, result.getId());
        verify(repository).save(input);

    }
    // Buscar por ID
    @Test
    void cuandoBuscoPorId_entoncesRetornaEstudiante() {
        Student student = new Student(1L, "Monica", "Carrera", "moni@gmail.com", 1L);

        when(repository.findById(1L)).thenReturn(Optional.of(student));

        Student result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Monica", result.getName());
        verify(repository).findById(1L);
    }

    // Actualizar estudiante
    @Test
    void cuandoActualizoEstudiante_entoncesRetornaEstudianteActualizado() {
        Student existing = new Student(1L, "Violeta", "Morales", "viole@gmail.com", 1L);
        Student changes = new Student(null, "Luis", "Olivares", "luis@gmail.com", 2L);
        Student updated = new Student(1L, "Luis", "Olivares", "luis@gmail.com", 2L);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Student.class))).thenReturn(updated);

        Student result = service.update(1L, changes);

        assertEquals("Luis", result.getName());
        assertEquals(2L, result.getCourseId());
        verify(repository).findById(1L);
        verify(repository).save(existing);
    }

    // Eliminar estudiante existente
    @Test
    void cuandoEliminoEstudiante_entoncesDeleteEsEjecutado() {

        service.deleteById(1L);

        verify(repository).deleteById(1L);
    }

    // Buscar por id de curso
    @Test
    void cuandoBuscoPorIdCurso_entoncesRetornaListaEstudiantes() {
        List<Student> students = Arrays.asList(
                new Student(1L, "Monica", "Carrera", "ana@gmail.com", 1L),
                new Student(2L, "Jaime", "Robles", "jaime@gmail.com", 1L)
        );

        when(repository.findAllStudent(1L)).thenReturn(students);

        List<Student> result = service.findByIdCourse(1L);

        assertEquals(2, result.size());
        //verify(repository).findById(1L);
    }
}


