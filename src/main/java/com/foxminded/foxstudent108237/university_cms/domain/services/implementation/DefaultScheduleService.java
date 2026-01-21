package com.foxminded.foxstudent108237.university_cms.domain.services.implementation;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.ScheduleMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
import com.foxminded.foxstudent108237.university_cms.domain.models.Schedule;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.GroupService;
import com.foxminded.foxstudent108237.university_cms.domain.services.ScheduleService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.EntityNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.GroupNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.ScheduleNotFoundException;
import com.foxminded.foxstudent108237.university_cms.repositories.ScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DefaultScheduleService implements ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final GroupService groupService;
    private final ScheduleMapper scheduleMapper;

    @Autowired
    public DefaultScheduleService(ScheduleRepository scheduleRepository, ScheduleMapper scheduleMapper, GroupService groupService) {
        this.scheduleRepository = scheduleRepository;
        this.scheduleMapper = scheduleMapper;
        this.groupService = groupService;
    }

    @Override
    public Optional<Schedule> findById(Integer id) {
        return scheduleRepository.findById(id);
    }

    @Override
    public Page<Schedule> findAll(Specification<Schedule> specification, Pageable pageable) {
        return scheduleRepository.findAll(specification, pageable);
    }

    @Override
    public Schedule getById(Integer id) throws EntityNotFoundException {
        return scheduleRepository.findById(id).orElseThrow(() -> new ScheduleNotFoundException(id));
    }

    @Override
    @Transactional
    public Schedule save(Schedule schedule) {
        return scheduleRepository.save(schedule);
    }

    @Override
    @Transactional
    public void saveAll(Collection<Schedule> schedules) {
        scheduleRepository.saveAll(schedules);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        scheduleRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Schedule createSchedule(ScheduleCreateDto scheduleCreateDto) {
        Group group = groupService.findWithSchedulesById(scheduleCreateDto.groupId())
                .orElseThrow(() -> new GroupNotFoundException(scheduleCreateDto.groupId()));
        Schedule schedule = scheduleMapper.toScheduleFromCreateDto(scheduleCreateDto);

        group.addSchedule(schedule);

        return scheduleRepository.save(schedule);
    }

    @Override
    @Transactional
    public Schedule update(Integer id, ScheduleEditDto scheduleEditDto) {
        Schedule scheduleToUpdate = getById(id);

        if (!scheduleToUpdate.getGroup().getId().equals(scheduleEditDto.groupId())) {
            Group group = groupService.findWithSchedulesById(scheduleEditDto.groupId())
                    .orElseThrow(() -> new GroupNotFoundException(scheduleEditDto.groupId()));

            group.addSchedule(scheduleToUpdate);
        }

        scheduleMapper.updateFromDto(scheduleEditDto, scheduleToUpdate);

        return scheduleToUpdate;
    }

    @Override
    public Optional<Schedule> findByDateAndGroup(LocalDate date, Integer groupId) {
        return scheduleRepository.findByDateAndGroupId(date, groupId);
    }
}
