package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.models.Schedule;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleEditDto;

import java.time.LocalDate;
import java.util.Optional;

public interface ScheduleService extends CrudService<Schedule, Integer>, PaginationService<Schedule> {

    Schedule createSchedule(ScheduleCreateDto scheduleCreateDto);

    Schedule update(Integer id, ScheduleEditDto scheduleEditDto);

    Optional<Schedule> findByDateAndGroup(LocalDate date, Integer groupId);
}
