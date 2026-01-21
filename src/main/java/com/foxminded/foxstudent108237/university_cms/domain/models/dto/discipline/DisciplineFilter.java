package com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline;

import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.Filter;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.DisciplineSpecifications;
import org.springframework.data.jpa.domain.Specification;

public record DisciplineFilter(Integer id, String name) implements Filter<Discipline> {

    @Override
    public Specification<Discipline> toSpecification() {
        return Specification.where(DisciplineSpecifications.hasId(id)).and(DisciplineSpecifications.hasName(name));
    }
}
