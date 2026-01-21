package com.foxminded.foxstudent108237.university_cms.domain.services.implementation;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.GroupMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.CourseService;
import com.foxminded.foxstudent108237.university_cms.domain.services.GroupService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.CourseNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.EntityNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.GroupNotFoundException;
import com.foxminded.foxstudent108237.university_cms.repositories.GroupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DefaultGroupService implements GroupService {

    private final GroupRepository groupRepository;
    private final CourseService courseService;
    private final GroupMapper groupMapper;

    @Autowired
    public DefaultGroupService(GroupRepository groupRepository,
                               CourseService courseService, GroupMapper groupMapper) {
        this.groupRepository = groupRepository;
        this.courseService = courseService;
        this.groupMapper = groupMapper;
    }

    @Override
    public Optional<Group> findById(Integer id) {
        return groupRepository.findById(id);
    }

    @Override
    public Page<Group> findAll(Specification<Group> specification, Pageable pageable) {
        return groupRepository.findAll(specification, pageable);
    }

    @Override
    public Group getById(Integer id) throws EntityNotFoundException {
        return groupRepository.findById(id).orElseThrow(() -> new GroupNotFoundException(id));
    }

    @Override
    @Transactional
    public Group save(Group group) {
        return group;
    }

    @Override
    @Transactional
    public void saveAll(Collection<Group> groups) {
        groupRepository.saveAll(groups);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        groupRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Group createGroup(GroupCreateDto groupCreateDto) {
        Course course = courseService.findWithGroupsById(groupCreateDto.courseId())
                .orElseThrow(() -> new CourseNotFoundException(groupCreateDto.courseId()));
        Group group = groupMapper.toGroupFromCreateDto(groupCreateDto);

        course.addGroup(group);

        return groupRepository.save(group);
    }

    @Override
    @Transactional
    public Group update(Integer id, GroupEditDto groupEditDto) {
        Group groupToUpdate = getById(id);

        if (!groupToUpdate.getCourse().getId().equals(groupEditDto.courseId())) {
            Course course = courseService.getById(groupEditDto.courseId());

            course.addGroup(groupToUpdate);
        }

        groupMapper.updateFromDto(groupEditDto, groupToUpdate);

        return groupToUpdate;
    }

    @Override
    public Optional<Group> findWithSchedulesById(Integer groupId) {
        return groupRepository.findWithSchedulesById(groupId);
    }

    @Override
    public Optional<Group> findWithMembershipsById(Integer groupId) {
        return groupRepository.findWithMembershipsById(groupId);
    }

    @Override
    public Group getWithMembershipsById(Integer groupId) {
        return findWithMembershipsById(groupId).orElseThrow(() -> new GroupNotFoundException(groupId));
    }

    @Override
    public Optional<Group> findByNameAndNumberAndCourseId(String name, Integer number, Integer courseId) {
        return groupRepository.findByNameAndNumberAndCourseId(name, number, courseId);
    }
}
