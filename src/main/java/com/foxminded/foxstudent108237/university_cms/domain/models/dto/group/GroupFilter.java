package com.foxminded.foxstudent108237.university_cms.domain.models.dto.group;

import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
import com.foxminded.foxstudent108237.university_cms.domain.models.GroupType;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.Filter;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.GroupSpecifications;
import org.springframework.data.jpa.domain.Specification;

public record GroupFilter(Integer id, String name, Integer number, GroupType groupType) implements Filter<Group> {

    @Override
    public Specification<Group> toSpecification() {
        return Specification.where(GroupSpecifications.hasId(id))
                .and(GroupSpecifications.hasName(name))
                .and(GroupSpecifications.hasNumber(number))
                .and(GroupSpecifications.hasGroupType(groupType));
    }
}
