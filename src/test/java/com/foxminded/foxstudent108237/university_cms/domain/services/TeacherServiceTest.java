package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.Teacher;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher.TeacherCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher.TeacherDisciplineDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.DisciplineNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.PersonNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.TeacherNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.implementation.DefaultTeacherService;
import com.foxminded.foxstudent108237.university_cms.repositories.DisciplineRepository;
import com.foxminded.foxstudent108237.university_cms.repositories.TeacherRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@SpringBootTest(classes = DefaultTeacherService.class)
class TeacherServiceTest {

    @Autowired
    TeacherService teacherService;

    @MockitoBean
    TeacherRepository teacherRepository;
    @MockitoBean
    DisciplineRepository disciplineRepository;
    @MockitoBean
    PersonService personService;

    private Integer id;
    private String username;

    @BeforeEach
    void setUp() {
        id = 1;
        username = "UN1";
    }

    @Test
    void createTeacher_ifDtoIsCorrect_shouldCreate() {
        TeacherCreateDto dto = new TeacherCreateDto(username);

        Person person = new Person(dto.username());

        Mockito.when(personService.getByUsername(username)).thenReturn(person);
        Mockito.when(teacherRepository.save(Mockito.any(Teacher.class))).thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        Teacher actual = teacherService.createTeacher(dto);

        Person actualPerson = actual.getPerson();

        Assertions.assertEquals(dto.username(), actualPerson.getUsername());
        Assertions.assertTrue(actual.getPerson().hasAuthority("TEACHER"));

        Mockito.verify(personService, Mockito.times(1)).getByUsername(username);
        Mockito.verify(teacherRepository, Mockito.times(1)).save(Mockito.any(Teacher.class));
    }

    @Test
    void createTeacher_ifUsernameInDtoIsIncorrect_shouldThrowPersonNotFoundException() {
        TeacherCreateDto dto = new TeacherCreateDto(username);

        Mockito.when(personService.getByUsername(username)).thenThrow(PersonNotFoundException.class);

        Assertions.assertThrows(PersonNotFoundException.class, () -> teacherService.createTeacher(dto));

        Mockito.verify(personService, Mockito.times(1)).getByUsername(username);
    }

    @Test
    void addDiscipline_ifTeacherAndDisciplineIdIsCorrect_shouldAddDisciplineAndReturnTeacher() {
        Integer disciplineId = 3;

        TeacherDisciplineDto dto = new TeacherDisciplineDto(id, disciplineId);

        Discipline disciplineToAdd = new Discipline("DN3");

        Set<Discipline> disciplines = new HashSet<>(Set.of(
                new Discipline("DN1"),
                new Discipline("DN2")
        ));

        Set<Discipline> expectedDisciplines = new HashSet<>(disciplines);
        expectedDisciplines.add(disciplineToAdd);

        Teacher teacher = new Teacher(id);
        teacher.setDisciplines(disciplines);

        Mockito.when(teacherRepository.findWithDisciplinesById(id)).thenReturn(Optional.of(teacher));
        Mockito.when(disciplineRepository.findWithTeachersById(disciplineId)).thenReturn(Optional.of(disciplineToAdd));

        Teacher actual = teacherService.addDiscipline(dto);

        Assertions.assertEquals(dto.teacherId(), actual.getId());

        Set<Discipline> actualDisciplines = actual.getDisciplines();

        Assertions.assertEquals(expectedDisciplines.size(), actualDisciplines.size());
        Assertions.assertIterableEquals(expectedDisciplines, actualDisciplines);

        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(id);
        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithTeachersById(disciplineId);
    }

    @Test
    void addDiscipline_ifTeacherIdIsIncorrect_shouldThrowTeacherNotFoundException() {
        Integer disciplineId = 1;
        TeacherDisciplineDto dto = new TeacherDisciplineDto(id, disciplineId);

        Mockito.when(teacherRepository.findWithDisciplinesById(id)).thenReturn(Optional.empty());
        Mockito.when(disciplineRepository.findWithTeachersById(disciplineId)).thenReturn(Optional.of(new Discipline()));

        Assertions.assertThrows(TeacherNotFoundException.class, () -> teacherService.addDiscipline(dto));

        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(id);
    }

    @Test
    void addDiscipline_ifDisciplineIdIsIncorrect_shouldThrowDisciplineNotFoundException() {
        Integer disciplineId = 1;
        TeacherDisciplineDto dto = new TeacherDisciplineDto(id, disciplineId);

        Mockito.when(teacherRepository.findWithDisciplinesById(id)).thenReturn(Optional.of(new Teacher()));
        Mockito.when(disciplineRepository.findWithTeachersById(disciplineId)).thenReturn(Optional.empty());

        Assertions.assertThrows(DisciplineNotFoundException.class, () -> teacherService.addDiscipline(dto));

        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(id);
        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithTeachersById(disciplineId);
    }

    @Test
    void removeDiscipline_ifTeacherAndDisciplineIdIsCorrect_shouldRemoveDisciplineAndReturnTeacher() {
        Integer disciplineId = 1;

        Discipline disciplineToRemove = new Discipline("DN1");

        Teacher teacher = new Teacher(id);
        teacher.addDiscipline(disciplineToRemove);

        TeacherDisciplineDto dto = new TeacherDisciplineDto(id, disciplineId);

        Mockito.when(teacherRepository.findWithDisciplinesById(id)).thenReturn(Optional.of(teacher));
        Mockito.when(disciplineRepository.findWithTeachersById(disciplineId)).thenReturn(Optional.of(disciplineToRemove));

        Teacher actual = teacherService.removeDiscipline(dto);

        Assertions.assertEquals(teacher, actual);

        Assertions.assertTrue(actual.getDisciplines().isEmpty());

        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(id);
        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithTeachersById(disciplineId);
    }

    @Test
    void removeDiscipline_ifTeacherIdIsIncorrect_shouldThrowTeacherNotFoundException() {
        Integer disciplineId = 1;
        TeacherDisciplineDto dto = new TeacherDisciplineDto(id, disciplineId);

        Mockito.when(teacherRepository.findWithDisciplinesById(id)).thenReturn(Optional.empty());
        Mockito.when(disciplineRepository.findWithTeachersById(disciplineId)).thenReturn(Optional.of(new Discipline()));

        Assertions.assertThrows(TeacherNotFoundException.class, () -> teacherService.removeDiscipline(dto));

        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(id);
    }

    @Test
    void removeDiscipline_ifDisciplineIdIsIncorrect_shouldThrowDisciplineNotFoundException() {
        Integer disciplineId = 1;
        TeacherDisciplineDto dto = new TeacherDisciplineDto(id, disciplineId);

        Mockito.when(teacherRepository.findWithDisciplinesById(id)).thenReturn(Optional.of(new Teacher()));
        Mockito.when(disciplineRepository.findWithTeachersById(disciplineId)).thenReturn(Optional.empty());

        Assertions.assertThrows(DisciplineNotFoundException.class, () -> teacherService.removeDiscipline(dto));

        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(id);
        Mockito.verify(disciplineRepository, Mockito.times(1)).findWithTeachersById(disciplineId);
    }

    @Test
    void findByPersonUsername_ifPersonUsernameIsCorrect_shouldReturnTeacher() {
        Teacher expected = new Teacher(id);

        Mockito.when(teacherRepository.findByPersonUsername(username)).thenReturn(Optional.of(expected));

        Teacher actual = teacherService.findByPersonUsername(username).orElseThrow();

        Assertions.assertEquals(expected, actual);

        Mockito.verify(teacherRepository, Mockito.times(1)).findByPersonUsername(username);
    }

    @Test
    void findByPersonUsername_ifPersonUsernameIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(teacherRepository.findByPersonUsername(username)).thenReturn(Optional.empty());

        Optional<Teacher> studentOptional = teacherService.findByPersonUsername(username);

        Assertions.assertTrue(studentOptional.isEmpty());

        Mockito.verify(teacherRepository, Mockito.times(1)).findByPersonUsername(username);
    }
}
