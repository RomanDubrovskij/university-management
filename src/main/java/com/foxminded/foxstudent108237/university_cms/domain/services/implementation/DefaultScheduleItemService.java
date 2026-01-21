package com.foxminded.foxstudent108237.university_cms.domain.services.implementation;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.ScheduleItemMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.Schedule;
import com.foxminded.foxstudent108237.university_cms.domain.models.ScheduleItem;
import com.foxminded.foxstudent108237.university_cms.domain.models.Teacher;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.ScheduleItemService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.*;
import com.foxminded.foxstudent108237.university_cms.repositories.DisciplineRepository;
import com.foxminded.foxstudent108237.university_cms.repositories.ScheduleItemRepository;
import com.foxminded.foxstudent108237.university_cms.repositories.ScheduleRepository;
import com.foxminded.foxstudent108237.university_cms.repositories.TeacherRepository;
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
public class DefaultScheduleItemService implements ScheduleItemService {

    private final ScheduleItemRepository scheduleItemRepository;
    private final ScheduleRepository scheduleRepository;
    private final TeacherRepository teacherRepository;
    private final DisciplineRepository disciplineRepository;
    private final ScheduleItemMapper scheduleItemMapper;

    @Autowired
    public DefaultScheduleItemService(ScheduleItemRepository scheduleItemRepository, ScheduleRepository scheduleRepository,
                                      TeacherRepository teacherRepository, DisciplineRepository disciplineRepository,
                                      ScheduleItemMapper scheduleItemMapper) {
        this.scheduleItemRepository = scheduleItemRepository;
        this.scheduleRepository = scheduleRepository;
        this.teacherRepository = teacherRepository;
        this.disciplineRepository = disciplineRepository;
        this.scheduleItemMapper = scheduleItemMapper;
    }

    @Override
    public Page<ScheduleItem> findAll(Specification<ScheduleItem> specification, Pageable pageable) {
        return scheduleItemRepository.findAll(specification, pageable);
    }

    @Override
    public Optional<ScheduleItem> findById(Integer id) {
        return scheduleItemRepository.findById(id);
    }

    @Override
    public ScheduleItem getById(Integer id) throws EntityNotFoundException {
        return scheduleItemRepository.findById(id).orElseThrow(() -> new ScheduleItemNotFoundException(id));
    }

    @Override
    @Transactional
    public ScheduleItem save(ScheduleItem scheduleItem) {
        return scheduleItemRepository.save(scheduleItem);
    }

    @Override
    @Transactional
    public void saveAll(Collection<ScheduleItem> scheduleItems) {
        scheduleItemRepository.saveAll(scheduleItems);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        scheduleItemRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ScheduleItem createScheduleItem(ScheduleItemCreateDto scheduleItemCreateDto) {
        Schedule schedule = scheduleRepository.findById(scheduleItemCreateDto.scheduleId())
                .orElseThrow(() -> new ScheduleNotFoundException(scheduleItemCreateDto.scheduleId()));

        LocalDate date = schedule.getDate();
        if (!date.equals(scheduleItemCreateDto.start().toLocalDate()) ||
                !date.equals(scheduleItemCreateDto.finish().toLocalDate())) {
            throw new InvalidScheduleItemDateException("Start and finish times must be on the same day as the schedule date: %s"
                    .formatted(date));
        }

        Teacher teacher = teacherRepository.findWithDisciplinesById(scheduleItemCreateDto.teacherId())
                .orElseThrow(() -> new TeacherNotFoundException(scheduleItemCreateDto.teacherId()));

        Discipline discipline = disciplineRepository.findById(scheduleItemCreateDto.disciplineId())
                .orElseThrow(() -> new DisciplineNotFoundException(scheduleItemCreateDto.disciplineId()));

        if (!teacher.getDisciplines().contains(discipline)) {
            throw new TeacherDisciplineMismatchException("The teacher with id %s is not qualified to teach the discipline with id %s"
                    .formatted(teacher.getId(), discipline.getId()));
        }

        ScheduleItem scheduleItem = scheduleItemMapper.toScheduleItemFromCreateDto(scheduleItemCreateDto);

        schedule.addScheduleItem(scheduleItem);
        teacher.addScheduleItem(scheduleItem);
        discipline.addScheduleItem(scheduleItem);

        return scheduleItemRepository.save(scheduleItem);
    }

    @Override
    @Transactional
    public ScheduleItem update(Integer id, ScheduleItemEditDto scheduleItemEditDto) {
        ScheduleItem scheduleItemToUpdate = getById(id);

        Schedule scheduleToUpdate = scheduleItemToUpdate.getSchedule();
        Teacher teacherToUpdate = scheduleItemToUpdate.getTeacher();
        Discipline disciplineToUpdate = scheduleItemToUpdate.getDiscipline();

        if (!scheduleItemEditDto.scheduleId().equals(scheduleToUpdate.getId())) {
            scheduleToUpdate = scheduleRepository.findById(scheduleItemEditDto.id())
                    .orElseThrow(() -> new ScheduleNotFoundException(scheduleItemEditDto.id()));

            LocalDate date = scheduleToUpdate.getDate();
            if (!date.equals(scheduleItemEditDto.start().toLocalDate()) ||
                    !date.equals(scheduleItemEditDto.finish().toLocalDate())) {
                throw new InvalidScheduleItemDateException("Start and finish times must be on the same day as the schedule date: %s"
                        .formatted(date));
            }
        }

        if (!scheduleItemEditDto.teacherId().equals(teacherToUpdate.getId())) {
            teacherToUpdate = teacherRepository.findWithDisciplinesById(scheduleItemEditDto.teacherId())
                    .orElseThrow(() -> new TeacherNotFoundException(scheduleItemEditDto.teacherId()));
        }

        if (!scheduleItemEditDto.disciplineId().equals(scheduleItemToUpdate.getDiscipline().getId())) {
            disciplineToUpdate = disciplineRepository.findById(scheduleItemEditDto.disciplineId())
                    .orElseThrow(() -> new DisciplineNotFoundException(scheduleItemEditDto.disciplineId()));
        }

        if (!teacherToUpdate.getDisciplines().contains(disciplineToUpdate)) {
            throw new TeacherDisciplineMismatchException("The teacher with id %s is not qualified to teach the discipline with id %s"
                    .formatted(teacherToUpdate.getId(), disciplineToUpdate.getId()));
        }

        scheduleToUpdate.addScheduleItem(scheduleItemToUpdate);
        teacherToUpdate.addScheduleItem(scheduleItemToUpdate);
        disciplineToUpdate.addScheduleItem(scheduleItemToUpdate);

        scheduleItemMapper.updateFromDto(scheduleItemEditDto, scheduleItemToUpdate);

        return scheduleItemToUpdate;
    }

    @Override
    public Optional<ScheduleItem> findByScheduleIdAndOrderItem(Integer scheduleId, Integer orderItem) {
        return scheduleItemRepository.findByScheduleIdAndOrderItem(scheduleId, orderItem);
    }
}
