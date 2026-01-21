package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.config.UniversityCmsConfig;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.ScheduleItemMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.*;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.ScheduleItemService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.*;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.PersonDetailsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@WebMvcTest(ScheduleItemController.class)
@Import(UniversityCmsConfig.class)
class ScheduleItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    ScheduleItemService scheduleItemService;
    @MockitoBean
    ScheduleItemMapper scheduleItemMapper;

    @MockitoBean
    PersonDetailsService personDetailsService;

    Integer id;
    ScheduleItem scheduleItem;
    ScheduleItemCreateDto scheduleItemCreateDto;
    ScheduleItemEditDto scheduleItemEditDto;

    @BeforeEach
    void setUp() {
        id = 1;
        Integer scheduleId = 1;
        Integer teacherId = 1;
        Integer disciplineId = 1;
        scheduleItem = new ScheduleItem();

        Schedule schedule = new Schedule(scheduleId);
        schedule.setDate(LocalDate.of(2000, 1, 1));
        Group group = new Group(1);
        group.setName("G1");
        group.setNumber(1);
        group.addSchedule(schedule);

        scheduleItem.setSchedule(schedule);

        Teacher teacher = new Teacher(teacherId);
        teacher.setPerson(new Person("UN1"));

        scheduleItem.setTeacher(teacher);

        Discipline discipline = new Discipline(disciplineId);
        discipline.setName("DN1");

        scheduleItem.setDiscipline(discipline);

        Integer orderItem = 1;
        ActivityType activityType = ActivityType.LECTURE;
        String audience = "A1";
        LocalDateTime start = LocalDateTime.of(2000, 1, 1, 0, 0);
        LocalDateTime finish = LocalDateTime.of(2000, 1, 1, 1, 0);

        scheduleItem.setId(id);
        scheduleItem.setOrderItem(orderItem);
        scheduleItem.setActivityType(activityType);
        scheduleItem.setAudience(audience);
        scheduleItem.setStart(start);
        scheduleItem.setFinish(finish);

        scheduleItemCreateDto = new ScheduleItemCreateDto(orderItem, audience, activityType, start, finish, scheduleId, teacherId, disciplineId);

        scheduleItemEditDto = new ScheduleItemEditDto(id, orderItem, audience, activityType, start, finish, scheduleId, teacherId, disciplineId);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /scheduleItems/1, USER",
            "GET, /scheduleItems/1, STUDENT",
            "GET, /scheduleItems/1, TEACHER",

            "POST, /scheduleItems, USER",
            "POST, /scheduleItems, STUDENT",
            "POST, /scheduleItems, TEACHER",

            "GET, /scheduleItems/1/edit, USER",
            "GET, /scheduleItems/1/edit, STUDENT",
            "GET, /scheduleItems/1/edit, TEACHER",

            "PATCH, /scheduleItems/1, USER",
            "PATCH, /scheduleItems/1, STUDENT",
            "PATCH, /scheduleItems/1, TEACHER",

            "DELETE, /scheduleItems/1, USER",
            "DELETE, /scheduleItems/1, STUDENT",
            "DELETE, /scheduleItems/1, TEACHER"
    })
    void scheduleItemEndpoints_forForbiddenAuthorities_shouldReturnForbidden(
            HttpMethod method, String url, String authority) throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority)))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /scheduleItems/1",
            "POST, /scheduleItems",
            "GET, /scheduleItems/1/edit",
            "PATCH, /scheduleItems/1",
            "DELETE, /scheduleItems/1"
    })
    void scheduleItemEndpoints_forAnonymousUser_shouldRedirectToLogin(HttpMethod method, String url) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlPattern("**/auth/login"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getScheduleItemPage_ifScheduleItemWithIdDoesExist_shouldReturnViewWithAttributes(String authority) throws Exception {
        Mockito.when(scheduleItemService.getById(Mockito.any(Integer.class))).thenReturn(scheduleItem);

        mockMvc.perform(MockMvcRequestBuilders.get("/scheduleItems/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/scheduleItem"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("scheduleItem"))
                .andExpect(MockMvcResultMatchers.model().attribute("scheduleItem", scheduleItem));

        Mockito.verify(scheduleItemService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getScheduleItemPage_ifScheduleItemWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(scheduleItemService.getById(Mockito.any(Integer.class))).thenThrow(ScheduleItemNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/scheduleItems/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performCreateScheduleItem_ifDtoIsCorrect_shouldRedirect(String authority) throws Exception {
        Mockito.when(scheduleItemService.findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class))).thenReturn(Optional.empty());
        Mockito.when(scheduleItemService.createScheduleItem(Mockito.any(ScheduleItemCreateDto.class))).thenReturn(scheduleItem);

        mockMvc.perform(TestUtils.postForm(scheduleItemCreateDto, "/scheduleItems")
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/scheduleItems/{id}", scheduleItem.getId()));

        Mockito.verify(scheduleItemService, Mockito.times(1)).findByScheduleIdAndOrderItem(Mockito.any(Integer.class),
                Mockito.any(Integer.class));
        Mockito.verify(scheduleItemService, Mockito.times(1)).createScheduleItem(Mockito.any(ScheduleItemCreateDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performCreateScheduleItem_ifDtoHasErrors_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/scheduleItems")
                        .param("orderItem", "")
                        .param("activityType", "")
                        .param("audience", "")
                        .param("start", "")
                        .param("finish", "")
                        .param("scheduleId", "")
                        .param("teacherId", "")
                        .param("disciplineId", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemCreateDto", "orderItem",
                        "activityType", "audience", "start", "finish", "scheduleId", "teacherId", "disciplineId"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performCreateScheduleItem_ifStartDateIsAfterFinishDateInDto_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/scheduleItems")
                        .param("orderItem", scheduleItemCreateDto.orderItem().toString())
                        .param("activityType", scheduleItemCreateDto.activityType().toString())
                        .param("audience", scheduleItemCreateDto.audience())
                        .param("start", scheduleItemCreateDto.finish().toString())
                        .param("finish", scheduleItemCreateDto.start().toString())
                        .param("scheduleId", scheduleItemCreateDto.scheduleId().toString())
                        .param("teacherId", scheduleItemCreateDto.teacherId().toString())
                        .param("disciplineId", scheduleItemCreateDto.disciplineId().toString())
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemCreateDto", "start"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performCreateScheduleItem_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleItemService.findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.of(new ScheduleItem(0)));

        mockMvc.perform(TestUtils.postForm(scheduleItemCreateDto, "/scheduleItems")
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemCreateDto", "scheduleId"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).findByScheduleIdAndOrderItem(Mockito.any(Integer.class),
                Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performCreateScheduleItem_ifScheduleWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleItemService.findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.empty());
        Mockito.when(scheduleItemService.createScheduleItem(Mockito.any(ScheduleItemCreateDto.class)))
                .thenThrow(new ScheduleNotFoundException(scheduleItemCreateDto.scheduleId()));

        mockMvc.perform(TestUtils.postForm(scheduleItemCreateDto, "/scheduleItems")
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemCreateDto", "scheduleId"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).findByScheduleIdAndOrderItem(Mockito.any(Integer.class),
                Mockito.any(Integer.class));
        Mockito.verify(scheduleItemService, Mockito.times(1)).createScheduleItem(Mockito.any(ScheduleItemCreateDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performCreateScheduleItem_ifTeacherWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleItemService.findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.empty());
        Mockito.when(scheduleItemService.createScheduleItem(Mockito.any(ScheduleItemCreateDto.class)))
                .thenThrow(new TeacherNotFoundException(scheduleItemCreateDto.teacherId()));

        mockMvc.perform(TestUtils.postForm(scheduleItemCreateDto, "/scheduleItems")
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemCreateDto", "teacherId"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).findByScheduleIdAndOrderItem(Mockito.any(Integer.class),
                Mockito.any(Integer.class));
        Mockito.verify(scheduleItemService, Mockito.times(1)).createScheduleItem(Mockito.any(ScheduleItemCreateDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performCreateScheduleItem_ifDisciplineWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleItemService.findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.empty());
        Mockito.when(scheduleItemService.createScheduleItem(Mockito.any(ScheduleItemCreateDto.class)))
                .thenThrow(new DisciplineNotFoundException(scheduleItemCreateDto.disciplineId()));

        mockMvc.perform(TestUtils.postForm(scheduleItemCreateDto, "/scheduleItems")
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemCreateDto", "disciplineId"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).findByScheduleIdAndOrderItem(Mockito.any(Integer.class),
                Mockito.any(Integer.class));
        Mockito.verify(scheduleItemService, Mockito.times(1)).createScheduleItem(Mockito.any(ScheduleItemCreateDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performCreateScheduleItem_ifStartOrFinishDateDifferentFromDateInSchedule_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleItemService.findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.empty());
        Mockito.when(scheduleItemService.createScheduleItem(Mockito.any(ScheduleItemCreateDto.class)))
                .thenThrow(new InvalidScheduleItemDateException("Start and finish times must be on the same day as the schedule date"));

        mockMvc.perform(TestUtils.postForm(scheduleItemCreateDto, "/scheduleItems")
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemCreateDto", "start"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).findByScheduleIdAndOrderItem(Mockito.any(Integer.class),
                Mockito.any(Integer.class));
        Mockito.verify(scheduleItemService, Mockito.times(1)).createScheduleItem(Mockito.any(ScheduleItemCreateDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performCreateScheduleItem_ifTeacherNotContainsDisciplineFromDto_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleItemService.findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.empty());
        Mockito.when(scheduleItemService.createScheduleItem(Mockito.any(ScheduleItemCreateDto.class)))
                .thenThrow(new TeacherDisciplineMismatchException("The teacher is not qualified to teach the discipline"));

        mockMvc.perform(TestUtils.postForm(scheduleItemCreateDto, "/scheduleItems")
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemCreateDto", "teacherId"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).findByScheduleIdAndOrderItem(Mockito.any(Integer.class),
                Mockito.any(Integer.class));
        Mockito.verify(scheduleItemService, Mockito.times(1)).createScheduleItem(Mockito.any(ScheduleItemCreateDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getScheduleItemEditPage_ifScheduleItemWithIdDoesExist_shouldReturnViewWithAttributes(String authority) throws Exception {
        Mockito.when(scheduleItemService.getById(Mockito.any(Integer.class))).thenReturn(scheduleItem);
        Mockito.when(scheduleItemMapper.toScheduleItemEditDto(Mockito.any(ScheduleItem.class))).thenReturn(scheduleItemEditDto);

        mockMvc.perform(MockMvcRequestBuilders.get("/scheduleItems/{id}/edit", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("scheduleItemEditDto"))
                .andExpect(MockMvcResultMatchers.model().attribute("scheduleItemEditDto", scheduleItemEditDto));

        Mockito.verify(scheduleItemService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(scheduleItemMapper, Mockito.times(1)).toScheduleItemEditDto(Mockito.any(ScheduleItem.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getScheduleItemEditPage_ifScheduleItemWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(scheduleItemService.getById(Mockito.any(Integer.class))).thenThrow(ScheduleItemNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/scheduleItems/{id}/edit", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performEditScheduleItem_ifDtoIsCorrect_shouldRedirect(String authority) throws Exception {
        Mockito.when(scheduleItemService.findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.empty());
        Mockito.when(scheduleItemService.update(Mockito.any(Integer.class), Mockito.any(ScheduleItemEditDto.class))).thenReturn(scheduleItem);

        mockMvc.perform(TestUtils.patchForm(scheduleItemEditDto, "/scheduleItems/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/scheduleItems/{id}", scheduleItem.getId()));

        Mockito.verify(scheduleItemService, Mockito.times(1)).findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class));
        Mockito.verify(scheduleItemService, Mockito.times(1)).update(Mockito.any(Integer.class), Mockito.any(ScheduleItemEditDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performEditScheduleItem_ifDtoHasErrors_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.patch("/scheduleItems/{id}", id)
                        .param("orderItem", "")
                        .param("activityType", "")
                        .param("audience", "")
                        .param("start", "")
                        .param("finish", "")
                        .param("scheduleId", "")
                        .param("teacherId", "")
                        .param("disciplineId", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemEditDto", "orderItem",
                        "activityType", "audience", "start", "finish", "scheduleId", "teacherId", "disciplineId"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performEditScheduleItem_ifStartDateIsAfterFinishDateInDto_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.patch("/scheduleItems/{id}", id)
                        .param("orderItem", scheduleItemEditDto.orderItem().toString())
                        .param("activityType", scheduleItemEditDto.activityType().toString())
                        .param("audience", scheduleItemEditDto.audience())
                        .param("start", scheduleItemEditDto.finish().toString())
                        .param("finish", scheduleItemEditDto.start().toString())
                        .param("scheduleId", scheduleItemEditDto.scheduleId().toString())
                        .param("teacherId", scheduleItemEditDto.teacherId().toString())
                        .param("disciplineId", scheduleItemEditDto.disciplineId().toString())
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemEditDto", "start"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performEditScheduleItem_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleItemService.findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.of(new ScheduleItem(0)));

        mockMvc.perform(TestUtils.patchForm(scheduleItemEditDto, "/scheduleItems/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemEditDto", "scheduleId"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).findByScheduleIdAndOrderItem(Mockito.any(Integer.class),
                Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performEditScheduleItem_ifScheduleWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleItemService.findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.empty());
        Mockito.when(scheduleItemService.update(Mockito.any(Integer.class), Mockito.any(ScheduleItemEditDto.class)))
                .thenThrow(new ScheduleNotFoundException(scheduleItemEditDto.scheduleId()));

        mockMvc.perform(TestUtils.patchForm(scheduleItemEditDto, "/scheduleItems/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemEditDto", "scheduleId"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).findByScheduleIdAndOrderItem(Mockito.any(Integer.class),
                Mockito.any(Integer.class));
        Mockito.verify(scheduleItemService, Mockito.times(1)).update(Mockito.any(Integer.class), Mockito.any(ScheduleItemEditDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performEditScheduleItem_ifTeacherWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleItemService.findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.empty());
        Mockito.when(scheduleItemService.update(Mockito.any(Integer.class), Mockito.any(ScheduleItemEditDto.class)))
                .thenThrow(new TeacherNotFoundException(scheduleItemEditDto.teacherId()));

        mockMvc.perform(TestUtils.patchForm(scheduleItemEditDto, "/scheduleItems/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemEditDto", "teacherId"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).findByScheduleIdAndOrderItem(Mockito.any(Integer.class),
                Mockito.any(Integer.class));
        Mockito.verify(scheduleItemService, Mockito.times(1)).update(Mockito.any(Integer.class), Mockito.any(ScheduleItemEditDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performEditScheduleItem_ifDisciplineWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleItemService.findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.empty());
        Mockito.when(scheduleItemService.update(Mockito.any(Integer.class), Mockito.any(ScheduleItemEditDto.class)))
                .thenThrow(new DisciplineNotFoundException(scheduleItemEditDto.disciplineId()));

        mockMvc.perform(TestUtils.patchForm(scheduleItemEditDto, "/scheduleItems/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemEditDto", "disciplineId"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).findByScheduleIdAndOrderItem(Mockito.any(Integer.class),
                Mockito.any(Integer.class));
        Mockito.verify(scheduleItemService, Mockito.times(1)).update(Mockito.any(Integer.class), Mockito.any(ScheduleItemEditDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performEditScheduleItem_ifStartOrFinishDateDifferentFromDateInSchedule_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleItemService.findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.empty());
        Mockito.when(scheduleItemService.update(Mockito.any(Integer.class), Mockito.any(ScheduleItemEditDto.class)))
                .thenThrow(new InvalidScheduleItemDateException("Start and finish times must be on the same day as the schedule date"));

        mockMvc.perform(TestUtils.patchForm(scheduleItemEditDto, "/scheduleItems/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemEditDto", "start"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).findByScheduleIdAndOrderItem(Mockito.any(Integer.class),
                Mockito.any(Integer.class));
        Mockito.verify(scheduleItemService, Mockito.times(1)).update(Mockito.any(Integer.class), Mockito.any(ScheduleItemEditDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performEditScheduleItem_ifTeacherNotContainsDisciplineFromDto_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleItemService.findByScheduleIdAndOrderItem(Mockito.any(Integer.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.empty());
        Mockito.when(scheduleItemService.update(Mockito.any(Integer.class), Mockito.any(ScheduleItemEditDto.class)))
                .thenThrow(new TeacherDisciplineMismatchException("The teacher is not qualified to teach the discipline"));

        mockMvc.perform(TestUtils.patchForm(scheduleItemEditDto, "/scheduleItems/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleItemEditDto", "teacherId"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).findByScheduleIdAndOrderItem(Mockito.any(Integer.class),
                Mockito.any(Integer.class));
        Mockito.verify(scheduleItemService, Mockito.times(1)).update(Mockito.any(Integer.class), Mockito.any(ScheduleItemEditDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performDeleteScheduleItem_ifAdminOrStuff_shouldRedirect(String authority) throws Exception {
        Mockito.doNothing().when(scheduleItemService).deleteById(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/scheduleItems/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/schedules"));

        Mockito.verify(scheduleItemService, Mockito.times(1)).deleteById(id);
    }
}
