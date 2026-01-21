package com.foxminded.foxstudent108237.university_cms.domain.services.exceptions;

public class ScheduleItemNotFoundException extends EntityNotFoundException {
    public ScheduleItemNotFoundException(Object id) {
        super("ScheduleItem", id);
    }

    public ScheduleItemNotFoundException(Object id, Throwable cause) {
        super("ScheduleItem", id, cause);
    }
}
