package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.config.UniversityCmsConfig;
import com.foxminded.foxstudent108237.university_cms.domain.models.*;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher.TeacherCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher.TeacherDisciplineDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.Authority;
import com.foxminded.foxstudent108237.university_cms.domain.services.PaginationService;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentGroupMembershipService;
import com.foxminded.foxstudent108237.university_cms.domain.services.TeacherService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.DisciplineNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.PersonNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.TeacherNotFoundException;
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
import org.springframework.security.test.context.support.WithMockUser;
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

@WebMvcTest(TeacherController.class)
@Import({UniversityCmsConfig.class, SecurityService.class})
class TeacherControllerTest {


    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    TeacherService teacherService;
    @MockitoBean
    PaginationService<Discipline> disciplinePaginationService;
    @MockitoBean
    PaginationService<ScheduleItem> scheduleItemPaginationService;
    @MockitoSpyBean
    SecurityService securityService;
    @MockitoBean
    StudentGroupMembershipService membershipService;
    @MockitoBean
    PersonDetailsService personDetailsService;

    private Integer id;
    private Teacher teacher;
    private TeacherDisciplineDto teacherDisciplineDto;
    private TeacherCreateDto teacherCreateDto;
    private Person person;


    @BeforeEach
    void setUp() {
        id = 1;
        String username = "TestUsername";

        person = new Person();
        person.setId(id);
        person.setFirstName("TestFirstName");
        person.setLastName("TestLastName");
        person.setUsername(username);
        person.setEmail("TestEmail@mail.com");
        person.setPassword("TestPassword");
        person.setAge(20);

        teacher = new Teacher(id);
        teacher.setPerson(person);

        teacherCreateDto = new TeacherCreateDto(username);

        teacherDisciplineDto = new TeacherDisciplineDto(id, 1);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /teachers, USER",
            "GET, /teachers, STUDENT",
            "GET, /teachers, TEACHER",

            "GET, /teachers/1, USER",
            "GET, /teachers/1, STUDENT",

            "POST, /teachers, USER",
            "POST, /teachers, STUDENT",
            "POST, /teachers, TEACHER",
            "POST, /teachers, STUFF",

            "DELETE, /teachers/1, USER",
            "DELETE, /teachers/1, STUDENT",
            "DELETE, /teachers/1, TEACHER",
            "DELETE, /teachers/1, STUFF",

            "GET, /teachers/1/add-discipline, USER",
            "GET, /teachers/1/add-discipline, STUDENT",
            "GET, /teachers/1/add-discipline, TEACHER",
            "GET, /teachers/1/add-discipline, STUFF",

            "POST, /teachers/add-discipline, USER",
            "POST, /teachers/add-discipline, STUDENT",
            "POST, /teachers/add-discipline, TEACHER",
            "POST, /teachers/add-discipline, STUFF",

            "GET, /teachers/1/remove-discipline, USER",
            "GET, /teachers/1/remove-discipline, STUDENT",
            "GET, /teachers/1/remove-discipline, TEACHER",
            "GET, /teachers/1/remove-discipline, STUFF",

            "POST, /teachers/remove-discipline, USER",
            "POST, /teachers/remove-discipline, STUDENT",
            "POST, /teachers/remove-discipline, TEACHER",
            "POST, /teachers/remove-discipline, STUFF",

            "GET, /teachers/1/disciplines, USER",
            "GET, /teachers/1/disciplines, STUDENT",

            "GET, /teachers/1/schedules, USER",
            "GET, /teachers/1/schedules, STUDENT"
    })
    void studentEndpoints_forForbiddenAuthorities_shouldReturnForbidden(
            HttpMethod method, String url, String authority) throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority)))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /teachers",
            "GET, /teachers/1",
            "POST, /teachers",
            "DELETE, /teachers/1",
            "GET, /teachers/1/add-discipline",
            "POST, /teachers/add-discipline",
            "GET, /teachers/1/remove-discipline",
            "POST, /teachers/remove-discipline",
            "GET, /teachers/1/disciplines",
            "GET, /teachers/1/schedules"
    })
    void studentEndpoints_forAnonymousUser_shouldRedirectToLogin(HttpMethod method, String url) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlPattern("**/auth/login"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getTeachersPage_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        Page<Teacher> teacherPage = new PageImpl<>(List.of(teacher));

        Mockito.when(teacherService.findAll(Mockito.any(), Mockito.any())).thenReturn(teacherPage);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers")
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/all"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("teachers", "paginationContainer"));

        Mockito.verify(teacherService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getTeacherPage_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        Mockito.when(teacherService.getById(Mockito.any(Integer.class))).thenReturn(teacher);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/teacher"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("teacher"))
                .andExpect(MockMvcResultMatchers.model().attribute("teacher", teacher));

        Mockito.verify(teacherService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    void getTeacherPage_ifTeacherWithIdDoesExistAndIfUserIsOwner_shouldReturnAccessDeniedPage() throws Exception {
        Mockito.when(teacherService.getById(Mockito.any(Integer.class))).thenReturn(teacher);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.TEACHER))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/teacher"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("teacher"))
                .andExpect(MockMvcResultMatchers.model().attribute("teacher", teacher));

        Mockito.verify(teacherService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    void getTeacherPage_ifTeacherWithIdDoesExistAndIfUserIsNotOwner_shouldReturnAccessDeniedPage() throws Exception {
        teacher.setPerson(new Person(2));
        Mockito.when(teacherService.getById(Mockito.any(Integer.class))).thenReturn(teacher);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.TEACHER))))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        Mockito.verify(teacherService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "TEACHER"})
    void getTeacherPage_ifTeacherWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(teacherService.getById(Mockito.any(Integer.class))).thenThrow(TeacherNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(teacherService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getTeacherCreatePage_ifAdmin_shouldReturnViewWithAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/new"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/new"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("teacherCreateDto"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateTeacher_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(teacherService.findByPersonUsername(Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(teacherService.createTeacher(Mockito.any(TeacherCreateDto.class))).thenReturn(teacher);

        mockMvc.perform(TestUtils.postForm(teacherCreateDto, "/teachers"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/teachers"));

        Mockito.verify(teacherService, Mockito.times(1)).findByPersonUsername(Mockito.any(String.class));
        Mockito.verify(teacherService, Mockito.times(1)).createTeacher(Mockito.any(TeacherCreateDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateTeacher_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/teachers")
                        .param("username", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("teacherCreateDto", "username"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateTeacher_ifPersonWithUsernameFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(teacherService.findByPersonUsername(Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(teacherService.createTeacher(Mockito.any(TeacherCreateDto.class))).thenThrow(new PersonNotFoundException(teacherCreateDto.username()));

        mockMvc.perform(TestUtils.postForm(teacherCreateDto, "/teachers"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("teacherCreateDto", "username"));

        Mockito.verify(teacherService, Mockito.times(1)).findByPersonUsername(Mockito.any(String.class));
        Mockito.verify(teacherService, Mockito.times(1)).createTeacher(Mockito.any(TeacherCreateDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateTeacher_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(teacherService.findByPersonUsername(Mockito.any(String.class))).thenReturn(Optional.of(new Teacher(0)));

        mockMvc.perform(TestUtils.postForm(teacherCreateDto, "/teachers"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("teacherCreateDto", "username"));

        Mockito.verify(teacherService, Mockito.times(1)).findByPersonUsername(Mockito.any(String.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performDeleteTeacher_ifAdmin_shouldRedirect() throws Exception {
        Mockito.doNothing().when(teacherService).deleteById(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/teachers/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/teachers"));

        Mockito.verify(teacherService, Mockito.times(1)).deleteById(id);
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getTeacherPageWithDisciplines_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        Discipline discipline = new Discipline("DN1");

        Page<Discipline> disciplinePage = new PageImpl<>(List.of(discipline));

        Mockito.when(teacherService.getById(Mockito.any(Integer.class))).thenReturn(teacher);
        Mockito.when(disciplinePaginationService.findAll(Mockito.any(), Mockito.any())).thenReturn(disciplinePage);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/{id}/disciplines", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/teacherWithDisciplines"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("teacher", "disciplines", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("teacher", teacher));

        Mockito.verify(teacherService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(disciplinePaginationService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @Test
    void getTeacherPageWithDisciplines_ifTeacherWithIdDoesExistAndIfUserIsOwner_shouldReturnAccessDeniedPage() throws Exception {
        Discipline discipline = new Discipline("DN1");

        Page<Discipline> disciplinePage = new PageImpl<>(List.of(discipline));

        Mockito.when(teacherService.getById(Mockito.any(Integer.class))).thenReturn(teacher);
        Mockito.when(disciplinePaginationService.findAll(Mockito.any(), Mockito.any())).thenReturn(disciplinePage);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/{id}/disciplines", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.TEACHER))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/teacherWithDisciplines"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("teacher", "disciplines", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("teacher", teacher));

        Mockito.verify(teacherService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(disciplinePaginationService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @Test
    void getTeacherPageWithDisciplines_ifTeacherWithIdDoesExistAndIfUserIsNotOwner_shouldReturnAccessDeniedPage() throws Exception {
        teacher.setPerson(new Person(2));
        Mockito.when(teacherService.getById(Mockito.any(Integer.class))).thenReturn(teacher);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/{id}/disciplines", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.TEACHER))))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        Mockito.verify(teacherService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "TEACHER"})
    void getTeacherPageWithDisciplines_ifTeacherWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(teacherService.getById(Mockito.any(Integer.class))).thenThrow(TeacherNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/{id}/disciplines", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(teacherService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getAddingDisciplinePage_ifAdmin_shouldReturnViewWithAttributes() throws Exception {
        teacherDisciplineDto = new TeacherDisciplineDto(id, null);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/{id}/add-discipline", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/addDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("teacherDisciplineDto"))
                .andExpect(MockMvcResultMatchers.model().attribute("teacherDisciplineDto", teacherDisciplineDto));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performAddDiscipline_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(teacherService.addDiscipline(Mockito.any(TeacherDisciplineDto.class))).thenReturn(teacher);

        mockMvc.perform(TestUtils.postForm(teacherDisciplineDto, "/teachers/add-discipline"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/teachers/{id}", teacherDisciplineDto.teacherId()));

        Mockito.verify(teacherService, Mockito.times(1)).addDiscipline(Mockito.any(TeacherDisciplineDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performAddDiscipline_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/teachers/add-discipline")
                        .param("teacherId", "")
                        .param("disciplineId", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/addDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("teacherDisciplineDto", "teacherId", "disciplineId"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performAddDiscipline_ifTeacherWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(teacherService.addDiscipline(Mockito.any(TeacherDisciplineDto.class)))
                .thenThrow(new TeacherNotFoundException("Teacher Not Found"));

        mockMvc.perform(TestUtils.postForm(teacherDisciplineDto, "/teachers/add-discipline"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/addDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("teacherDisciplineDto", "teacherId"));

        Mockito.verify(teacherService, Mockito.times(1)).addDiscipline(Mockito.any(TeacherDisciplineDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performAddDiscipline_ifDisciplineWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(teacherService.addDiscipline(Mockito.any(TeacherDisciplineDto.class)))
                .thenThrow(new DisciplineNotFoundException("Discipline Not Found"));

        mockMvc.perform(TestUtils.postForm(teacherDisciplineDto, "/teachers/add-discipline"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/addDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("teacherDisciplineDto", "disciplineId"));

        Mockito.verify(teacherService, Mockito.times(1)).addDiscipline(Mockito.any(TeacherDisciplineDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getRemoveDisciplinePage_ifAdmin_shouldReturnViewWithAttributes() throws Exception {
        teacherDisciplineDto = new TeacherDisciplineDto(id, null);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/{id}/remove-discipline", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/removeDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("teacherDisciplineDto"))
                .andExpect(MockMvcResultMatchers.model().attribute("teacherDisciplineDto", teacherDisciplineDto));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performRemoveDiscipline_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(teacherService.removeDiscipline(Mockito.any(TeacherDisciplineDto.class))).thenReturn(teacher);

        mockMvc.perform(TestUtils.postForm(teacherDisciplineDto, "/teachers/remove-discipline"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/teachers/{id}", teacherDisciplineDto.teacherId()));

        Mockito.verify(teacherService, Mockito.times(1)).removeDiscipline(Mockito.any(TeacherDisciplineDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performRemoveDiscipline_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/teachers/remove-discipline")
                        .param("teacherId", "")
                        .param("disciplineId", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/removeDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("teacherDisciplineDto", "teacherId", "disciplineId"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performRemoveDiscipline_ifTeacherWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(teacherService.removeDiscipline(Mockito.any(TeacherDisciplineDto.class)))
                .thenThrow(new TeacherNotFoundException("Teacher Not Found"));

        mockMvc.perform(TestUtils.postForm(teacherDisciplineDto, "/teachers/remove-discipline"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/removeDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("teacherDisciplineDto", "teacherId"));

        Mockito.verify(teacherService, Mockito.times(1)).removeDiscipline(Mockito.any(TeacherDisciplineDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performRemoveDiscipline_ifDisciplineWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(teacherService.removeDiscipline(Mockito.any(TeacherDisciplineDto.class)))
                .thenThrow(new DisciplineNotFoundException("Discipline Not Found"));

        mockMvc.perform(TestUtils.postForm(teacherDisciplineDto, "/teachers/remove-discipline"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/removeDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("teacherDisciplineDto", "disciplineId"));

        Mockito.verify(teacherService, Mockito.times(1)).removeDiscipline(Mockito.any(TeacherDisciplineDto.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getSchedulePageForTeacher_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        ScheduleItem scheduleItem = new ScheduleItem(1);
        scheduleItem.setOrderItem(1);
        scheduleItem.setActivityType(ActivityType.LECTURE);
        scheduleItem.setAudience("A1");
        scheduleItem.setStart(LocalDateTime.of(2000, 1, 1, 0, 0));
        scheduleItem.setFinish(LocalDateTime.of(2000, 1, 1, 1, 1));
        Schedule schedule = new Schedule(1);
        schedule.setDate(LocalDate.of(2000, 1, 1));
        scheduleItem.setSchedule(schedule);
        scheduleItem.setTeacher(teacher);
        scheduleItem.setDiscipline(new Discipline("DN1"));

        Page<ScheduleItem> scheduleItemPage = new PageImpl<>(List.of(scheduleItem));

        Mockito.when(teacherService.getById(Mockito.any(Integer.class))).thenReturn(teacher);
        Mockito.when(scheduleItemPaginationService.findAll(Mockito.any(), Mockito.any())).thenReturn(scheduleItemPage);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/{id}/schedules", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/teacherWithSchedule"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("teacher", "scheduleItems", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("teacher", teacher));

        Mockito.verify(teacherService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(scheduleItemPaginationService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @Test
    void getSchedulePageForTeacher_ifTeacherWithIdDoesExistAndIfUserIsOwner_shouldReturnAccessDeniedPage() throws Exception {
        ScheduleItem scheduleItem = new ScheduleItem(1);
        scheduleItem.setOrderItem(1);
        scheduleItem.setActivityType(ActivityType.LECTURE);
        scheduleItem.setAudience("A1");
        scheduleItem.setStart(LocalDateTime.of(2000, 1, 1, 0, 0));
        scheduleItem.setFinish(LocalDateTime.of(2000, 1, 1, 1, 1));
        Schedule schedule = new Schedule(1);
        schedule.setDate(LocalDate.of(2000, 1, 1));
        scheduleItem.setSchedule(schedule);
        scheduleItem.setTeacher(teacher);
        scheduleItem.setDiscipline(new Discipline("DN1"));

        Page<ScheduleItem> scheduleItemPage = new PageImpl<>(List.of(scheduleItem));

        Mockito.when(teacherService.getById(Mockito.any(Integer.class))).thenReturn(teacher);
        Mockito.when(scheduleItemPaginationService.findAll(Mockito.any(), Mockito.any())).thenReturn(scheduleItemPage);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/{id}/schedules", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.TEACHER))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/teachers/teacherWithSchedule"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("teacher", "scheduleItems", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("teacher", teacher));

        Mockito.verify(teacherService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(scheduleItemPaginationService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @Test
    void getSchedulePageForTeacher_ifTeacherWithIdDoesExistAndIfUserIsNotOwner_shouldReturnAccessDeniedPage() throws Exception {
        teacher.setPerson(new Person(2));
        Mockito.when(teacherService.getById(Mockito.any(Integer.class))).thenReturn(teacher);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/{id}/schedules", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.TEACHER))))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        Mockito.verify(teacherService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "TEACHER"})
    void getSchedulePageForTeacher_ifTeacherWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(teacherService.getById(Mockito.any(Integer.class))).thenThrow(TeacherNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/teachers/{id}/schedules", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(teacherService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }
}
