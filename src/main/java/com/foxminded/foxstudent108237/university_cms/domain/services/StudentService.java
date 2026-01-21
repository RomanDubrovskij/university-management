package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.models.Student;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.student.StudentCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.StudentNotFoundException;

import java.util.Optional;

public interface StudentService extends CrudService<Student, Integer>, PaginationService<Student> {

    Student createStudent(StudentCreateDto studentCreateDto);

    Student getByPersonUsername(String personUsername) throws StudentNotFoundException;

    Optional<Student> findWithMembershipsByPersonUsername(String personUsername);

    Optional<Student> findByPersonUsername(String personUsername);
}
