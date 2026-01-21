package com.foxminded.foxstudent108237.university_cms.domain.services.exceptions;

public class TeacherDisciplineMismatchException extends DomainException {
    public TeacherDisciplineMismatchException(String message) {
        super(message);
    }

    public TeacherDisciplineMismatchException(String message, Throwable cause) {
        super(message, cause);
    }
}
