package com.foxminded.foxstudent108237.university_cms.domain.services.exceptions;

public class MembershipNotFoundException extends EntityNotFoundException {
    public MembershipNotFoundException(Object id) {
        super("StudentGroupMembership", id);
    }

    public MembershipNotFoundException(Object id, Throwable cause) {
        super("StudentGroupMembership", id, cause);
    }
}
