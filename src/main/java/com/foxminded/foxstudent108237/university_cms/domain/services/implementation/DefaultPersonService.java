package com.foxminded.foxstudent108237.university_cms.domain.services.implementation;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.PersonMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.Authority;
import com.foxminded.foxstudent108237.university_cms.domain.services.PersonService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.EntityNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.PersonNotFoundException;
import com.foxminded.foxstudent108237.university_cms.repositories.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DefaultPersonService implements PersonService {

    private final PersonRepository personRepository;
    private final PersonMapper personMapper;

    @Autowired
    public DefaultPersonService(PersonRepository personRepository, PersonMapper personMapper) {
        this.personRepository = personRepository;
        this.personMapper = personMapper;
    }

    @Override
    public Optional<Person> findById(Integer id) {
        return personRepository.findById(id);
    }

    @Override
    public Page<Person> findAll(Specification<Person> specification, Pageable pageable) {
        return personRepository.findAll(specification, pageable);
    }

    @Override
    public Person getById(Integer id) throws EntityNotFoundException {
        return personRepository.findById(id).orElseThrow(() -> new PersonNotFoundException(id));
    }

    @Override
    @Transactional
    public Person save(Person person) {
        return personRepository.save(person);
    }

    @Override
    @Transactional
    public void saveAll(Collection<Person> people) {
        personRepository.saveAll(people);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        personRepository.deleteById(id);
    }

    @Override
    public Person getByUsername(String username) {
        return personRepository.findByUsername(username).orElseThrow(() -> new PersonNotFoundException(username));
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('ADMIN')")
    public Person assignAdmin(Integer id) {
        Person person = getById(id);

        person.addAuthority(Authority.ADMIN);

        return person;
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('ADMIN')")
    public Person unassignAdmin(Integer id) {
        Person person = getById(id);

        person.removeAuthority(Authority.ADMIN);

        return person;
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('ADMIN')")
    public Person assignStuff(Integer id) {
        Person person = getById(id);

        person.addAuthority(Authority.STUFF);

        return person;
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('ADMIN')")
    public Person unassignStuff(Integer id) {
        Person person = getById(id);

        person.removeAuthority(Authority.STUFF);

        return person;
    }

    @Override
    @Transactional
    public Person update(Integer id, PersonEditDto personEditDto) {
        Person personToUpdate = getById(id);

        personMapper.updateFromDto(personEditDto, personToUpdate);

        return personToUpdate;
    }

    @Override
    public Optional<Person> findByUsername(String username) {
        return personRepository.findByUsername(username);
    }

    @Override
    public Optional<Person> findByEmail(String email) {
        return personRepository.findByEmail(email);
    }
}
