package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.config.UniversityCmsConfig;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.ScheduleMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.*;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.Authority;
import com.foxminded.foxstudent108237.university_cms.domain.services.PaginationService;
import com.foxminded.foxstudent108237.university_cms.domain.services.ScheduleService;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentGroupMembershipService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.GroupNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.ScheduleNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.StudentNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.PersonDetailsService;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.SecurityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@WebMvcTest(ScheduleController.class)
@Import({UniversityCmsConfig.class, SecurityService.class})
class ScheduleControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    ScheduleService scheduleService;
    @MockitoBean
    ScheduleMapper scheduleMapper;
    @MockitoBean
    PaginationService<ScheduleItem> scheduleItemPaginationService;
    @MockitoSpyBean
    SecurityService securityService;
    @MockitoBean
    StudentGroupMembershipService membershipService;

    @MockitoBean
    PersonDetailsService personDetailsService;

    private Integer id;
    private Schedule schedule;
    private ScheduleCreateDto scheduleCreateDto;
    private ScheduleEditDto scheduleEditDto;
    private Person person;

    @BeforeEach
    void setUp() {
        id = 1;
        LocalDate date = LocalDate.now();
        Integer groupId = 1;

        Group group = new Group();
        group.setId(groupId);
        group.setName("Test");
        group.setNumber(1);
        group.setGroupType(GroupType.MAIN);

        schedule = new Schedule();
        schedule.setId(1);
        schedule.setDate(date);
        group.addSchedule(schedule);

        scheduleCreateDto = new ScheduleCreateDto(date, groupId);
        scheduleEditDto = new ScheduleEditDto(id, date, groupId);

        person = new Person(1);
        person.addAuthority(Authority.USER);
        person.addAuthority(Authority.STUDENT);

        Student student = new Student(1);
        person.setStudent(student);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /schedules, USER",
            "GET, /schedules, STUDENT",
            "GET, /schedules, TEACHER",

            "GET, /schedules/1, USER",

            "POST, /schedules, USER",
            "POST, /schedules, STUDENT",
            "POST, /schedules, TEACHER",

            "GET, /schedules/1/edit, USER",
            "GET, /schedules/1/edit, STUDENT",
            "GET, /schedules/1/edit, TEACHER",

            "PATCH, /schedules/1, USER",
            "PATCH, /schedules/1, STUDENT",
            "PATCH, /schedules/1, TEACHER",

            "DELETE, /schedules/1, USER",
            "DELETE, /schedules/1, STUDENT",
            "DELETE, /schedules/1, TEACHER",

            "GET, /schedules/1/scheduleItems, USER",

            "GET, /schedules/1/new, USER",
            "GET, /schedules/1/new, STUDENT",
            "GET, /schedules/1/new, TEACHER",
    })
    void scheduleEndpoints_forForbiddenAuthorities_shouldReturnForbidden(
            HttpMethod method, String url, String authority) throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority)))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /schedules",
            "GET, /schedules/1",
            "POST, /schedules",
            "GET, /schedules/1/edit",
            "PATCH, /schedules/1",
            "DELETE, /schedules/1",
            "GET, /schedules/1/scheduleItems",
            "GET, /schedules/1/new",
    })
    void scheduleEndpoints_forAnonymousUser_shouldRedirectToLogin(HttpMethod method, String url) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlPattern("**/auth/login"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getSchedulesPage_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        Page<Schedule> schedulePage = new PageImpl<>(List.of(schedule));

        Mockito.when(scheduleService.findAll(Mockito.any(), Mockito.any())).thenReturn(schedulePage);

        mockMvc.perform(MockMvcRequestBuilders.get("/schedules")
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/schedules/all"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("schedules", "paginationContainer"));

        Mockito.verify(scheduleService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "TEACHER"})
    void getSchedulePage_ifAdminOrStuffOrTeacher_shouldReturnViewWithAttributes(String authority) throws Exception {
        Mockito.when(scheduleService.getById(Mockito.any(Integer.class))).thenReturn(schedule);

        mockMvc.perform(MockMvcRequestBuilders.get("/schedules/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/schedules/schedule"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("schedule"))
                .andExpect(MockMvcResultMatchers.model().attribute("schedule", schedule));

        Mockito.verify(scheduleService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    void getSchedulePage_ifScheduleWithIdDoesExistAndUserHasAccessToSchedule_shouldReturnAccessDeniedPage() throws Exception {
        Mockito.when(scheduleService.getById(Mockito.any(Integer.class))).thenReturn(schedule);
        Mockito.when(membershipService.isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class))).thenReturn(true);

        mockMvc.perform(MockMvcRequestBuilders.get("/schedules/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/schedules/schedule"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("schedule"))
                .andExpect(MockMvcResultMatchers.model().attribute("schedule", schedule));

        Mockito.verify(scheduleService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(membershipService, Mockito.times(1)).isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class));
    }

    @Test
    void getSchedulePage_ifScheduleWithIdDoesExistAndUserNoHasAccessToSchedule_shouldReturnAccessDeniedPage() throws Exception {
        Mockito.when(scheduleService.getById(Mockito.any(Integer.class))).thenReturn(schedule);
        Mockito.when(membershipService.isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class))).thenReturn(false);

        mockMvc.perform(MockMvcRequestBuilders.get("/schedules/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        Mockito.verify(scheduleService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(membershipService, Mockito.times(1)).isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "TEACHER", "STUDENT"})
    void getSchedulePage_ifScheduleWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(scheduleService.getById(Mockito.any(Integer.class))).thenThrow(ScheduleNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/schedules/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(scheduleService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getScheduleCreatePage_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/schedules/new")
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/schedules/new"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("scheduleCreateDto"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performCreateSchedule_ifDtoIsCorrect_shouldRedirect(String authority) throws Exception {
        Mockito.when(scheduleService.findByDateAndGroup(Mockito.any(LocalDate.class), Mockito.any(Integer.class))).thenReturn(Optional.empty());
        Mockito.when(scheduleService.createSchedule(Mockito.any(ScheduleCreateDto.class))).thenReturn(schedule);

        mockMvc.perform(TestUtils.postForm(scheduleCreateDto, "/schedules")
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/schedules"));

        Mockito.verify(scheduleService, Mockito.times(1)).findByDateAndGroup(Mockito.any(LocalDate.class), Mockito.any(Integer.class));
        Mockito.verify(scheduleService, Mockito.times(1)).createSchedule(Mockito.any(ScheduleCreateDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performCreateSchedule_ifDtoHasErrors_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/schedules")
                        .param("date", "")
                        .param("groupId", "")
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority))))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/schedules/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleCreateDto", "date", "groupId"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performCreateSchedule_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleService.findByDateAndGroup(Mockito.any(LocalDate.class), Mockito.any(Integer.class))).thenReturn(Optional.of(new Schedule(0)));

        mockMvc.perform(TestUtils.postForm(scheduleCreateDto, "/schedules")
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/schedules/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleCreateDto", "groupId"));

        Mockito.verify(scheduleService, Mockito.times(1)).findByDateAndGroup(Mockito.any(LocalDate.class), Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performCreateSchedule_ifGroupWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleService.findByDateAndGroup(Mockito.any(LocalDate.class), Mockito.any(Integer.class))).thenReturn(Optional.empty());
        Mockito.when(scheduleService.createSchedule(Mockito.any(ScheduleCreateDto.class))).thenThrow(new GroupNotFoundException(scheduleCreateDto.groupId()));

        mockMvc.perform(TestUtils.postForm(scheduleCreateDto, "/schedules")
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/schedules/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleCreateDto", "groupId"));

        Mockito.verify(scheduleService, Mockito.times(1)).findByDateAndGroup(Mockito.any(LocalDate.class), Mockito.any(Integer.class));
        Mockito.verify(scheduleService, Mockito.times(1)).createSchedule(Mockito.any(ScheduleCreateDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getScheduleEditPage_ifScheduleWithIdDoesExist_shouldReturnViewWithAttributes(String authority) throws Exception {
        Mockito.when(scheduleService.getById(Mockito.any(Integer.class))).thenReturn(schedule);
        Mockito.when(scheduleMapper.toScheduleEditDto(Mockito.any(Schedule.class))).thenReturn(scheduleEditDto);

        mockMvc.perform(MockMvcRequestBuilders.get("/schedules/{id}/edit", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/schedules/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("scheduleEditDto"))
                .andExpect(MockMvcResultMatchers.model().attribute("scheduleEditDto", scheduleEditDto));

        Mockito.verify(scheduleService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(scheduleMapper, Mockito.times(1)).toScheduleEditDto(Mockito.any(Schedule.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getScheduleEditPage_ifScheduleWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(scheduleService.getById(Mockito.any(Integer.class))).thenThrow(StudentNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/schedules/{id}/edit", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(scheduleService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performEditSchedule_ifDtoIsCorrect_shouldRedirect(String authority) throws Exception {
        Mockito.when(scheduleService.findByDateAndGroup(Mockito.any(LocalDate.class), Mockito.any(Integer.class))).thenReturn(Optional.empty());
        Mockito.when(scheduleService.update(Mockito.any(Integer.class), Mockito.any(ScheduleEditDto.class))).thenReturn(schedule);

        mockMvc.perform(TestUtils.patchForm(scheduleEditDto, "/schedules/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/schedules/{id}", id));

        Mockito.verify(scheduleService, Mockito.times(1)).findByDateAndGroup(Mockito.any(LocalDate.class), Mockito.any(Integer.class));
        Mockito.verify(scheduleService, Mockito.times(1)).update(Mockito.any(Integer.class), Mockito.any(ScheduleEditDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performEditSchedule_ifDtoHasErrors_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.patch("/schedules/{id}", id)
                        .param("id", "")
                        .param("date", "")
                        .param("groupId", "")
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority))))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/schedules/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleEditDto", "date", "groupId"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performEditSchedule_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleService.findByDateAndGroup(Mockito.any(LocalDate.class), Mockito.any(Integer.class))).thenReturn(Optional.of(new Schedule(0)));

        mockMvc.perform(TestUtils.patchForm(scheduleEditDto, "/schedules/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/schedules/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleEditDto", "groupId"));

        Mockito.verify(scheduleService, Mockito.times(1)).findByDateAndGroup(Mockito.any(LocalDate.class), Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performEditSchedule_ifGroupWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes(String authority) throws Exception {
        Mockito.when(scheduleService.findByDateAndGroup(Mockito.any(LocalDate.class), Mockito.any(Integer.class))).thenReturn(Optional.empty());
        Mockito.when(scheduleService.update(Mockito.any(Integer.class), Mockito.any(ScheduleEditDto.class))).thenThrow(new GroupNotFoundException(scheduleEditDto.groupId()));

        mockMvc.perform(TestUtils.patchForm(scheduleEditDto, "/schedules/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/schedules/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("scheduleEditDto", "groupId"));

        Mockito.verify(scheduleService, Mockito.times(1)).findByDateAndGroup(Mockito.any(LocalDate.class), Mockito.any(Integer.class));
        Mockito.verify(scheduleService, Mockito.times(1)).update(Mockito.any(Integer.class), Mockito.any(ScheduleEditDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void performDeleteSchedule_ifAdminOrStuff_shouldRedirect(String authority) throws Exception {
        Mockito.doNothing().when(scheduleService).deleteById(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/schedules/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority))))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/schedules"));

        Mockito.verify(scheduleService, Mockito.times(1)).deleteById(id);
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "TEACHER"})
    void getSchedulePageWithScheduleItems_ifAdminOrStuffOrTeacher_shouldReturnViewWithAttributes(String authority) throws Exception {
        ScheduleItem scheduleItem = new ScheduleItem();
        scheduleItem.setId(1);
        scheduleItem.setOrderItem(1);
        scheduleItem.setAudience("A1");
        scheduleItem.setActivityType(ActivityType.LECTURE);
        scheduleItem.setStart(LocalDateTime.of(2000, 1, 1, 0, 0));
        scheduleItem.setFinish(LocalDateTime.of(2000, 1, 1, 1, 0));
        schedule.addScheduleItem(scheduleItem);
        Page<ScheduleItem> scheduleItemPage = new PageImpl<>(List.of(scheduleItem));

        Mockito.when(scheduleService.getById(Mockito.any(Integer.class))).thenReturn(schedule);
        Mockito.when(scheduleItemPaginationService.findAll(Mockito.any(), Mockito.any())).thenReturn(scheduleItemPage);

        mockMvc.perform(MockMvcRequestBuilders.get("/schedules/{id}/scheduleItems", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/schedules/scheduleWithScheduleItems"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("schedule", "scheduleItems", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("schedule", schedule));

        Mockito.verify(scheduleService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(scheduleItemPaginationService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @Test
    void getSchedulePageWithScheduleItems_ifScheduleWithIdDoesExistAndUserHasNoAccessToSchedule_shouldReturnViewWithAttributes() throws Exception {
        ScheduleItem scheduleItem = new ScheduleItem();
        scheduleItem.setId(1);
        scheduleItem.setOrderItem(1);
        scheduleItem.setAudience("A1");
        scheduleItem.setActivityType(ActivityType.LECTURE);
        scheduleItem.setStart(LocalDateTime.of(2000, 1, 1, 0, 0));
        scheduleItem.setFinish(LocalDateTime.of(2000, 1, 1, 1, 0));
        schedule.addScheduleItem(scheduleItem);
        Page<ScheduleItem> scheduleItemPage = new PageImpl<>(List.of(scheduleItem));

        Mockito.when(scheduleService.getById(Mockito.any(Integer.class))).thenReturn(schedule);
        Mockito.when(membershipService.isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class))).thenReturn(true);
        Mockito.when(scheduleItemPaginationService.findAll(Mockito.any(), Mockito.any())).thenReturn(scheduleItemPage);

        mockMvc.perform(MockMvcRequestBuilders.get("/schedules/{id}/scheduleItems", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/schedules/scheduleWithScheduleItems"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("schedule", "scheduleItems", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("schedule", schedule));

        Mockito.verify(scheduleService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(membershipService, Mockito.times(1)).isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class));
        Mockito.verify(scheduleItemPaginationService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @Test
    void getSchedulePageWithScheduleItems_ifScheduleWithIdDoesExistAndUserHasAccessToSchedule_shouldReturnAccessDeniedPage() throws Exception {
        Mockito.when(scheduleService.getById(Mockito.any(Integer.class))).thenReturn(schedule);
        Mockito.when(membershipService.isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class))).thenReturn(false);

        mockMvc.perform(MockMvcRequestBuilders.get("/schedules/{id}/scheduleItems", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        Mockito.verify(scheduleService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(membershipService, Mockito.times(1)).isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "TEACHER", "STUDENT"})
    void getSchedulePageWithScheduleItems_ifScheduleWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(scheduleService.getById(Mockito.any(Integer.class))).thenThrow(ScheduleNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/schedules/{id}/scheduleItems", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(scheduleService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getScheduleItemCreatePage_ifScheduleWithIdDoesExist_shouldReturnViewWithAttributes(String authority) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/schedules/{id}/new", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/scheduleItems/new"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("scheduleItemCreateDto"));
    }
}
