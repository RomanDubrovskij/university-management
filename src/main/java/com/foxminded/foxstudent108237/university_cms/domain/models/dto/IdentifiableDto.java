package com.foxminded.foxstudent108237.university_cms.domain.models.dto;

public interface IdentifiableDto {

    default Integer id() {
        return null;
    }
}
