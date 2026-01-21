package com.foxminded.foxstudent108237.university_cms.domain.services.security;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.Student;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.PersonDetails;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentGroupMembershipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
public class SecurityService {

    private final StudentGroupMembershipService membershipService;

    @Autowired
    public SecurityService(StudentGroupMembershipService membershipService) {
        this.membershipService = membershipService;
    }

    public void canAccessGroup(Integer groupId, PersonDetails personDetails) {
        Person person = personDetails.person();

        Student student = person.getStudent();

        if (person.hasAnyAuthority("ADMIN", "STUFF", "TEACHER") ||
                (student != null && membershipService.isStudentInGroup(student.getId(), groupId))) {
            return;
        }

        throw new AccessDeniedException("Access Denied");
    }

    public void canAccessPerson(Integer personId, PersonDetails personDetails) {
        Person person = personDetails.person();

        if (person.hasAnyAuthority("ADMIN", "STUFF") || person.getId().equals(personId)) {
            return;
        }

        throw new AccessDeniedException("Access Denied");
    }
}
