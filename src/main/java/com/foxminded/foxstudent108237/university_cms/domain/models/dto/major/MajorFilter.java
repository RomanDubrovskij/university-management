package com.foxminded.foxstudent108237.university_cms.domain.models.dto.major;

import com.foxminded.foxstudent108237.university_cms.domain.models.Major;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.Filter;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.MajorSpecifications;
import org.springframework.data.jpa.domain.Specification;

public record MajorFilter(Integer id, String name) implements Filter<Major> {

    @Override
    public Specification<Major> toSpecification() {
        return Specification.where(MajorSpecifications.hasId(id)).and(MajorSpecifications.hasName(name));
    }
}
