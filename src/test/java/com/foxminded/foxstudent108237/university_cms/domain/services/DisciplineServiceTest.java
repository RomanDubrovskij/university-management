package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.DisciplineMapper;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.DisciplineMapperImpl;
import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.Teacher;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline.DisciplineDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.CourseNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.DisciplineNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.TeacherNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.implementation.DefaultDisciplineService;
import com.foxminded.foxstudent108237.university_cms.repositories.CourseRepository;
import com.foxminded.foxstudent108237.university_cms.repositories.DisciplineRepository;
import com.foxminded.foxstudent108237.university_cms.repositories.TeacherRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@SpringBootTest(classes = DefaultDisciplineService.class)
@Import(DisciplineMapperImpl.class)
class DisciplineServiceTest {

    @Autowired
    DisciplineService disciplineService;

    @MockitoBean
    DisciplineRepository disciplineRepository;
    @MockitoBean
    CourseRepository courseRepository;
    @MockitoBean
    TeacherRepository teacherRepository;
    @MockitoSpyBean
    DisciplineMapper disciplineMapper;

    private Integer disciplineId;
    private String name;

    @BeforeEach
    void setUp() {
        disciplineId = 1;
        name = "D1";
    }

    @Test
    void update_ifIdAndDtoIsCorrect_shouldUpdate() {
        DisciplineDto disciplineDto = new DisciplineDto(disciplineId, name);

        Discipline disciplineToUpdate = new Discipline("D2");

        Mockito.when(disciplineRepository.findById(disciplineId)).thenReturn(Optional.of(disciplineToUpdate));

        Discipline actual = disciplineService.update(disciplineId, disciplineDto);

        Assertions.assertEquals(disciplineDto.id(), actual.getId());
        Assertions.assertEquals(disciplineDto.name(), actual.getName());

        Mockito.verify(disciplineRepository, Mockito.times(1)).findById(disciplineId);
        Mockito.verify(disciplineMapper, Mockito.times(1)).updateFromDto(disciplineDto, disciplineToUpdate);
    }

    @Test
    void update_ifIdIncorrect_shouldThrowDisciplineNotFoundException() {
        DisciplineDto disciplineDto = new DisciplineDto(disciplineId, name);

        Mockito.when(disciplineRepository.findById(disciplineId)).thenReturn(Optional.empty());

        Assertions.assertThrows(DisciplineNotFoundException.class, () -> disciplineService.update(disciplineId, disciplineDto));

        Mockito.verify(disciplineRepository, Mockito.times(1)).findById(disciplineId);
    }

    @Test
    void addCourse_ifDisciplineAndCourseIdIsCorrect_shouldAddCourseAndReturnDiscipline() {
        Integer courseId = 3;

        Course courseToAdd = new Course(courseId);

        Set<Course> courses = new HashSet<>(Set.of(
                new Course(1),
                new Course(2)
        ));

        Set<Course> expectedCourses = new HashSet<>(courses);
        expectedCourses.add(courseToAdd);

        Discipline discipline = new Discipline(name);
        discipline.setCourses(courses);

        Mockito.when(disciplineRepository.findWithCoursesById(disciplineId)).thenReturn(Optional.of(discipline));
        Mockito.when(courseRepository.findWithDisciplinesById(courseId)).thenReturn(Optional.of(courseToAdd));

        Discipline actual = disciplineService.addCourse(disciplineId, courseId);

        Assertions.assertEquals(discipline, actual);

        Set<Course> actualCourses = actual.getCourses();

        Assertions.assertEquals(expectedCourses.size(), actualCourses.size());
        Assertions.assertIterableEquals(expectedCourses, actualCourses);

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithCoursesById(disciplineId);
        Mockito.verify(courseRepository, Mockito.times(1)).findWithDisciplinesById(courseId);
    }

    @Test
    void addCourse_ifDisciplineIdIsIncorrect_shouldThrowDisciplineNotFoundException() {
        Integer courseId = 1;

        Mockito.when(disciplineRepository.findWithCoursesById(disciplineId)).thenReturn(Optional.empty());
        Mockito.when(courseRepository.findWithDisciplinesById(courseId)).thenReturn(Optional.of(new Course()));

        Assertions.assertThrows(DisciplineNotFoundException.class, () -> disciplineService.addCourse(disciplineId, courseId));

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithCoursesById(disciplineId);
    }

    @Test
    void addCourse_ifCourseIdIsIncorrect_shouldThrowCourseNotFoundException() {
        Integer courseId = 1;

        Mockito.when(disciplineRepository.findWithCoursesById(disciplineId)).thenReturn(Optional.of(new Discipline()));
        Mockito.when(courseRepository.findWithDisciplinesById(courseId)).thenReturn(Optional.empty());

        Assertions.assertThrows(CourseNotFoundException.class, () -> disciplineService.addCourse(disciplineId, courseId));

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithCoursesById(disciplineId);
        Mockito.verify(courseRepository, Mockito.times(1)).findWithDisciplinesById(courseId);
    }

    @Test
    void removeCourse_ifDisciplineAndCourseIdIsCorrect_shouldRemoveCourseAndReturnDiscipline() {
        Integer courseId = 1;

        Course courseToRemove = new Course(courseId);

        Discipline discipline = new Discipline(name);
        discipline.setCourses(new HashSet<>(Set.of(courseToRemove)));

        Mockito.when(disciplineRepository.findWithCoursesById(disciplineId)).thenReturn(Optional.of(discipline));
        Mockito.when(courseRepository.findWithDisciplinesById(courseId)).thenReturn(Optional.of(courseToRemove));

        Discipline actual = disciplineService.removeCourse(disciplineId, courseId);

        Assertions.assertEquals(discipline, actual);

        Assertions.assertTrue(actual.getCourses().isEmpty());

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithCoursesById(disciplineId);
        Mockito.verify(courseRepository, Mockito.times(1)).findWithDisciplinesById(courseId);
    }

    @Test
    void removeCourse_ifDisciplineIdIsIncorrect_shouldThrowDisciplineNotFoundException() {
        Integer courseId = 1;

        Mockito.when(disciplineRepository.findWithCoursesById(disciplineId)).thenReturn(Optional.empty());
        Mockito.when(courseRepository.findWithDisciplinesById(courseId)).thenReturn(Optional.of(new Course()));

        Assertions.assertThrows(DisciplineNotFoundException.class, () -> disciplineService.removeCourse(disciplineId, courseId));

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithCoursesById(disciplineId);
    }

    @Test
    void removeCourse_ifCourseIdIsIncorrect_shouldThrowCourseNotFoundException() {
        Integer courseId = 1;

        Mockito.when(disciplineRepository.findWithCoursesById(disciplineId)).thenReturn(Optional.of(new Discipline()));
        Mockito.when(courseRepository.findWithDisciplinesById(courseId)).thenReturn(Optional.empty());

        Assertions.assertThrows(CourseNotFoundException.class, () -> disciplineService.removeCourse(disciplineId, courseId));

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithCoursesById(disciplineId);
        Mockito.verify(courseRepository, Mockito.times(1)).findWithDisciplinesById(courseId);
    }

    @Test
    void addTeacher_ifDisciplineAndTeacherIdIsCorrect_shouldAddTeacherAndReturnDiscipline() {
        Integer teacherId = 3;

        Teacher teacherToAdd = new Teacher(3);

        Set<Teacher> teachers = new HashSet<>(Set.of(
                new Teacher(1),
                new Teacher(2)
        ));

        Set<Teacher> expectedTeachers = new HashSet<>(teachers);
        expectedTeachers.add(teacherToAdd);

        Discipline discipline = new Discipline(name);
        discipline.setTeachers(teachers);

        Mockito.when(disciplineRepository.findWithTeachersById(disciplineId)).thenReturn(Optional.of(discipline));
        Mockito.when(teacherRepository.findWithDisciplinesById(teacherId)).thenReturn(Optional.of(teacherToAdd));

        Discipline actual = disciplineService.addTeacher(disciplineId, teacherId);

        Assertions.assertEquals(discipline, actual);

        Set<Teacher> actualTeachers = actual.getTeachers();

        Assertions.assertEquals(expectedTeachers.size(), actualTeachers.size());
        Assertions.assertIterableEquals(expectedTeachers, actualTeachers);

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithTeachersById(disciplineId);
        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(teacherId);
    }

    @Test
    void addTeacher_ifDisciplineIdIsIncorrect_shouldThrowDisciplineNotFoundException() {
        Integer teacherId = 1;

        Mockito.when(disciplineRepository.findWithTeachersById(disciplineId)).thenReturn(Optional.empty());
        Mockito.when(teacherRepository.findWithDisciplinesById(teacherId)).thenReturn(Optional.of(new Teacher()));

        Assertions.assertThrows(DisciplineNotFoundException.class, () -> disciplineService.addTeacher(disciplineId, teacherId));

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithTeachersById(disciplineId);
    }

    @Test
    void addTeacher_ifTeacherIdIsIncorrect_shouldThrowTeacherNotFoundException() {
        Integer teacherId = 1;

        Mockito.when(disciplineRepository.findWithTeachersById(disciplineId)).thenReturn(Optional.of(new Discipline()));
        Mockito.when(teacherRepository.findWithDisciplinesById(teacherId)).thenReturn(Optional.empty());

        Assertions.assertThrows(TeacherNotFoundException.class, () -> disciplineService.addTeacher(disciplineId, teacherId));

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithTeachersById(disciplineId);
        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(teacherId);
    }

    @Test
    void removeTeacher_ifDisciplineAndTeacherIdIsCorrect_shouldRemoveTeacherAndReturnDiscipline() {
        Integer teacherId = 1;

        Teacher teacherToRemove = new Teacher(1);

        Discipline discipline = new Discipline(name);
        discipline.setTeachers(new HashSet<>(Set.of(teacherToRemove)));

        Mockito.when(disciplineRepository.findWithTeachersById(disciplineId)).thenReturn(Optional.of(discipline));
        Mockito.when(teacherRepository.findWithDisciplinesById(teacherId)).thenReturn(Optional.of(teacherToRemove));

        Discipline actual = disciplineService.removeTeacher(disciplineId, teacherId);

        Assertions.assertEquals(discipline, actual);

        Assertions.assertTrue(actual.getTeachers().isEmpty());

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithTeachersById(disciplineId);
        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(teacherId);
    }

    @Test
    void removeTeacher_ifDisciplineIdIsIncorrect_shouldThrowDisciplineNotFoundException() {
        Integer teacherId = 1;

        Mockito.when(disciplineRepository.findWithTeachersById(disciplineId)).thenReturn(Optional.empty());
        Mockito.when(teacherRepository.findWithDisciplinesById(teacherId)).thenReturn(Optional.of(new Teacher()));

        Assertions.assertThrows(DisciplineNotFoundException.class, () -> disciplineService.removeTeacher(disciplineId, teacherId));

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithTeachersById(disciplineId);
    }

    @Test
    void removeTeacher_ifTeacherIdIsIncorrect_shouldThrowTeacherNotFoundException() {
        Integer teacherId = 1;

        Mockito.when(disciplineRepository.findWithTeachersById(disciplineId)).thenReturn(Optional.of(new Discipline()));
        Mockito.when(teacherRepository.findWithDisciplinesById(teacherId)).thenReturn(Optional.empty());

        Assertions.assertThrows(TeacherNotFoundException.class, () -> disciplineService.removeTeacher(disciplineId, teacherId));

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithTeachersById(disciplineId);
        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(teacherId);
    }

    @Test
    void findByName_ifNameIsCorrect_shouldReturnDiscipline() {
        Discipline expected = new Discipline(name);

        Mockito.when(disciplineRepository.findByName(name)).thenReturn(Optional.of(expected));

        Discipline actual = disciplineService.findByName(name).orElseThrow();

        Assertions.assertEquals(expected, actual);

        Mockito.verify(disciplineRepository, Mockito.times(1)).findByName(name);
    }

    @Test
    void findByName_ifNameIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(disciplineRepository.findByName(name)).thenReturn(Optional.empty());

        Optional<Discipline> actual = disciplineService.findByName(name);

        Assertions.assertTrue(actual.isEmpty());

        Mockito.verify(disciplineRepository, Mockito.times(1)).findByName(name);
    }

    @Test
    void findWithCoursesById_ifDisciplineIdIsCorrect_shouldReturnDiscipline() {
        Discipline expected = new Discipline(name);
        expected.addCourse(new Course());

        Mockito.when(disciplineRepository.findWithCoursesById(disciplineId)).thenReturn(Optional.of(expected));

        Discipline actual = disciplineService.findWithCoursesById(disciplineId).orElseThrow();

        Assertions.assertEquals(expected, actual);
        Assertions.assertFalse(actual.getCourses().isEmpty());

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithCoursesById(disciplineId);
    }

    @Test
    void findWithCoursesById_ifDisciplineIdIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(disciplineRepository.findWithCoursesById(disciplineId)).thenReturn(Optional.empty());

        Optional<Discipline> actual = disciplineService.findWithCoursesById(disciplineId);

        Assertions.assertTrue(actual.isEmpty());

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithCoursesById(disciplineId);
    }

    @Test
    void findWithTeachersById_ifDisciplineIdIsCorrect_shouldReturnDiscipline() {
        Discipline expected = new Discipline(name);
        expected.addTeacher(new Teacher());

        Mockito.when(disciplineRepository.findWithTeachersById(disciplineId)).thenReturn(Optional.of(expected));

        Discipline actual = disciplineService.findWithTeachersById(disciplineId).orElseThrow();

        Assertions.assertEquals(expected, actual);
        Assertions.assertFalse(actual.getTeachers().isEmpty());

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithTeachersById(disciplineId);
    }

    @Test
    void findWithTeachersById_ifDisciplineIdIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(disciplineRepository.findWithTeachersById(disciplineId)).thenReturn(Optional.empty());

        Optional<Discipline> actual = disciplineService.findWithTeachersById(disciplineId);

        Assertions.assertTrue(actual.isEmpty());

        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithTeachersById(disciplineId);
    }
}
