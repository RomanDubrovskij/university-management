package com.foxminded.foxstudent108237.university_cms.domain.services.security;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.PersonMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.Authority;
import com.foxminded.foxstudent108237.university_cms.repositories.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class DefaultRegistrationService implements RegistrationService {

    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;
    private final PersonMapper personMapper;

    @Autowired
    public DefaultRegistrationService(PersonRepository personRepository,
                                      PasswordEncoder passwordEncoder,
                                      PersonMapper personMapper) {
        this.personRepository = personRepository;
        this.passwordEncoder = passwordEncoder;
        this.personMapper = personMapper;
    }

    @Override
    @Transactional
    public Person performRegistration(PersonCreateDto personCreateDto) {
        Person person = personMapper.toPerson(personCreateDto);

        person.setPassword(passwordEncoder.encode(personCreateDto.password()));
        person.setAuthorities(Set.of(Authority.USER, Authority.ADMIN));

        return personRepository.save(person);
    }
}
