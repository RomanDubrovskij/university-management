package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.Student;
import com.foxminded.foxstudent108237.university_cms.domain.models.StudentGroupMembership;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.student.StudentCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.PersonNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.StudentNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.implementation.DefaultStudentService;
import com.foxminded.foxstudent108237.university_cms.repositories.StudentRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

@SpringBootTest(classes = DefaultStudentService.class)
class StudentServiceTest {

    @Autowired
    StudentService studentService;

    @MockitoBean
    StudentRepository studentRepository;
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
    void createStudent_ifDtoIsCorrect_shouldCreate() {
        StudentCreateDto dto = new StudentCreateDto(username);

        Person person = new Person(dto.username());

        Mockito.when(personService.getByUsername(username)).thenReturn(person);
        Mockito.when(studentRepository.save(Mockito.any(Student.class))).thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        Student actual = studentService.createStudent(dto);

        Person actualPerson = actual.getPerson();

        Assertions.assertEquals(dto.username(), actualPerson.getUsername());
        Assertions.assertTrue(actual.getPerson().hasAuthority("STUDENT"));

        Mockito.verify(personService, Mockito.times(1)).getByUsername(username);
        Mockito.verify(studentRepository, Mockito.times(1)).save(Mockito.any(Student.class));
    }

    @Test
    void createStudent_ifUsernameInDtoIsIncorrect_shouldThrowPersonNotFoundException() {
        StudentCreateDto dto = new StudentCreateDto(username);

        Mockito.when(personService.getByUsername(username)).thenThrow(PersonNotFoundException.class);

        Assertions.assertThrows(PersonNotFoundException.class, () -> studentService.createStudent(dto));

        Mockito.verify(personService, Mockito.times(1)).getByUsername(username);
    }

    @Test
    void getByPersonUsername_ifPersonUsernameIsCorrect_shouldReturnStudent() {
        Student expected = new Student(id);

        Mockito.when(studentRepository.findByPersonUsername(username)).thenReturn(Optional.of(expected));

        Student actual = studentService.getByPersonUsername(username);

        Assertions.assertEquals(expected, actual);

        Mockito.verify(studentRepository, Mockito.times(1)).findByPersonUsername(username);
    }

    @Test
    void getByPersonUsername_ifPersonUsernameIsIncorrect_shouldThrowStudentNotFoundException() {
        Mockito.when(studentRepository.findByPersonUsername(username)).thenReturn(Optional.empty());

        Assertions.assertThrows(StudentNotFoundException.class, () -> studentService.getByPersonUsername(username));

        Mockito.verify(studentRepository, Mockito.times(1)).findByPersonUsername(username);
    }

    @Test
    void findByPersonUsername_ifPersonUsernameIsCorrect_shouldReturnStudent() {
        Student expected = new Student(id);

        Mockito.when(studentRepository.findByPersonUsername(username)).thenReturn(Optional.of(expected));

        Student actual = studentService.findByPersonUsername(username).orElseThrow();

        Assertions.assertEquals(expected, actual);

        Mockito.verify(studentRepository, Mockito.times(1)).findByPersonUsername(username);
    }

    @Test
    void findByPersonUsername_ifPersonUsernameIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(studentRepository.findByPersonUsername(username)).thenReturn(Optional.empty());

        Optional<Student> studentOptional = studentService.findByPersonUsername(username);

        Assertions.assertTrue(studentOptional.isEmpty());

        Mockito.verify(studentRepository, Mockito.times(1)).findByPersonUsername(username);
    }

    @Test
    void findWithMembershipsByPersonUsername_ifStudentPersonUsernameIsCorrect_shouldReturnStudent() {
        Student expected = new Student(id);
        expected.addMembership(new StudentGroupMembership());

        Mockito.when(studentRepository.findWithMembershipsByPersonUsername(username)).thenReturn(Optional.of(expected));

        Student actual = studentService.findWithMembershipsByPersonUsername(username).orElseThrow();

        Assertions.assertEquals(expected, actual);
        Assertions.assertFalse(expected.getMemberships().isEmpty());

        Mockito.verify(studentRepository, Mockito.times(1)).findWithMembershipsByPersonUsername(username);
    }

    @Test
    void findWithMembershipsByPersonUsername_ifStudentPersonUsernameIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(studentRepository.findWithMembershipsByPersonUsername(username)).thenReturn(Optional.empty());

        Optional<Student> studentOptional = studentService.findWithMembershipsByPersonUsername(username);

        Assertions.assertTrue(studentOptional.isEmpty());

        Mockito.verify(studentRepository, Mockito.times(1)).findWithMembershipsByPersonUsername(username);
    }
}
