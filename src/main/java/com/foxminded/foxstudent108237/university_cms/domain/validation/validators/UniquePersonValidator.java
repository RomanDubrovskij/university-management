package com.foxminded.foxstudent108237.university_cms.domain.validation.validators;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonIdentityDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.PersonService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniquePerson;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UniquePersonValidator implements ConstraintValidator<UniquePerson, PersonIdentityDto> {

    private final PersonService personService;

    @Autowired
    public UniquePersonValidator(PersonService personService) {
        this.personService = personService;
    }

    @Override
    public boolean isValid(PersonIdentityDto personIdentityDto, ConstraintValidatorContext constraintValidatorContext) {
        String username = personIdentityDto.username();
        String email = personIdentityDto.email();
        Integer id = personIdentityDto.id();

        Optional<Person> optionalPersonByUsername = personService.findByUsername(username);

        boolean isUsernameUnique = optionalPersonByUsername.isEmpty() || optionalPersonByUsername.get().getId().equals(id);

        Optional<Person> optionalPersonByEmail = personService.findByEmail(email);

        boolean isEmailUnique = optionalPersonByEmail.isEmpty() || optionalPersonByEmail.get().getId().equals(id);

        if (isUsernameUnique && isEmailUnique) {
            return true;
        }

        constraintValidatorContext.disableDefaultConstraintViolation();

        if (!isUsernameUnique) {
            constraintValidatorContext.buildConstraintViolationWithTemplate("User with this username already exists")
                    .addPropertyNode("username")
                    .addConstraintViolation();
        }

        if (!isEmailUnique) {
            constraintValidatorContext.buildConstraintViolationWithTemplate("User with this email already exists")
                    .addPropertyNode("email")
                    .addConstraintViolation();
        }

        return false;
    }
}
