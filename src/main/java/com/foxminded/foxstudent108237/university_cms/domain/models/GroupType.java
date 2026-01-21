package com.foxminded.foxstudent108237.university_cms.domain.models;

public enum GroupType {
    MAIN("MAIN"),
    ELECTIVE("ELECTIVE");

    private final String value;

    GroupType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
