package com.foxminded.foxstudent108237.university_cms.domain.services.exceptions;

public class ScheduleNotFoundException extends EntityNotFoundException {
    public ScheduleNotFoundException(Object id) {
        super("Schedule", id);
    }

    public ScheduleNotFoundException(Object id, Throwable cause) {
        super("Schedule", id, cause);
    }
}
