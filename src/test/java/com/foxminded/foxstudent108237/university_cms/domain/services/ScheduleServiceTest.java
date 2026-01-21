package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.ScheduleMapper;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.ScheduleMapperImpl;
import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
import com.foxminded.foxstudent108237.university_cms.domain.models.Schedule;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.GroupNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.ScheduleNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.implementation.DefaultScheduleService;
import com.foxminded.foxstudent108237.university_cms.repositories.ScheduleRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.LocalDate;
import java.util.Optional;

@SpringBootTest(classes = DefaultScheduleService.class)
@Import(ScheduleMapperImpl.class)
class ScheduleServiceTest {

    @Autowired
    ScheduleService scheduleService;

    @MockitoBean
    ScheduleRepository scheduleRepository;
    @MockitoBean
    GroupService groupService;
    @MockitoSpyBean
    ScheduleMapper scheduleMapper;

    private Integer id;
    private LocalDate date;
    private Integer groupId;
    private String groupName;
    private Integer groupNumber;

    @BeforeEach
    void setUp() {
        id = 1;
        date = LocalDate.of(2000, 1, 1);
        groupId = 1;
        groupName = "G1";
        groupNumber = 1;
    }

    @Test
    void createSchedule_ifDtoIsCorrect_shouldCreate() {
        ScheduleCreateDto dto = new ScheduleCreateDto(date, groupId);

        Group group = new Group(groupName, groupNumber);

        Mockito.when(groupService.findWithSchedulesById(dto.groupId())).thenReturn(Optional.of(group));
        Mockito.when(scheduleRepository.save(Mockito.any(Schedule.class))).thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        Schedule actual = scheduleService.createSchedule(dto);

        Assertions.assertEquals(date, actual.getDate());
        Assertions.assertTrue(group.getSchedules().contains(actual));

        Mockito.verify(groupService, Mockito.times(1)).findWithSchedulesById(dto.groupId());
        Mockito.verify(scheduleMapper, Mockito.times(1)).toScheduleFromCreateDto(dto);
        Mockito.verify(scheduleRepository, Mockito.times(1)).save(Mockito.any(Schedule.class));
    }

    @Test
    void createSchedule_ifGroupIdInDtoIsIncorrect_shouldThrowGroupNotFoundException() {
        ScheduleCreateDto dto = new ScheduleCreateDto(date, groupId);

        Mockito.when(groupService.findWithSchedulesById(groupId)).thenReturn(Optional.empty());

        Assertions.assertThrows(GroupNotFoundException.class, () -> scheduleService.createSchedule(dto));

        Mockito.verify(groupService, Mockito.times(1)).findWithSchedulesById(groupId);
    }

    @Test
    void update_ifIdAndDtoIsCorrectWithUpdateGroup_shouldUpdate() {
        Integer newGroupId = 2;

        ScheduleEditDto dto = new ScheduleEditDto(id, LocalDate.of(2000, 1, 2), newGroupId);

        Group newGroup = new Group(groupName, 2);
        newGroup.setId(newGroupId);

        Group groupToUpdate = new Group(groupName, groupNumber);
        groupToUpdate.setId(groupId);

        Schedule scheduleToUpdate = new Schedule(id);
        scheduleToUpdate.setDate(date);
        groupToUpdate.addSchedule(scheduleToUpdate);

        Mockito.when(scheduleRepository.findById(id)).thenReturn(Optional.of(scheduleToUpdate));
        Mockito.when(groupService.findWithSchedulesById(dto.groupId())).thenReturn(Optional.of(newGroup));

        Schedule actual = scheduleService.update(id, dto);

        Assertions.assertEquals(dto.id(), actual.getId());
        Assertions.assertEquals(dto.date(), actual.getDate());

        Group actualGroup = actual.getGroup();

        Assertions.assertEquals(dto.groupId(), actualGroup.getId());
        Assertions.assertTrue(actualGroup.getSchedules().contains(actual));

        Mockito.verify(scheduleRepository, Mockito.times(1)).findById(id);
        Mockito.verify(groupService, Mockito.times(1)).findWithSchedulesById(dto.groupId());
        Mockito.verify(scheduleMapper, Mockito.times(1)).updateFromDto(dto, scheduleToUpdate);
    }

    @Test
    void update_ifIdAndDtoIsCorrectWithoutUpdateGroup_shouldUpdate() {
        ScheduleEditDto dto = new ScheduleEditDto(id, LocalDate.of(2000, 1, 2), groupId);

        Group group = new Group(groupName, groupNumber);
        group.setId(groupId);

        Schedule scheduleToUpdate = new Schedule(id);
        scheduleToUpdate.setDate(date);
        group.addSchedule(scheduleToUpdate);

        Mockito.when(scheduleRepository.findById(id)).thenReturn(Optional.of(scheduleToUpdate));

        Schedule actual = scheduleService.update(id, dto);

        Assertions.assertEquals(dto.id(), actual.getId());
        Assertions.assertEquals(dto.date(), actual.getDate());

        Group actualGroup = actual.getGroup();

        Assertions.assertEquals(dto.groupId(), actualGroup.getId());
        Assertions.assertTrue(actualGroup.getSchedules().contains(actual));

        Mockito.verify(scheduleRepository, Mockito.times(1)).findById(id);
        Mockito.verify(scheduleMapper, Mockito.times(1)).updateFromDto(dto, scheduleToUpdate);
    }

    @Test
    void update_ifIdIncorrect_shouldThrowScheduleNotFoundException() {
        ScheduleEditDto dto = new ScheduleEditDto(id, null, null);

        Mockito.when(scheduleRepository.findById(id)).thenReturn(Optional.empty());

        Assertions.assertThrows(ScheduleNotFoundException.class, () -> scheduleService.update(id, dto));

        Mockito.verify(scheduleRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void update_ifIdIsCorrectAndGroupByGroupIdInDtoDoesNotExist_shouldThrowGroupNotFoundException() {
        ScheduleEditDto dto = new ScheduleEditDto(id, date, groupId);

        Schedule scheduleToUpdate = new Schedule(id);
        Group group = new Group(groupName, 2);
        group.setId(2);
        group.addSchedule(scheduleToUpdate);

        Mockito.when(scheduleRepository.findById(id)).thenReturn(Optional.of(scheduleToUpdate));
        Mockito.when(groupService.findWithSchedulesById(groupId)).thenReturn(Optional.empty());

        Assertions.assertThrows(GroupNotFoundException.class, () -> scheduleService.update(id, dto));

        Mockito.verify(scheduleRepository, Mockito.times(1)).findById(id);
        Mockito.verify(groupService, Mockito.times(1)).findWithSchedulesById(groupId);
    }

    @Test
    void findByDateAndGroup_ifDateAndGroupIdIsCorrect_shouldReturnSchedule() {
        Schedule expected = new Schedule(id);

        Mockito.when(scheduleRepository.findByDateAndGroupId(date, groupId)).thenReturn(Optional.of(expected));

        Schedule actual = scheduleService.findByDateAndGroup(date, groupId).orElseThrow();

        Assertions.assertEquals(expected, actual);

        Mockito.verify(scheduleRepository, Mockito.times(1)).findByDateAndGroupId(date, groupId);
    }

    @Test
    void findByDateAndGroup_ifDateAndGroupIdIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(scheduleRepository.findByDateAndGroupId(date, groupId)).thenReturn(Optional.empty());

        Optional<Schedule> actual = scheduleService.findByDateAndGroup(date, groupId);

        Assertions.assertTrue(actual.isEmpty());

        Mockito.verify(scheduleRepository, Mockito.times(1)).findByDateAndGroupId(date, groupId);
    }
}
