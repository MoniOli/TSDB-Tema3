package com.microservice.Course.service;

import com.microservice.Course.entity.Course;
import com.microservice.Course.http.response.StudentByCourseResponse;

import java.util.List;

public interface ICourseService {

    List<Course> findAll();

    Course findById(Long id);

    Course save(Course course);

    void deleteById(Long id);  //  Nuevo método

    StudentByCourseResponse findStudentsByCourseId(Long IdCourse);
}

