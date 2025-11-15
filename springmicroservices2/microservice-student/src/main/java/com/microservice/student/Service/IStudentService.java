package com.microservice.student.Service;

import com.microservice.student.entity.Student;
import java.util.List;

public interface IStudentService {

    List<Student> findAll();

    Student findById(Long id);

    Student save(Student student);

    Student update(Long id, Student student);

    void deleteById(Long id); //  Nuevo método

    List<Student> findByIdCourse(Long idCourse);
}
