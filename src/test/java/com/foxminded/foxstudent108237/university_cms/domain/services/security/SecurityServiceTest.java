package com.foxminded.foxstudent108237.university_cms.domain.services.security;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.Student;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.Authority;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.PersonDetails;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentGroupMembershipService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.HashSet;
import java.util.Set;

@SpringBootTest(classes = SecurityService.class)
class SecurityServiceTest {

    @Autowired
    private SecurityService securityService;

    @MockitoBean
    StudentGroupMembershipService membershipService;

    private Person person;

    private Integer personId;
    private Integer groupId;
    private Integer studentId;

    @BeforeEach
    void setUp() {
        personId = 1;
        groupId = 1;
        studentId = 1;

        Set<Authority> basicAuthorities = new HashSet<>(Set.of(Authority.USER));

        person = new Person("UN1");
        person.setId(personId);
        person.setAuthorities(basicAuthorities);

        Student student = new Student(studentId);
        person.setStudent(student);
    }

    @Test
    void canAccessPerson_ifAnyPersonAndAuthenticationHasAuthorityAdmin_shouldDoNothing() {
        PersonDetails personDetails = createPersonDetails(person, Authority.ADMIN);
        Assertions.assertDoesNotThrow(() -> securityService.canAccessPerson(personId, personDetails));
    }

    @Test
    void canAccessPerson_ifAnyPersonAndAuthenticationHasAuthorityStuff_shouldDoNothing() {
        PersonDetails personDetails = createPersonDetails(person, Authority.STUFF);
        Assertions.assertDoesNotThrow(() -> securityService.canAccessPerson(personId, personDetails));
    }

    @Test
    void canAccessPerson_ifPersonEqualsPersonFromAuthenticationAndHasNoAdminOrStuff_shouldDoNothing() {
        PersonDetails personDetails = createPersonDetails(person);
        Assertions.assertDoesNotThrow(() -> securityService.canAccessPerson(personId, personDetails));
    }

    @Test
    void canAccessPerson_ifPersonNoEqualsPersonFromAuthenticationAndHasNoAdminOrStuff_shouldThrowAccessDeniedException() {
        PersonDetails personDetails = createPersonDetails(person);
        Assertions.assertThrows(AccessDeniedException.class, () -> securityService.canAccessPerson(2, personDetails));
    }

    @Test
    void canAccessGroup_ifAnyGroupAndAuthenticationHasAuthorityAdmin_shouldDoNothing() {
        PersonDetails personDetails = createPersonDetails(person, Authority.ADMIN);
        Assertions.assertDoesNotThrow(() -> securityService.canAccessGroup(groupId, personDetails));
    }

    @Test
    void canAccessGroup_ifAnyGroupAndAuthenticationHasAuthorityStuff_shouldDoNothing() {
        PersonDetails personDetails = createPersonDetails(person, Authority.STUFF);
        Assertions.assertDoesNotThrow(() -> securityService.canAccessGroup(groupId, personDetails));
    }

    @Test
    void canAccessGroup_ifAnyGroupAndAuthenticationHasAuthorityTeacher_shouldDoNothing() {
        PersonDetails personDetails = createPersonDetails(person, Authority.TEACHER);
        Assertions.assertDoesNotThrow(() -> securityService.canAccessGroup(groupId, personDetails));
    }

    @Test
    void canAccessGroup_ifPersonFromAuthenticationIsMembershipAndNoHasAuthoritiesAdminOrStuffOrTeacher_shouldDoNothing() {
        Mockito.when(membershipService.isStudentInGroup(studentId, groupId)).thenReturn(true);

        PersonDetails personDetails = createPersonDetails(person);

        Assertions.assertDoesNotThrow(() -> securityService.canAccessGroup(groupId, personDetails));
    }

    @Test
    void canAccessGroup_ifPersonFromAuthenticationIsNotMembershipAndNoHasAuthoritiesAdminOrStuffOrTeacher_shouldThrowAccessDeniedException() {
        Mockito.when(membershipService.isStudentInGroup(1, groupId)).thenReturn(false);

        PersonDetails personDetails = createPersonDetails(person);

        Assertions.assertThrows(AccessDeniedException.class, () -> securityService.canAccessGroup(groupId, personDetails));
    }

    private PersonDetails createPersonDetails(Person p, Authority... authorities) {
        for (Authority authority : authorities) {
            p.addAuthority(authority);
        }
        return new PersonDetails(p);
    }
}
