package com.foxminded.foxstudent108237.university_cms.repositories.specifications;

import com.foxminded.foxstudent108237.university_cms.domain.models.Major;
import com.foxminded.foxstudent108237.university_cms.domain.models.Major_;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.util.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

public abstract class MajorSpecifications {

    private MajorSpecifications() {

    }

    public static Specification<Major> hasId(Integer id) {
        return SpecificationBuilder.equal(Major_.id, id);
    }

    public static Specification<Major> hasName(String name) {
        return SpecificationBuilder.like(Major_.name, name);
    }
}
