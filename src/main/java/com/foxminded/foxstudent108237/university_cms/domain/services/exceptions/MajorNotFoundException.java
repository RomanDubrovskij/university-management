package com.foxminded.foxstudent108237.university_cms.domain.services.exceptions;

public class MajorNotFoundException extends EntityNotFoundException {
    public MajorNotFoundException(Object id) {
        super("Major", id);
    }

    public MajorNotFoundException(Object id, Throwable cause) {
        super("Major", id, cause);
    }
}
