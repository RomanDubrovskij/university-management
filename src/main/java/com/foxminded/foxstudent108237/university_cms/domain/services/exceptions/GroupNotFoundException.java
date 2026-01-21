package com.foxminded.foxstudent108237.university_cms.domain.services.exceptions;

public class GroupNotFoundException extends EntityNotFoundException {
    public GroupNotFoundException(Object id) {
        super("Group", id);
    }

    public GroupNotFoundException(Object id, Throwable cause) {
        super("Group", id, cause);
    }
}
