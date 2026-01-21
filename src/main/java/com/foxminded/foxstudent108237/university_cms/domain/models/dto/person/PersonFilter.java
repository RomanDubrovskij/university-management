package com.foxminded.foxstudent108237.university_cms.domain.models.dto.person;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.Filter;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.PersonSpecifications;
import org.springframework.data.jpa.domain.Specification;

public record PersonFilter(Integer id, String username, String email, String firstName, String lastName,
                           Integer age) implements Filter<Person> {

    @Override
    public Specification<Person> toSpecification() {
        return Specification.where(PersonSpecifications.hasId(id))
                .and(PersonSpecifications.hasUsername(username))
                .and(PersonSpecifications.hasEmail(email))
                .and(PersonSpecifications.hasFirstName(firstName))
                .and(PersonSpecifications.hasLastName(lastName))
                .and(PersonSpecifications.hasAge(age));
    }
}
