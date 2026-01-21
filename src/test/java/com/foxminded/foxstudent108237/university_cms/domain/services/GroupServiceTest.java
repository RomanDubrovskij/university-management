package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.GroupMapper;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.GroupMapperImpl;
import com.foxminded.foxstudent108237.university_cms.domain.models.*;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.CourseNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.GroupNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.implementation.DefaultGroupService;
import com.foxminded.foxstudent108237.university_cms.repositories.GroupRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.Optional;

@SpringBootTest(classes = DefaultGroupService.class)
@Import(GroupMapperImpl.class)
class GroupServiceTest {

    @Autowired
    GroupService groupService;

    @MockitoBean
    GroupRepository groupRepository;
    @MockitoBean
    CourseService courseService;
    @MockitoSpyBean
    GroupMapper groupMapper;

    private Integer id;
    private String name;
    private Integer number;
    private GroupType groupType;
    private Integer courseId;

    @BeforeEach
    void setUp() {
        id = 1;
        name = "G1";
        number = 1;
        groupType = GroupType.MAIN;
        courseId = 1;
    }

    @Test
    void createGroup_ifDtoIsCorrect_shouldCreate() {
        GroupCreateDto dto = new GroupCreateDto(name, number, groupType, courseId);

        Group group = new Group();
        group.setName(name);
        group.setNumber(number);
        group.setGroupType(groupType);

        Course course = new Course(courseId);

        Mockito.when(courseService.findWithGroupsById(dto.courseId())).thenReturn(Optional.of(course));
        Mockito.when(groupRepository.save(Mockito.any(Group.class))).thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        Group actual = groupService.createGroup(dto);

        Assertions.assertEquals(name, actual.getName());
        Assertions.assertEquals(number, actual.getNumber());
        Assertions.assertEquals(groupType, actual.getGroupType());
        Assertions.assertTrue(course.getGroups().contains(actual));

        Mockito.verify(courseService, Mockito.times(1)).findWithGroupsById(courseId);
        Mockito.verify(groupMapper, Mockito.times(1)).toGroupFromCreateDto(dto);
        Mockito.verify(groupRepository, Mockito.times(1)).save(group);
    }

    @Test
    void createGroup_ifCourseIdInDtoIsIncorrect_shouldThrowCourseNotFoundException() {
        GroupCreateDto dto = new GroupCreateDto(null, null, null, courseId);

        Mockito.when(courseService.findWithGroupsById(courseId)).thenReturn(Optional.empty());

        Assertions.assertThrows(CourseNotFoundException.class, () -> groupService.createGroup(dto));

        Mockito.verify(courseService, Mockito.times(1)).findWithGroupsById(courseId);
    }

    @Test
    void update_ifIdAndDtoIsCorrectWithUpdateCourse_shouldUpdate() {
        GroupEditDto dto = new GroupEditDto(id, "G2", 2, GroupType.ELECTIVE, courseId);

        Course newCourse = new Course(courseId);

        Course courseToUpdate = new Course(2);

        Group groupToUpdate = new Group();
        groupToUpdate.setName("G1");
        groupToUpdate.setNumber(1);
        groupToUpdate.setGroupType(GroupType.MAIN);
        courseToUpdate.addGroup(groupToUpdate);

        Mockito.when(groupRepository.findById(courseId)).thenReturn(Optional.of(groupToUpdate));
        Mockito.when(courseService.getById(dto.courseId())).thenReturn(newCourse);

        Group actual = groupService.update(id, dto);

        Assertions.assertEquals(dto.id(), actual.getId());
        Assertions.assertEquals(dto.name(), actual.getName());
        Assertions.assertEquals(dto.number(), actual.getNumber());
        Assertions.assertEquals(dto.groupType(), actual.getGroupType());
        Assertions.assertEquals(newCourse, actual.getCourse());
        Assertions.assertTrue(newCourse.getGroups().contains(actual));

        Mockito.verify(groupRepository, Mockito.times(1)).findById(id);
        Mockito.verify(courseService, Mockito.times(1)).getById(dto.courseId());
        Mockito.verify(groupMapper, Mockito.times(1)).updateFromDto(dto, groupToUpdate);
    }

    @Test
    void update_ifIdAndDtoIsCorrectWithoutUpdateCourse_shouldUpdate() {
        GroupEditDto dto = new GroupEditDto(id, "G2", 2, GroupType.ELECTIVE, courseId);

        Course course = new Course(courseId);

        Group groupToUpdate = new Group();
        groupToUpdate.setName(name);
        groupToUpdate.setNumber(number);
        groupToUpdate.setGroupType(groupType);

        course.addGroup(groupToUpdate);

        Mockito.when(groupRepository.findById(id)).thenReturn(Optional.of(groupToUpdate));

        Group actual = groupService.update(id, dto);

        Assertions.assertEquals(dto.id(), actual.getId());
        Assertions.assertEquals(dto.name(), actual.getName());
        Assertions.assertEquals(dto.number(), actual.getNumber());
        Assertions.assertEquals(dto.groupType(), actual.getGroupType());
        Assertions.assertEquals(course, actual.getCourse());
        Assertions.assertTrue(course.getGroups().contains(actual));

        Mockito.verify(groupRepository, Mockito.times(1)).findById(id);
        Mockito.verify(groupMapper, Mockito.times(1)).updateFromDto(dto, groupToUpdate);
    }

    @Test
    void update_ifIdIncorrect_shouldThrowGroupNotFoundException() {
        GroupEditDto dto = new GroupEditDto(id, name, number, groupType, courseId);

        Mockito.when(groupRepository.findById(id)).thenReturn(Optional.empty());

        Assertions.assertThrows(GroupNotFoundException.class, () -> groupService.update(id, dto));

        Mockito.verify(groupRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void update_ifIdIsCorrectAndCourseByCourseIdInDtoDoesNotExist_shouldThrowCourseNotFoundException() {
        GroupEditDto dto = new GroupEditDto(id, name, number, groupType, courseId);

        Group groupToUpdate = new Group();
        groupToUpdate.setCourse(new Course(2));

        Mockito.when(groupRepository.findById(id)).thenReturn(Optional.of(groupToUpdate));
        Mockito.when(courseService.getById(courseId)).thenThrow(CourseNotFoundException.class);

        Assertions.assertThrows(CourseNotFoundException.class, () -> groupService.update(id, dto));

        Mockito.verify(groupRepository, Mockito.times(1)).findById(id);
        Mockito.verify(courseService, Mockito.times(1)).getById(courseId);
    }

    @Test
    void getWithMembershipsById_ifGroupIdIsCorrect_shouldReturnGroup() {
        Group expected = new Group(name, number);

        Mockito.when(groupRepository.findWithMembershipsById(id)).thenReturn(Optional.of(expected));

        Group actual = groupService.getWithMembershipsById(id);

        Assertions.assertEquals(expected, actual);

        Mockito.verify(groupRepository, Mockito.times(1)).findWithMembershipsById(id);
    }

    @Test
    void getWithMembershipsById_ifGroupIdIsIncorrect_shouldThrowGroupNotFoundException() {
        Mockito.when(groupRepository.findWithMembershipsById(id)).thenReturn(Optional.empty());

        Assertions.assertThrows(GroupNotFoundException.class, () -> groupService.getWithMembershipsById(id));

        Mockito.verify(groupRepository, Mockito.times(1)).findWithMembershipsById(id);
    }

    @Test
    void findWithSchedulesById_ifGroupIdIsCorrect_shouldReturnGroup() {
        Group expected = new Group(name, number);
        expected.addSchedule(new Schedule());

        Mockito.when(groupRepository.findWithSchedulesById(id)).thenReturn(Optional.of(expected));

        Group actual = groupService.findWithSchedulesById(id).orElseThrow();

        Assertions.assertEquals(expected, actual);
        Assertions.assertFalse(actual.getSchedules().isEmpty());

        Mockito.verify(groupRepository, Mockito.times(1)).findWithSchedulesById(id);
    }

    @Test
    void findWithSchedulesById_ifGroupIdIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(groupRepository.findWithSchedulesById(id)).thenReturn(Optional.empty());

        Optional<Group> actual = groupService.findWithSchedulesById(id);

        Assertions.assertTrue(actual.isEmpty());

        Mockito.verify(groupRepository, Mockito.times(1)).findWithSchedulesById(id);
    }

    @Test
    void findWithMembershipsById_ifGroupIdIsCorrect_shouldReturnGroup() {
        Group expected = new Group(name, number);
        expected.addMembership(new StudentGroupMembership());

        Mockito.when(groupRepository.findWithMembershipsById(id)).thenReturn(Optional.of(expected));

        Group actual = groupService.findWithMembershipsById(id).orElseThrow();

        Assertions.assertEquals(expected, actual);
        Assertions.assertFalse(actual.getMemberships().isEmpty());

        Mockito.verify(groupRepository, Mockito.times(1)).findWithMembershipsById(id);
    }

    @Test
    void findWithMembershipsById_ifGroupIdIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(groupRepository.findWithMembershipsById(id)).thenReturn(Optional.empty());

        Optional<Group> actual = groupService.findWithMembershipsById(id);

        Assertions.assertTrue(actual.isEmpty());

        Mockito.verify(groupRepository, Mockito.times(1)).findWithMembershipsById(id);
    }

    @Test
    void findByNameAndNumberAndCourseId_ifNameAndNumberAndCourseIdIsCorrect_shouldReturnGroup() {
        Group expected = new Group(id);

        Mockito.when(groupRepository.findByNameAndNumberAndCourseId(name, number, courseId)).thenReturn(Optional.of(expected));

        Group actual = groupService.findByNameAndNumberAndCourseId(name, number, courseId).orElseThrow();

        Assertions.assertEquals(expected, actual);

        Mockito.verify(groupRepository, Mockito.times(1)).findByNameAndNumberAndCourseId(name, number, courseId);
    }

    @Test
    void findByNameAndNumberAndCourseId_ifNameAndNumberAndCourseIdIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(groupRepository.findByNameAndNumberAndCourseId(name, number, courseId)).thenReturn(Optional.empty());

        Optional<Group> actual = groupService.findByNameAndNumberAndCourseId(name, number, courseId);

        Assertions.assertTrue(actual.isEmpty());

        Mockito.verify(groupRepository, Mockito.times(1)).findByNameAndNumberAndCourseId(name, number, courseId);
    }
}
