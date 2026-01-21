package com.foxminded.foxstudent108237.university_cms.domain.services.security;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.PersonDetails;
import com.foxminded.foxstudent108237.university_cms.repositories.PersonRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

@SpringBootTest(classes = PersonDetailsService.class)
class UserDetailsServiceTest {

    @Autowired
    private UserDetailsService userDetailsService;

    @MockitoBean
    private PersonRepository personRepository;

    @Test
    void loadUserByUsername_withCorrectUsername_shouldReturnUserDetails() {
        String username = "Test";

        Person person = new Person(1);
        person.setUsername(username);

        Mockito.when(personRepository.findByUsername(username)).thenReturn(Optional.of(person));

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        PersonDetails personDetails = (PersonDetails) userDetails;

        Person actual = personDetails.person();

        Assertions.assertEquals(username, actual.getUsername());

        Mockito.verify(personRepository, Mockito.times(1)).findByUsername(username);
    }

    @Test
    void loadUserByUsername_withIncorrectUsername_shouldThrowUserNotFoundException() {
        String username = "Test";

        Mockito.when(personRepository.findByUsername(username)).thenReturn(Optional.empty());

        Assertions.assertThrows(UsernameNotFoundException.class, () -> userDetailsService.loadUserByUsername(username));

        Mockito.verify(personRepository, Mockito.times(1)).findByUsername(username);
    }
}
