package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.models.StudentGroupMembership;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipEditDto;

import java.util.Optional;

public interface StudentGroupMembershipService extends CrudService<StudentGroupMembership, Integer>, PaginationService<StudentGroupMembership> {

    StudentGroupMembership createNewMembership(MembershipCreateDto membershipCreateDto);

    StudentGroupMembership update(Integer id, MembershipEditDto membershipEditDto);

    Optional<StudentGroupMembership> findByStudentPersonUsernameAndGroupId(String studentUsername, Integer groupId);

    boolean isStudentInGroup(Integer studentId, Integer groupId);
}
