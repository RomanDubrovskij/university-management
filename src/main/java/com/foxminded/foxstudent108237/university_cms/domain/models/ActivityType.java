package com.foxminded.foxstudent108237.university_cms.domain.models;

public enum ActivityType {
    LECTURE("Lecture"),
    PRACTICAL("Practical"),
    EXAM("Exam");

    private final String value;

    ActivityType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
