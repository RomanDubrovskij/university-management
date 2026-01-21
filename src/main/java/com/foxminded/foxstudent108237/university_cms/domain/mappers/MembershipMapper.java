package com.foxminded.foxstudent108237.university_cms.domain.mappers;

import com.foxminded.foxstudent108237.university_cms.domain.models.StudentGroupMembership;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipEditDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MembershipMapper {

    StudentGroupMembership toMembership(MembershipCreateDto dto);

    MembershipEditDto toMembershipEditDto(StudentGroupMembership membership);

    void updateFromDto(MembershipEditDto dto, @MappingTarget StudentGroupMembership membershipToUpdate);
}
