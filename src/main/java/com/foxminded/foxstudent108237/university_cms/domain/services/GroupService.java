package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupEditDto;

import java.util.Optional;

public interface GroupService extends CrudService<Group, Integer>, PaginationService<Group> {
    Group createGroup(GroupCreateDto groupCreateDto);

    Group update(Integer id, GroupEditDto groupEditDto);

    Group getWithMembershipsById(Integer groupId);

    Optional<Group> findWithSchedulesById(Integer groupId);

    Optional<Group> findWithMembershipsById(Integer groupId);

    Optional<Group> findByNameAndNumberAndCourseId(String name, Integer number, Integer courseId);
}
