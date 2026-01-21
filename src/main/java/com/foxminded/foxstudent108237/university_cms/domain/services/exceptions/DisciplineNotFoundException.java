package com.foxminded.foxstudent108237.university_cms.domain.services.exceptions;

public class DisciplineNotFoundException extends EntityNotFoundException {
    public DisciplineNotFoundException(Object id) {
        super("Discipline", id);
    }

    public DisciplineNotFoundException(Object id, Throwable cause) {
        super("Discipline", id, cause);
    }
}
