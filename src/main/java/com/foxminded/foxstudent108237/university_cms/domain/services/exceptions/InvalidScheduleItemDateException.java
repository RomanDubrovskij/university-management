package com.foxminded.foxstudent108237.university_cms.domain.services.exceptions;

public class InvalidScheduleItemDateException extends DomainException {
    public InvalidScheduleItemDateException(String message) {
        super(message);
    }

    public InvalidScheduleItemDateException(String message, Throwable cause) {
        super(message, cause);
    }
}
