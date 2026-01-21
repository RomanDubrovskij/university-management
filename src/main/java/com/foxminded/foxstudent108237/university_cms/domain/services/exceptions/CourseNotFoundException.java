package com.foxminded.foxstudent108237.university_cms.domain.services.exceptions;

public class CourseNotFoundException extends EntityNotFoundException {

    public CourseNotFoundException(Object id) {
        super("Course", id);
    }

    public CourseNotFoundException(Object id, Throwable cause) {
        super("Course", id, cause);
    }
}
