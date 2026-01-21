package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.CourseMapper;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.CourseMapperImpl;
import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
import com.foxminded.foxstudent108237.university_cms.domain.models.Major;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseDisciplineDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.CourseNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.DisciplineNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.MajorNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.implementation.DefaultCourseService;
import com.foxminded.foxstudent108237.university_cms.repositories.CourseRepository;
import com.foxminded.foxstudent108237.university_cms.repositories.DisciplineRepository;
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

@SpringBootTest(classes = DefaultCourseService.class)
@Import(CourseMapperImpl.class)
class CourseServiceTest {

    @Autowired
    CourseService courseService;

    @MockitoBean
    CourseRepository courseRepository;
    @MockitoBean
    DisciplineRepository disciplineRepository;
    @MockitoBean
    MajorService majorService;
    @MockitoSpyBean
    CourseMapper courseMapper;

    private Integer id;
    private Integer yearOfStudy;
    private Integer academicYear;
    private String majorName;

    @BeforeEach
    void setUp() {
        id = 1;
        yearOfStudy = 2000;
        academicYear = 1;
        majorName = "Test";
    }

    @Test
    void createCourse_ifDtoIsCorrect_shouldCreate() {
        CourseCreateDto dto = new CourseCreateDto(yearOfStudy, academicYear, majorName);

        Major major = new Major(majorName);

        Mockito.when(majorService.getByName(majorName)).thenReturn(major);
        Mockito.when(courseRepository.save(Mockito.any(Course.class))).thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        Course actual = courseService.createCourse(dto);

        Assertions.assertEquals(yearOfStudy, actual.getYearOfStudy());
        Assertions.assertEquals(academicYear, actual.getAcademicYear());
        Assertions.assertEquals(major, actual.getMajor());
        Assertions.assertTrue(major.getCourses().contains(actual));

        Mockito.verify(majorService, Mockito.times(1)).getByName(dto.majorName());
        Mockito.verify(courseMapper, Mockito.times(1)).toCourseFromCreateDto(dto);
        Mockito.verify(courseRepository, Mockito.times(1)).save(Mockito.any(Course.class));
    }

    @Test
    void createCourse_ifMajorNameInDtoIsIncorrect_shouldThrowMajorNotFoundException() {
        CourseCreateDto dto = new CourseCreateDto(null, null, majorName);

        Mockito.when(majorService.getByName(majorName)).thenThrow(MajorNotFoundException.class);

        Assertions.assertThrows(MajorNotFoundException.class, () -> courseService.createCourse(dto));

        Mockito.verify(majorService, Mockito.times(1)).getByName(majorName);
    }

    @Test
    void update_ifIdAndCourseCreateDtoWithUpdateMajor_shouldUpdate() {
        String newMajorName = "Test1";

        CourseEditDto dto = new CourseEditDto(id, 2001, 2, newMajorName);

        Major newMajor = new Major(newMajorName);

        Major majorToUpdate = new Major(majorName);

        Course courseToUpdate = new Course(id);
        courseToUpdate.setYearOfStudy(yearOfStudy);
        courseToUpdate.setAcademicYear(academicYear);
        majorToUpdate.addCourse(courseToUpdate);

        Mockito.when(courseRepository.findById(id)).thenReturn(Optional.of(courseToUpdate));
        Mockito.when(majorService.getByName(dto.majorName())).thenReturn(newMajor);

        Course actual = courseService.update(id, dto);

        Assertions.assertEquals(dto.id(), actual.getId());
        Assertions.assertEquals(dto.yearOfStudy(), actual.getYearOfStudy());
        Assertions.assertEquals(dto.academicYear(), actual.getAcademicYear());
        Assertions.assertEquals(newMajor, actual.getMajor());
        Assertions.assertTrue(newMajor.getCourses().contains(actual));

        Mockito.verify(courseRepository, Mockito.times(1)).findById(id);
        Mockito.verify(majorService, Mockito.times(1)).getByName(dto.majorName());
        Mockito.verify(courseMapper, Mockito.times(1)).updateFromDto(dto, courseToUpdate);
    }

    @Test
    void update_ifIdAndDtoIsCorrectWithoutUpdateMajor_shouldUpdate() {
        CourseEditDto dto = new CourseEditDto(id, 2001, 2, majorName);

        Major major = new Major(majorName);

        Course courseToUpdate = new Course(id);
        courseToUpdate.setYearOfStudy(yearOfStudy);
        courseToUpdate.setAcademicYear(academicYear);
        major.addCourse(courseToUpdate);

        Mockito.when(courseRepository.findById(id)).thenReturn(Optional.of(courseToUpdate));

        Course actual = courseService.update(id, dto);

        Assertions.assertEquals(dto.id(), actual.getId());
        Assertions.assertEquals(dto.yearOfStudy(), actual.getYearOfStudy());
        Assertions.assertEquals(dto.academicYear(), actual.getAcademicYear());
        Assertions.assertEquals(major, actual.getMajor());
        Assertions.assertTrue(major.getCourses().contains(courseToUpdate));

        Mockito.verify(courseRepository, Mockito.times(1)).findById(id);
        Mockito.verify(courseMapper, Mockito.times(1)).updateFromDto(dto, courseToUpdate);
    }

    @Test
    void update_ifIdIncorrect_shouldThrowCourseNotFoundException() {
        CourseEditDto dto = new CourseEditDto(id, null, null, null);

        Mockito.when(courseRepository.findById(id)).thenReturn(Optional.empty());

        Assertions.assertThrows(CourseNotFoundException.class, () -> courseService.update(id, dto));

        Mockito.verify(courseRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void update_ifIdIsCorrectAndMajorByMajorNameInDtoDoesNotExist_shouldThrowMajorNotFoundException() {
        CourseEditDto dto = new CourseEditDto(id, null, null, majorName);

        Course courseToUpdate = new Course(id);
        courseToUpdate.setMajor(new Major("Test1"));

        Mockito.when(courseRepository.findById(id)).thenReturn(Optional.of(courseToUpdate));
        Mockito.when(majorService.getByName(majorName)).thenThrow(MajorNotFoundException.class);

        Assertions.assertThrows(MajorNotFoundException.class, () -> courseService.update(id, dto));

        Mockito.verify(courseRepository, Mockito.times(1)).findById(id);
        Mockito.verify(majorService, Mockito.times(1)).getByName(majorName);
    }

    @Test
    void addDiscipline_ifDtoIdIsCorrect_shouldAddDisciplineAndReturnCourse() {
        Integer disciplineId = 3;

        Discipline disciplineToAdd = new Discipline("DN3");

        Set<Discipline> disciplines = new HashSet<>(Set.of(
                new Discipline("DN1"),
                new Discipline("DN2")
        ));

        Set<Discipline> expectedDisciplines = new HashSet<>(disciplines);
        expectedDisciplines.add(disciplineToAdd);

        Course course = new Course(id);
        course.setDisciplines(disciplines);

        Mockito.when(courseRepository.findWithDisciplinesById(id)).thenReturn(Optional.of(course));
        Mockito.when(disciplineRepository.findWithCoursesById(disciplineId)).thenReturn(Optional.of(disciplineToAdd));

        Course actual = courseService.addDiscipline(new CourseDisciplineDto(id, disciplineId));

        Assertions.assertEquals(course, actual);

        Set<Discipline> actualDisciplines = actual.getDisciplines();

        Assertions.assertEquals(expectedDisciplines.size(), actualDisciplines.size());
        Assertions.assertIterableEquals(expectedDisciplines, actualDisciplines);

        Mockito.verify(courseRepository, Mockito.times(1)).findWithDisciplinesById(id);
        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithCoursesById(disciplineId);
    }

    @Test
    void addDiscipline_ifCourseIdIsIncorrect_shouldThrowCourseNotFoundException() {
        Integer disciplineId = 1;

        Mockito.when(courseRepository.findWithDisciplinesById(id)).thenReturn(Optional.empty());
        Mockito.when(disciplineRepository.findWithCoursesById(disciplineId)).thenReturn(Optional.of(new Discipline()));

        Assertions.assertThrows(CourseNotFoundException.class, () -> courseService.addDiscipline(new CourseDisciplineDto(id, disciplineId)));

        Mockito.verify(courseRepository, Mockito.times(1)).findWithDisciplinesById(id);
    }

    @Test
    void addDiscipline_ifDisciplineIdIsIncorrect_shouldThrowDisciplineNotFoundException() {
        Integer disciplineId = 1;

        Mockito.when(courseRepository.findWithDisciplinesById(id)).thenReturn(Optional.of(new Course()));
        Mockito.when(disciplineRepository.findWithCoursesById(disciplineId)).thenReturn(Optional.empty());

        Assertions.assertThrows(DisciplineNotFoundException.class, () -> courseService.addDiscipline(new CourseDisciplineDto(id, disciplineId)));

        Mockito.verify(courseRepository, Mockito.times(1)).findWithDisciplinesById(id);
        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithCoursesById(disciplineId);
    }

    @Test
    void removeDiscipline_ifCourseDisciplineDtoIsCorrect_shouldRemoveDisciplineAndReturnCourse() {
        Integer disciplineId = 1;

        Discipline disciplineToRemove = new Discipline("DN1");

        Course course = new Course(id);
        course.setDisciplines(new HashSet<>(Set.of(disciplineToRemove)));

        Mockito.when(courseRepository.findWithDisciplinesById(id)).thenReturn(Optional.of(course));
        Mockito.when(disciplineRepository.findWithCoursesById(disciplineId)).thenReturn(Optional.of(disciplineToRemove));

        Course actual = courseService.removeDiscipline(new CourseDisciplineDto(id, disciplineId));

        Assertions.assertEquals(course, actual);

        Assertions.assertTrue(actual.getDisciplines().isEmpty());

        Mockito.verify(courseRepository, Mockito.times(1)).findWithDisciplinesById(id);
        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithCoursesById(disciplineId);
    }

    @Test
    void removeDiscipline_ifCourseIdIsIncorrect_shouldThrowCourseNotFoundException() {
        Integer disciplineId = 1;

        Mockito.when(courseRepository.findWithDisciplinesById(id)).thenReturn(Optional.empty());
        Mockito.when(disciplineRepository.findWithCoursesById(disciplineId)).thenReturn(Optional.of(new Discipline()));

        Assertions.assertThrows(CourseNotFoundException.class, () -> courseService.removeDiscipline(new CourseDisciplineDto(id, disciplineId)));

        Mockito.verify(courseRepository, Mockito.times(1)).findWithDisciplinesById(id);
    }

    @Test
    void removeDiscipline_ifDisciplineIdIsIncorrect_shouldThrowDisciplineNotFoundException() {
        Integer disciplineId = 1;

        Mockito.when(courseRepository.findWithDisciplinesById(id)).thenReturn(Optional.of(new Course()));
        Mockito.when(disciplineRepository.findWithCoursesById(disciplineId)).thenReturn(Optional.empty());

        Assertions.assertThrows(DisciplineNotFoundException.class, () -> courseService.removeDiscipline(new CourseDisciplineDto(id, disciplineId)));

        Mockito.verify(courseRepository, Mockito.times(1)).findWithDisciplinesById(id);
        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithCoursesById(disciplineId);
    }

    @Test
    void findByYearOfStudyAndAcademicYearAndMajorName_ifYearOfStudyAndAcademicYearAndMajorNameIsCorrect_shouldReturnCourse() {
        Course expected = new Course(id);

        Mockito.when(courseRepository.findByYearOfStudyAndAcademicYearAndMajorName(yearOfStudy, academicYear, majorName))
                .thenReturn(Optional.of(expected));

        Course actual = courseService.findByYearOfStudyAndAcademicYearAndMajorName(yearOfStudy, academicYear, majorName).orElseThrow();

        Assertions.assertEquals(expected, actual);

        Mockito.verify(courseRepository, Mockito.times(1)).findByYearOfStudyAndAcademicYearAndMajorName(yearOfStudy, academicYear, majorName);
    }

    @Test
    void findByYearOfStudyAndAcademicYearAndMajorName_ifYearOfStudyAndAcademicYearAndMajorNameIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(courseRepository.findByYearOfStudyAndAcademicYearAndMajorName(yearOfStudy, academicYear, majorName))
                .thenReturn(Optional.empty());

        Optional<Course> actual = courseService.findByYearOfStudyAndAcademicYearAndMajorName(yearOfStudy, academicYear, majorName);

        Assertions.assertTrue(actual.isEmpty());

        Mockito.verify(courseRepository, Mockito.times(1)).findByYearOfStudyAndAcademicYearAndMajorName(yearOfStudy, academicYear, majorName);
    }

    @Test
    void findWithGroupsById_ifCourseIdIsCorrect_shouldReturnCourse() {
        Course expected = new Course(id);
        expected.addGroup(new Group());

        Mockito.when(courseRepository.findWithGroupsById(id)).thenReturn(Optional.of(expected));

        Course actual = courseService.findWithGroupsById(id).orElseThrow();

        Assertions.assertEquals(expected, actual);
        Assertions.assertFalse(actual.getGroups().isEmpty());

        Mockito.verify(courseRepository, Mockito.times(1)).findWithGroupsById(id);
    }

    @Test
    void findWithGroupsById_ifCourseIdIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(courseRepository.findWithGroupsById(id)).thenReturn(Optional.empty());

        Optional<Course> actual = courseService.findWithGroupsById(id);

        Assertions.assertTrue(actual.isEmpty());

        Mockito.verify(courseRepository, Mockito.times(1)).findWithGroupsById(id);
    }
}
