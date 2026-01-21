package com.foxminded.foxstudent108237.university_cms.domain.services.exceptions;

public class PersonNotFoundException extends EntityNotFoundException {
    public PersonNotFoundException(Object id) {
        super("Person", id);
    }

    public PersonNotFoundException(Object id, Throwable cause) {
        super("Person", id, cause);
    }
}
