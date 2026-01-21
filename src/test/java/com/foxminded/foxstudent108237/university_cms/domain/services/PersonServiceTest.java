package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.PersonMapper;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.PersonMapperImpl;
import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.Authority;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.PersonNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.implementation.DefaultPersonService;
import com.foxminded.foxstudent108237.university_cms.repositories.PersonRepository;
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

@SpringBootTest(classes = DefaultPersonService.class)
@Import(PersonMapperImpl.class)
class PersonServiceTest {

    @Autowired
    PersonService personService;

    @MockitoBean
    PersonRepository personRepository;
    @MockitoSpyBean
    PersonMapper personMapper;

    private Integer id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private Integer age;

    @BeforeEach
    void setUp() {
        id = 1;
        username = "UN1";
        email = "E1@email.com";
        firstName = "PFN1";
        lastName = "PLN1";
        age = 20;
    }

    @Test
    void getByUsername_ifUsernameIsCorrect_shouldReturnPerson() {
        Person expected = new Person(username);

        Mockito.when(personRepository.findByUsername(username)).thenReturn(Optional.of(expected));

        Person actual = personService.getByUsername(username);

        Assertions.assertEquals(expected, actual);

        Mockito.verify(personRepository, Mockito.times(1)).findByUsername(username);
    }

    @Test
    void getByUsername_ifUsernameIsIncorrect_shouldThrowPersonNotFoundException() {
        Mockito.when(personRepository.findByUsername(username)).thenReturn(Optional.empty());

        Assertions.assertThrows(PersonNotFoundException.class, () -> personService.getByUsername(username));

        Mockito.verify(personRepository, Mockito.times(1)).findByUsername(username);
    }

    @Test
    void assignAdmin_ifPersonIdIsCorrect_shouldAssignAdminAuthority() {
        Person person = new Person();
        person.setAuthorities(new HashSet<>(Set.of(Authority.USER)));

        Mockito.when(personRepository.findById(id)).thenReturn(Optional.of(person));

        Person actual = personService.assignAdmin(id);

        Assertions.assertTrue(actual.hasAuthority("ADMIN"));
        Assertions.assertTrue(actual.hasAuthority("USER"));

        Mockito.verify(personRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void assignAdmin_ifPersonIdIsIncorrect_shouldThrowPersonNotFoundException() {
        Mockito.when(personRepository.findById(id)).thenReturn(Optional.empty());

        Assertions.assertThrows(PersonNotFoundException.class, () -> personService.assignAdmin(id));

        Mockito.verify(personRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void unassignAdmin_ifPersonIdIsCorrect_shouldUnassignAdminAuthority() {
        Person person = new Person();
        person.setAuthorities(new HashSet<>(Set.of(Authority.USER, Authority.ADMIN)));

        Mockito.when(personRepository.findById(id)).thenReturn(Optional.of(person));

        Person actual = personService.unassignAdmin(id);

        Assertions.assertTrue(actual.hasAuthority("USER"));
        Assertions.assertTrue(actual.hasNoAuthority("ADMIN"));

        Mockito.verify(personRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void unassignAdmin_ifPersonIdIsIncorrect_shouldThrowPersonNotFoundException() {
        Mockito.when(personRepository.findById(id)).thenReturn(Optional.empty());

        Assertions.assertThrows(PersonNotFoundException.class, () -> personService.unassignAdmin(id));

        Mockito.verify(personRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void assignStuff_ifPersonIdIsCorrect_shouldAssignStuffAuthority() {
        Person person = new Person();
        person.setAuthorities(new HashSet<>(Set.of(Authority.USER)));

        Mockito.when(personRepository.findById(id)).thenReturn(Optional.of(person));

        Person actual = personService.assignStuff(id);

        Assertions.assertTrue(actual.hasAuthority("STUFF"));
        Assertions.assertTrue(actual.hasAuthority("USER"));

        Mockito.verify(personRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void assignStuff_ifPersonIdIsIncorrect_shouldThrowPersonNotFoundException() {
        Mockito.when(personRepository.findById(id)).thenReturn(Optional.empty());

        Assertions.assertThrows(PersonNotFoundException.class, () -> personService.assignStuff(id));

        Mockito.verify(personRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void unassignStuff_ifPersonIdIsCorrect_shouldUnassignStuffAuthority() {
        Person person = new Person();
        person.setAuthorities(new HashSet<>(Set.of(Authority.USER, Authority.STUFF)));

        Mockito.when(personRepository.findById(id)).thenReturn(Optional.of(person));

        Person actual = personService.unassignStuff(id);

        Assertions.assertTrue(actual.hasAuthority("USER"));
        Assertions.assertTrue(actual.hasNoAuthority("STUFF"));

        Mockito.verify(personRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void unassignStuff_ifPersonIdIsIncorrect_shouldThrowPersonNotFoundException() {
        Mockito.when(personRepository.findById(id)).thenReturn(Optional.empty());

        Assertions.assertThrows(PersonNotFoundException.class, () -> personService.unassignStuff(id));

        Mockito.verify(personRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void update_ifIdAndDtoIsCorrect_shouldUpdate() {
        PersonEditDto dto = new PersonEditDto(id, firstName, lastName, age, username, email);

        Person personToUpdate = new Person();
        personToUpdate.setFirstName("PFN2");
        personToUpdate.setLastName("PLN2");
        personToUpdate.setAge(25);
        personToUpdate.setUsername("UN2");
        personToUpdate.setEmail("E2@email.com");

        Mockito.when(personRepository.findById(id)).thenReturn(Optional.of(personToUpdate));

        Person actual = personService.update(id, dto);

        Assertions.assertEquals(dto.id(), actual.getId());
        Assertions.assertEquals(dto.username(), actual.getUsername());
        Assertions.assertEquals(dto.email(), actual.getEmail());
        Assertions.assertEquals(dto.age(), actual.getAge());
        Assertions.assertEquals(dto.firstName(), actual.getFirstName());
        Assertions.assertEquals(dto.lastName(), actual.getLastName());

        Mockito.verify(personRepository, Mockito.times(1)).findById(id);
        Mockito.verify(personMapper, Mockito.times(1)).updateFromDto(dto, personToUpdate);
    }

    @Test
    void update_ifIdIncorrect_shouldThrowPersonNotFoundException() {
        PersonEditDto dto = new PersonEditDto(id, null, null, null, null, null);

        Mockito.when(personRepository.findById(id)).thenReturn(Optional.empty());

        Assertions.assertThrows(PersonNotFoundException.class, () -> personService.update(id, dto));

        Mockito.verify(personRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void findByUsername_ifUsernameIsCorrect_shouldReturnPerson() {
        Person expected = new Person(username);

        Mockito.when(personRepository.findByUsername(username)).thenReturn(Optional.of(expected));

        Person actual = personService.findByUsername(username).orElseThrow();

        Assertions.assertEquals(expected, actual);

        Mockito.verify(personRepository, Mockito.times(1)).findByUsername(username);
    }

    @Test
    void findByUsername_ifUsernameIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(personRepository.findByUsername(username)).thenReturn(Optional.empty());

        Optional<Person> actual = personService.findByUsername(username);

        Assertions.assertTrue(actual.isEmpty());

        Mockito.verify(personRepository, Mockito.times(1)).findByUsername(username);
    }

    @Test
    void findByEmail_ifEmailIsCorrect_shouldReturnPerson() {
        Person expected = new Person(username, email);

        Mockito.when(personRepository.findByEmail(email)).thenReturn(Optional.of(expected));

        Person actual = personService.findByEmail(email).orElseThrow();

        Assertions.assertEquals(expected, actual);
        Assertions.assertEquals(expected.getEmail(), actual.getEmail());

        Mockito.verify(personRepository, Mockito.times(1)).findByEmail(email);
    }

    @Test
    void findByEmail_ifEmailIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(personRepository.findByEmail(email)).thenReturn(Optional.empty());

        Optional<Person> actual = personService.findByEmail(email);

        Assertions.assertTrue(actual.isEmpty());

        Mockito.verify(personRepository, Mockito.times(1)).findByEmail(email);
    }
}
