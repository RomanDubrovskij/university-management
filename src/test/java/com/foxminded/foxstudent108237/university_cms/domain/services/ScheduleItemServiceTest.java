package com.foxminded.foxstudent108237.university_cms.domain.services;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.ScheduleItemMapper;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.ScheduleItemMapperImpl;
import com.foxminded.foxstudent108237.university_cms.domain.models.*;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.*;
import com.foxminded.foxstudent108237.university_cms.domain.services.implementation.DefaultScheduleItemService;
import com.foxminded.foxstudent108237.university_cms.repositories.DisciplineRepository;
import com.foxminded.foxstudent108237.university_cms.repositories.ScheduleItemRepository;
import com.foxminded.foxstudent108237.university_cms.repositories.ScheduleRepository;
import com.foxminded.foxstudent108237.university_cms.repositories.TeacherRepository;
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
import java.time.LocalDateTime;
import java.util.Optional;

@SpringBootTest(classes = DefaultScheduleItemService.class)
@Import(ScheduleItemMapperImpl.class)
class ScheduleItemServiceTest {

    @Autowired
    ScheduleItemService scheduleItemService;

    @MockitoBean
    ScheduleItemRepository scheduleItemRepository;
    @MockitoBean
    ScheduleRepository scheduleRepository;
    @MockitoBean
    TeacherRepository teacherRepository;
    @MockitoBean
    DisciplineRepository disciplineRepository;
    @MockitoSpyBean
    ScheduleItemMapper scheduleItemMapper;

    private Integer id;
    private Integer orderItem;
    private String audience;
    private ActivityType activityType;
    private LocalDateTime start;
    private LocalDateTime finish;
    private Integer scheduleId;
    private Integer teacherId;
    private Integer disciplineId;

    @BeforeEach
    void setUp() {
        id = 1;
        orderItem = 1;
        audience = "A1";
        activityType = ActivityType.LECTURE;
        start = LocalDateTime.of(2000, 1, 1, 0, 0);
        finish = LocalDateTime.of(2000, 1, 1, 1, 0);
        scheduleId = 1;
        teacherId = 1;
        disciplineId = 1;
    }

    @Test
    void createScheduleItem_ifDtoIsCorrect_shouldCreate() {
        ScheduleItemCreateDto dto = new ScheduleItemCreateDto(orderItem, audience, activityType, start, finish,
                scheduleId, teacherId, disciplineId);

        Schedule schedule = new Schedule(dto.scheduleId());
        schedule.setDate(LocalDate.of(2000, 1, 1));

        Discipline discipline = new Discipline(dto.disciplineId());
        discipline.setName("DN1");

        Teacher teacher = new Teacher(dto.teacherId());
        teacher.addDiscipline(discipline);

        Mockito.when(scheduleRepository.findById(dto.scheduleId())).thenReturn(Optional.of(schedule));
        Mockito.when(teacherRepository.findWithDisciplinesById(dto.teacherId())).thenReturn(Optional.of(teacher));
        Mockito.when(disciplineRepository.findById(dto.disciplineId())).thenReturn(Optional.of(discipline));
        Mockito.when(scheduleItemRepository.save(Mockito.any(ScheduleItem.class))).thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        ScheduleItem actual = scheduleItemService.createScheduleItem(dto);

        Assertions.assertEquals(dto.orderItem(), actual.getOrderItem());
        Assertions.assertEquals(dto.audience(), actual.getAudience());
        Assertions.assertEquals(dto.activityType(), actual.getActivityType());
        Assertions.assertEquals(dto.start(), actual.getStart());
        Assertions.assertEquals(dto.finish(), actual.getFinish());

        Teacher actualTeacher = actual.getTeacher();
        Discipline actualDiscipline = actual.getDiscipline();
        Schedule actualSchedule = actual.getSchedule();

        Assertions.assertEquals(dto.teacherId(), actualTeacher.getId());
        Assertions.assertEquals(dto.disciplineId(), actualDiscipline.getId());
        Assertions.assertEquals(dto.scheduleId(), actualSchedule.getId());

        Assertions.assertTrue(actualTeacher.getScheduleItems().contains(actual));
        Assertions.assertTrue(actualDiscipline.getScheduleItems().contains(actual));
        Assertions.assertTrue(actualSchedule.getScheduleItems().contains(actual));

        Mockito.verify(scheduleRepository, Mockito.times(1)).findById(dto.scheduleId());
        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(dto.teacherId());
        Mockito.verify(disciplineRepository, Mockito.times(1)).findById(dto.disciplineId());
        Mockito.verify(scheduleItemMapper, Mockito.times(1)).toScheduleItemFromCreateDto(dto);
        Mockito.verify(scheduleItemRepository, Mockito.times(1)).save(Mockito.any(ScheduleItem.class));
    }

    @Test
    void createScheduleItem_ifScheduleIdInDtoIsIncorrect_shouldThrowScheduleNotFoundException() {
        ScheduleItemCreateDto dto = new ScheduleItemCreateDto(null, null, null, null, null, scheduleId, null, null);

        Mockito.when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.empty());

        Assertions.assertThrows(ScheduleNotFoundException.class, () -> scheduleItemService.createScheduleItem(dto));

        Mockito.verify(scheduleRepository, Mockito.times(1)).findById(scheduleId);
    }

    @Test
    void createScheduleItem_ifStartOrFinishDateInDtoIsIncorrect_shouldThrowInvalidScheduleItemDateException() {
        ScheduleItemCreateDto dto = new ScheduleItemCreateDto(null, null, null, start, finish, scheduleId, null, null);

        Schedule schedule = new Schedule(scheduleId);
        schedule.setDate(LocalDate.of(2000, 1, 2));

        Mockito.when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));

        Assertions.assertThrows(InvalidScheduleItemDateException.class, () -> scheduleItemService.createScheduleItem(dto));

        Mockito.verify(scheduleRepository, Mockito.times(1)).findById(scheduleId);
    }

    @Test
    void createScheduleItem_ifTeacherIdInDtoIsIncorrect_shouldThrowTeacherNotFoundException() {
        ScheduleItemCreateDto dto = new ScheduleItemCreateDto(null, null, null, start, finish,
                scheduleId, teacherId, null);
        Schedule schedule = new Schedule(scheduleId);
        schedule.setDate(LocalDate.of(2000, 1, 1));

        Mockito.when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        Mockito.when(teacherRepository.findWithDisciplinesById(teacherId)).thenReturn(Optional.empty());

        Assertions.assertThrows(TeacherNotFoundException.class, () -> scheduleItemService.createScheduleItem(dto));

        Mockito.verify(scheduleRepository, Mockito.times(1)).findById(scheduleId);
        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(teacherId);
    }

    @Test
    void createScheduleItem_ifDisciplineIdInDtoIsIncorrect_shouldThrowDisciplineNotFoundException() {
        ScheduleItemCreateDto dto = new ScheduleItemCreateDto(null, null, null, start, finish,
                scheduleId, teacherId, disciplineId);

        Schedule schedule = new Schedule(scheduleId);
        schedule.setDate(LocalDate.of(2000, 1, 1));

        Mockito.when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        Mockito.when(teacherRepository.findWithDisciplinesById(teacherId)).thenReturn(Optional.of(new Teacher(teacherId)));
        Mockito.when(disciplineRepository.findById(disciplineId)).thenReturn(Optional.empty());

        Assertions.assertThrows(DisciplineNotFoundException.class, () -> scheduleItemService.createScheduleItem(dto));

        Mockito.verify(scheduleRepository, Mockito.times(1)).findById(scheduleId);
        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(teacherId);
        Mockito.verify(disciplineRepository, Mockito.times(1)).findById(disciplineId);
    }

    @Test
    void createScheduleItem_ifTeacherNotContainsDisciplineInDtoIsIncorrect_shouldThrowTeacherDisciplineMismatchException() {
        ScheduleItemCreateDto dto = new ScheduleItemCreateDto(null, null, null, start, finish,
                scheduleId, teacherId, disciplineId);

        Schedule schedule = new Schedule(scheduleId);
        schedule.setDate(LocalDate.of(2000, 1, 1));

        Mockito.when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        Mockito.when(teacherRepository.findWithDisciplinesById(teacherId)).thenReturn(Optional.of(new Teacher(teacherId)));
        Mockito.when(disciplineRepository.findById(disciplineId)).thenReturn(Optional.of(new Discipline("DN1")));

        Assertions.assertThrows(TeacherDisciplineMismatchException.class, () -> scheduleItemService.createScheduleItem(dto));

        Mockito.verify(scheduleRepository, Mockito.times(1)).findById(scheduleId);
        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(teacherId);
        Mockito.verify(disciplineRepository, Mockito.times(1)).findById(disciplineId);
    }

    @Test
    void update_ifIdAndDtoIsCorrectWithUpdateScheduleAndTeacherAndDiscipline_shouldUpdate() {
        ScheduleItemEditDto dto = new ScheduleItemEditDto(id, orderItem, audience, activityType, start, finish,
                scheduleId, teacherId, disciplineId);

        Schedule newSchedule = new Schedule(scheduleId);
        newSchedule.setDate(LocalDate.of(2000, 1, 1));

        Schedule scheduleToUpdate = new Schedule(2);
        scheduleToUpdate.setDate(LocalDate.of(2000, 1, 2));

        Teacher newTeacher = new Teacher(teacherId);

        Teacher teacherToUpdate = new Teacher(2);

        Discipline newDiscipline = new Discipline(disciplineId);

        Discipline disciplineToUpdate = new Discipline(2);

        newTeacher.addDiscipline(newDiscipline);

        ScheduleItem scheduleItemToUpdate = new ScheduleItem(id);
        scheduleItemToUpdate.setOrderItem(2);
        scheduleItemToUpdate.setAudience("A2");
        scheduleItemToUpdate.setActivityType(ActivityType.EXAM);
        scheduleItemToUpdate.setStart(LocalDateTime.of(2000, 1, 2, 0, 0));
        scheduleItemToUpdate.setFinish(LocalDateTime.of(2000, 1, 2, 1, 1));

        scheduleToUpdate.addScheduleItem(scheduleItemToUpdate);
        teacherToUpdate.addScheduleItem(scheduleItemToUpdate);
        disciplineToUpdate.addScheduleItem(scheduleItemToUpdate);

        Mockito.when(scheduleItemRepository.findById(id))
                .thenReturn(Optional.of(scheduleItemToUpdate));
        Mockito.when(scheduleRepository.findById(dto.scheduleId())).thenReturn(Optional.of(newSchedule));
        Mockito.when(teacherRepository.findWithDisciplinesById(dto.teacherId())).thenReturn(Optional.of(newTeacher));
        Mockito.when(disciplineRepository.findById(dto.disciplineId())).thenReturn(Optional.of(newDiscipline));

        ScheduleItem actual = scheduleItemService.update(id, dto);

        Assertions.assertEquals(dto.id(), actual.getId());
        Assertions.assertEquals(dto.orderItem(), actual.getOrderItem());
        Assertions.assertEquals(dto.audience(), actual.getAudience());
        Assertions.assertEquals(dto.activityType(), actual.getActivityType());
        Assertions.assertEquals(dto.start(), actual.getStart());
        Assertions.assertEquals(dto.finish(), actual.getFinish());

        Teacher actualTeacher = actual.getTeacher();
        Discipline actualDiscipline = actual.getDiscipline();
        Schedule actualSchedule = actual.getSchedule();

        Assertions.assertEquals(dto.teacherId(), actualTeacher.getId());
        Assertions.assertEquals(dto.disciplineId(), actualDiscipline.getId());
        Assertions.assertEquals(dto.scheduleId(), actualSchedule.getId());

        Assertions.assertTrue(actualTeacher.getScheduleItems().contains(actual));
        Assertions.assertTrue(actualDiscipline.getScheduleItems().contains(actual));
        Assertions.assertTrue(actualSchedule.getScheduleItems().contains(actual));

        Mockito.verify(scheduleItemRepository, Mockito.times(1)).findById(id);
        Mockito.verify(scheduleRepository, Mockito.times(1)).findById(dto.scheduleId());
        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(dto.teacherId());
        Mockito.verify(disciplineRepository, Mockito.times(1)).findById(dto.disciplineId());
        Mockito.verify(scheduleItemMapper, Mockito.times(1)).updateFromDto(dto, scheduleItemToUpdate);
    }

    @Test
    void update_ifIdAndDtoIsCorrectWithoutUpdateScheduleAndTeacherAndDiscipline_shouldUpdate() {
        ScheduleItemEditDto dto = new ScheduleItemEditDto(id, orderItem, audience, activityType, start, finish,
                scheduleId, teacherId, disciplineId);

        Schedule schedule = new Schedule(scheduleId);
        schedule.setDate(LocalDate.of(2000, 1, 1));

        Teacher teacher = new Teacher(teacherId);

        Discipline discipline = new Discipline(disciplineId);
        discipline.setName("DN1");

        teacher.addDiscipline(discipline);

        ScheduleItem scheduleItemToUpdate = new ScheduleItem(id);
        scheduleItemToUpdate.setOrderItem(2);
        scheduleItemToUpdate.setAudience("A2");
        scheduleItemToUpdate.setActivityType(ActivityType.EXAM);
        scheduleItemToUpdate.setStart(LocalDateTime.of(2000, 1, 2, 0, 0));
        scheduleItemToUpdate.setFinish(LocalDateTime.of(2000, 1, 2, 1, 1));

        schedule.addScheduleItem(scheduleItemToUpdate);
        teacher.addScheduleItem(scheduleItemToUpdate);
        discipline.addScheduleItem(scheduleItemToUpdate);

        Mockito.when(scheduleItemRepository.findById(id)).thenReturn(Optional.of(scheduleItemToUpdate));

        ScheduleItem actual = scheduleItemService.update(id, dto);

        Assertions.assertEquals(dto.id(), actual.getId());
        Assertions.assertEquals(dto.orderItem(), actual.getOrderItem());
        Assertions.assertEquals(dto.audience(), actual.getAudience());
        Assertions.assertEquals(dto.activityType(), actual.getActivityType());
        Assertions.assertEquals(dto.start(), actual.getStart());
        Assertions.assertEquals(dto.finish(), actual.getFinish());

        Teacher actualTeacher = actual.getTeacher();
        Discipline actualDiscipline = actual.getDiscipline();
        Schedule actualSchedule = actual.getSchedule();

        Assertions.assertEquals(dto.teacherId(), actualTeacher.getId());
        Assertions.assertEquals(dto.disciplineId(), actualDiscipline.getId());
        Assertions.assertEquals(dto.scheduleId(), actualSchedule.getId());

        Assertions.assertTrue(actualTeacher.getScheduleItems().contains(actual));
        Assertions.assertTrue(actualDiscipline.getScheduleItems().contains(actual));
        Assertions.assertTrue(actualSchedule.getScheduleItems().contains(actual));

        Mockito.verify(scheduleItemRepository, Mockito.times(1)).findById(id);
        Mockito.verify(scheduleItemMapper, Mockito.times(1)).updateFromDto(dto, scheduleItemToUpdate);
    }

    @Test
    void update_ifIdIncorrect_shouldThrowScheduleItemNotFoundException() {
        ScheduleItemEditDto dto = new ScheduleItemEditDto(id, null, null, null, null, null, null, null, null);

        Mockito.when(scheduleItemRepository.findById(id)).thenReturn(Optional.empty());

        Assertions.assertThrows(ScheduleItemNotFoundException.class, () -> scheduleItemService.update(id, dto));

        Mockito.verify(scheduleItemRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void update_ifScheduleIdInDtoIsIncorrect_shouldThrowScheduleNotFoundException() {
        ScheduleItemEditDto dto = new ScheduleItemEditDto(id, null, null, null, null, null,
                scheduleId, null, null);

        ScheduleItem scheduleItemToUpdate = new ScheduleItem();

        Schedule schedule = new Schedule(2);

        schedule.addScheduleItem(scheduleItemToUpdate);

        Mockito.when(scheduleItemRepository.findById(id)).thenReturn(Optional.of(scheduleItemToUpdate));
        Mockito.when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.empty());

        Assertions.assertThrows(ScheduleNotFoundException.class, () -> scheduleItemService.update(id, dto));

        Mockito.verify(scheduleItemRepository, Mockito.times(1)).findById(id);
        Mockito.verify(scheduleRepository, Mockito.times(1)).findById(scheduleId);
    }

    @Test
    void update_ifStartOrFinishDateInDtoIsIncorrect_shouldThrowInvalidScheduleItemDateException() {
        ScheduleItemEditDto dto = new ScheduleItemEditDto(id, null, null, null, start, finish,
                scheduleId, null, null);

        ScheduleItem scheduleItemToUpdate = new ScheduleItem(id);

        Schedule schedule = new Schedule(2);

        schedule.addScheduleItem(scheduleItemToUpdate);

        Schedule newSchedule = new Schedule(2);
        newSchedule.setDate(LocalDate.of(2000, 1, 2));

        Mockito.when(scheduleItemRepository.findById(id)).thenReturn(Optional.of(scheduleItemToUpdate));
        Mockito.when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(newSchedule));

        Assertions.assertThrows(InvalidScheduleItemDateException.class, () -> scheduleItemService.update(id, dto));

        Mockito.verify(scheduleItemRepository, Mockito.times(1)).findById(id);
        Mockito.verify(scheduleRepository, Mockito.times(1)).findById(scheduleId);
    }

    @Test
    void update_ifTeacherIdInDtoIsIncorrect_shouldThrowTeacherNotFoundException() {
        ScheduleItemEditDto dto = new ScheduleItemEditDto(id, null, null, null, start, finish,
                scheduleId, teacherId, null);

        ScheduleItem scheduleItemToUpdate = new ScheduleItem();

        Schedule schedule = new Schedule(scheduleId);

        Teacher teacher = new Teacher(2);

        schedule.addScheduleItem(scheduleItemToUpdate);
        teacher.addScheduleItem(scheduleItemToUpdate);

        Mockito.when(scheduleItemRepository.findById(id)).thenReturn(Optional.of(scheduleItemToUpdate));
        Mockito.when(teacherRepository.findWithDisciplinesById(teacherId)).thenReturn(Optional.empty());

        Assertions.assertThrows(TeacherNotFoundException.class, () -> scheduleItemService.update(id, dto));

        Mockito.verify(scheduleItemRepository, Mockito.times(1)).findById(id);
        Mockito.verify(teacherRepository, Mockito.times(1)).findWithDisciplinesById(teacherId);
    }

    @Test
    void update_ifDisciplineInDtoIsIncorrect_shouldThrowDisciplineNotFoundException() {
        ScheduleItemEditDto dto = new ScheduleItemEditDto(id, null, null, null, start, finish,
                scheduleId, teacherId, disciplineId);

        ScheduleItem scheduleItemToUpdate = new ScheduleItem();

        Schedule schedule = new Schedule(scheduleId);

        Teacher teacher = new Teacher(teacherId);

        Discipline discipline = new Discipline(2);

        schedule.addScheduleItem(scheduleItemToUpdate);
        teacher.addScheduleItem(scheduleItemToUpdate);
        discipline.addScheduleItem(scheduleItemToUpdate);

        Mockito.when(scheduleItemRepository.findById(id)).thenReturn(Optional.of(scheduleItemToUpdate));
        Mockito.when(disciplineRepository.findById(disciplineId)).thenReturn(Optional.empty());

        Assertions.assertThrows(DisciplineNotFoundException.class, () -> scheduleItemService.update(id, dto));

        Mockito.verify(scheduleItemRepository, Mockito.times(1)).findById(id);
        Mockito.verify(disciplineRepository, Mockito.times(1)).findById(disciplineId);
    }

    @Test
    void update_ifTeacherNotContainsDisciplineInDtoIsIncorrect_shouldThrowTeacherDisciplineMismatchException() {
        ScheduleItemEditDto dto = new ScheduleItemEditDto(id, null, null, null, start, finish,
                scheduleId, teacherId, disciplineId);

        ScheduleItem scheduleItemToUpdate = new ScheduleItem();

        Schedule schedule = new Schedule(scheduleId);

        Teacher teacher = new Teacher(teacherId);

        Discipline discipline = new Discipline(disciplineId);

        schedule.addScheduleItem(scheduleItemToUpdate);
        teacher.addScheduleItem(scheduleItemToUpdate);
        discipline.addScheduleItem(scheduleItemToUpdate);

        Mockito.when(scheduleItemRepository.findById(id)).thenReturn(Optional.of(scheduleItemToUpdate));

        Assertions.assertThrows(TeacherDisciplineMismatchException.class, () -> scheduleItemService.update(id, dto));

        Mockito.verify(scheduleItemRepository, Mockito.times(1)).findById(id);
    }

    @Test
    void findByScheduleIdAndOrderItem_ifScheduleIdAndOrderItemIsCorrect_shouldReturnScheduleItem() {
        ScheduleItem expected = new ScheduleItem(id);

        Mockito.when(scheduleItemRepository.findByScheduleIdAndOrderItem(scheduleId, orderItem)).thenReturn(Optional.of(expected));

        ScheduleItem actual = scheduleItemService.findByScheduleIdAndOrderItem(scheduleId, orderItem).orElseThrow();

        Assertions.assertEquals(expected, actual);

        Mockito.verify(scheduleItemRepository, Mockito.times(1)).findByScheduleIdAndOrderItem(scheduleId, orderItem);
    }

    @Test
    void findByScheduleIdAndOrderItem_ifScheduleIdAndOrderItemIsIncorrect_shouldReturnEmptyOptional() {
        Mockito.when(scheduleItemRepository.findByScheduleIdAndOrderItem(scheduleId, orderItem)).thenReturn(Optional.empty());

        Optional<ScheduleItem> actual = scheduleItemService.findByScheduleIdAndOrderItem(scheduleId, orderItem);

        Assertions.assertTrue(actual.isEmpty());

        Mockito.verify(scheduleItemRepository, Mockito.times(1)).findByScheduleIdAndOrderItem(scheduleId, orderItem);
    }
}
