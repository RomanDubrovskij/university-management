package com.foxminded.foxstudent108237.university_cms.repositories.specifications;

import com.foxminded.foxstudent108237.university_cms.domain.models.Group_;
import com.foxminded.foxstudent108237.university_cms.domain.models.StudentGroupMembership;
import com.foxminded.foxstudent108237.university_cms.domain.models.StudentGroupMembership_;
import com.foxminded.foxstudent108237.university_cms.domain.models.Student_;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.util.SpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

public abstract class MembershipSpecifications {

    private MembershipSpecifications() {

    }

    public static Specification<StudentGroupMembership> hasId(Integer id) {
        return SpecificationBuilder.equal(StudentGroupMembership_.id, id);
    }

    public static Specification<StudentGroupMembership> hasGroupId(Integer groupId) {
        return SpecificationBuilder.associationEqual(StudentGroupMembership_.group, Group_.id, groupId);
    }

    public static Specification<StudentGroupMembership> hasStudentId(Integer studentId) {
        return SpecificationBuilder.associationEqual(StudentGroupMembership_.student, Student_.id, studentId);
    }
}
