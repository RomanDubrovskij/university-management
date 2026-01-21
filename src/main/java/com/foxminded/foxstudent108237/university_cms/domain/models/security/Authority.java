package com.foxminded.foxstudent108237.university_cms.domain.models.security;

public enum Authority {
    USER("USER"),
    STUDENT("STUDENT"),
    TEACHER("TEACHER"),
    ADMIN("ADMIN"),
    STUFF("STUFF");

    private final String value;

    Authority(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
