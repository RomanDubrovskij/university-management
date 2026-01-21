package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.models.Teacher;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher.TeacherCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher.TeacherDisciplineDto;

import java.util.Optional;

public interface TeacherService extends CrudService<Teacher, Integer>, PaginationService<Teacher> {

    Teacher createTeacher(TeacherCreateDto teacherCreateDto);

    Teacher addDiscipline(TeacherDisciplineDto teacherDisciplineDto);

    Teacher removeDiscipline(TeacherDisciplineDto teacherDisciplineDto);

    Optional<Teacher> findByPersonUsername(String username);
}
