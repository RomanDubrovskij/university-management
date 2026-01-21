package com.foxminded.foxstudent108237.university_cms.domain.services.exceptions;

public class StudentNotFoundException extends EntityNotFoundException {
    public StudentNotFoundException(Object id) {
        super("Student", id);
    }

    public StudentNotFoundException(Object id, Throwable cause) {
        super("Student", id, cause);
    }
}
