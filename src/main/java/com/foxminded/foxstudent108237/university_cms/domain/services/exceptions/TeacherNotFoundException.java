package com.foxminded.foxstudent108237.university_cms.domain.services.exceptions;

public class TeacherNotFoundException extends EntityNotFoundException {
    public TeacherNotFoundException(Object id) {
        super("Teacher", id);
    }

    public TeacherNotFoundException(Object id, Throwable cause) {
        super("Teacher", id, cause);
    }
}
