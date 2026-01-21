package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline.DisciplineDto;

import java.util.Optional;

public interface DisciplineService extends CrudService<Discipline, Integer>, PaginationService<Discipline> {

    Discipline update(Integer id, DisciplineDto disciplineDto);

    Discipline addCourse(Integer disciplineId, Integer courseId);

    Discipline removeCourse(Integer disciplineId, Integer courseId);

    Discipline addTeacher(Integer disciplineId, Integer teacherId);

    Discipline removeTeacher(Integer disciplineId, Integer teacherId);

    Optional<Discipline> findByName(String name);

    Optional<Discipline> findWithCoursesById(Integer id);

    Optional<Discipline> findWithTeachersById(Integer id);
}
