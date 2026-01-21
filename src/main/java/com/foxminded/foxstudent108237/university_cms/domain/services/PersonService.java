package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonEditDto;

import java.util.Optional;

public interface PersonService extends CrudService<Person, Integer>, PaginationService<Person> {
    Person getByUsername(String username);

    Person assignAdmin(Integer id);

    Person unassignAdmin(Integer id);

    Person assignStuff(Integer id);

    Person unassignStuff(Integer id);

    Person update(Integer id, PersonEditDto personEditDto);

    Optional<Person> findByUsername(String username);

    Optional<Person> findByEmail(String email);
}
