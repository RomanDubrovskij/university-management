package com.foxminded.foxstudent108237.university_cms.domain.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

public interface PaginationService<T> {

    Page<T> findAll(Specification<T> specification, Pageable pageable);
}
