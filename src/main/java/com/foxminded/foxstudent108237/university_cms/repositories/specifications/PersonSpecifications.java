package com.foxminded.foxstudent108237.university_cms.repositories.specifications;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.Person_;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.util.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

public abstract class PersonSpecifications {

    private PersonSpecifications() {

    }

    public static Specification<Person> hasId(Integer id) {
        return SpecificationBuilder.equal(Person_.id, id);
    }

    public static Specification<Person> hasUsername(String username) {
        return SpecificationBuilder.like(Person_.username, username);
    }

    public static Specification<Person> hasEmail(String email) {
        return SpecificationBuilder.like(Person_.email, email);
    }

    public static Specification<Person> hasFirstName(String firstName) {
        return SpecificationBuilder.like(Person_.firstName, firstName);
    }

    public static Specification<Person> hasLastName(String lastName) {
        return SpecificationBuilder.like(Person_.lastName, lastName);
    }

    public static Specification<Person> hasAge(Integer age) {
        return SpecificationBuilder.equal(Person_.age, age);
    }
}
