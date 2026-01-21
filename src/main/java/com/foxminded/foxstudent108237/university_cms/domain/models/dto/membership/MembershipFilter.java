package com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership;

import com.foxminded.foxstudent108237.university_cms.domain.models.MembershipRole;
import com.foxminded.foxstudent108237.university_cms.domain.models.StudentGroupMembership;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.Filter;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.MembershipSpecifications;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public record MembershipFilter(Integer id,
                               MembershipRole membershipRole,
                               LocalDateTime enrollmentDate) implements Filter<StudentGroupMembership> {

    @Override
    public Specification<StudentGroupMembership> toSpecification() {
        return Specification.where(MembershipSpecifications.hasId(id));
    }
}
