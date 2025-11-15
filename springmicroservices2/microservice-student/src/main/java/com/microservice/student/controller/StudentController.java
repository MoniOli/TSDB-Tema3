package com.microservice.student.controller;

import com.microservice.student.entity.Student;
import com.microservice.student.Service.IStudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000") // Permite peticiones desde el frontend
@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired
    private IStudentService studentService;

    // CREAR (INSERT) -> POST /api/student/create
    @PostMapping("/create")
    public ResponseEntity<Student> saveStudent(@RequestBody Student student) {
        // Guardar el estudiante (JPA asigna el ID)
        studentService.save(student);
        // Devolver 201 + el JSON del estudiante creado
        return ResponseEntity.status(HttpStatus.CREATED).body(student);
    }

    // LEER TODOS -> GET /api/student/all
    @GetMapping("/all")
    public ResponseEntity<List<Student>> findAllStudent() {
        return ResponseEntity.ok(studentService.findAll());
    }

    // BUSCAR POR ID -> GET /api/student/search/{id}
    @GetMapping("/search/{id}")
    public ResponseEntity<Student> findById(@PathVariable Long id) {
        Student student = studentService.findById(id);
        if (student == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(student);
    }

    // LEER POR ID DE CURSO -> GET /api/student/search-by-course/{idCourse}
    @GetMapping("/search-by-course/{idCourse}")
    public ResponseEntity<List<Student>> findByIdCourse(@PathVariable Long idCourse) {
        return ResponseEntity.ok(studentService.findByIdCourse(idCourse));
    }

    // ACTUALIZAR (UPDATE) -> PUT /api/student/update/{id}
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @RequestBody Student updatedStudent) {
        Student existingStudent = studentService.findById(id);
        if (existingStudent == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Estudiante no encontrado");
        }

        existingStudent.setName(updatedStudent.getName());
        existingStudent.setLastName(updatedStudent.getLastName());
        existingStudent.setEmail(updatedStudent.getEmail());
        existingStudent.setCourseId(updatedStudent.getCourseId());

        studentService.save(existingStudent);
        return ResponseEntity.ok("Estudiante actualizado correctamente");
    }

    // ELIMINAR (DELETE) -> DELETE /api/student/delete/{id}
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        Student existingStudent = studentService.findById(id);
        if (existingStudent == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Estudiante no encontrado");
        }

        studentService.deleteById(id);
        return ResponseEntity.ok("Estudiante eliminado correctamente");
    }
}
