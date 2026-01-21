package com.foxminded.foxstudent108237.university_cms.domain.services.security;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonCreateDto;

public interface RegistrationService {

    Person performRegistration(PersonCreateDto personCreateDto);

}
