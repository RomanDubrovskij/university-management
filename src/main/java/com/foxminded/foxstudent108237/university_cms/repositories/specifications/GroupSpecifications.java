package com.foxminded.foxstudent108237.university_cms.repositories.specifications;

import com.foxminded.foxstudent108237.university_cms.domain.models.Course_;
import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
import com.foxminded.foxstudent108237.university_cms.domain.models.GroupType;
import com.foxminded.foxstudent108237.university_cms.domain.models.Group_;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.util.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

public abstract class GroupSpecifications {

    private GroupSpecifications() {

    }

    public static Specification<Group> hasId(Integer id) {
        return SpecificationBuilder.equal(Group_.id, id);
    }

    public static Specification<Group> hasName(String name) {
        return SpecificationBuilder.like(Group_.name, name);
    }

    public static Specification<Group> hasNumber(Integer number) {
        return SpecificationBuilder.equal(Group_.number, number);
    }

    public static Specification<Group> hasGroupType(GroupType groupType) {
        return SpecificationBuilder.equal(Group_.groupType, groupType);
    }

    public static Specification<Group> hasCourseId(Integer courseId) {
        return SpecificationBuilder.associationEqual(Group_.course, Course_.id, courseId);
    }
}
