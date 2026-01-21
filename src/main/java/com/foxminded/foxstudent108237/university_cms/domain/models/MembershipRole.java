package com.foxminded.foxstudent108237.university_cms.domain.models;

public enum MembershipRole {
    ACTIVE("Active"),
    HEADMAN("Group Leader"),
    INACTIVE("Inactive");

    private final String value;

    MembershipRole(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
