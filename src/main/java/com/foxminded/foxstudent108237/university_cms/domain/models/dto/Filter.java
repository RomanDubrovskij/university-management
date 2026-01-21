package com.foxminded.foxstudent108237.university_cms.domain.models.dto;

import org.springframework.data.jpa.domain.Specification;

public interface Filter<T> {

    Specification<T> toSpecification();

    default Specification<T> toSpecification(Specification<T> specification) {
        return toSpecification().and(specification);
    }
}
