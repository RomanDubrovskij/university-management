package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.config.UniversityCmsConfig;
import com.foxminded.foxstudent108237.university_cms.domain.models.*;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.student.StudentCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.Authority;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentGroupMembershipService;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.PersonNotFoundException;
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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@WebMvcTest(StudentController.class)
@Import({UniversityCmsConfig.class, SecurityService.class})
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    StudentService studentService;
    @MockitoSpyBean
    SecurityService securityService;
    @MockitoBean
    StudentGroupMembershipService membershipService;
    @MockitoBean
    PersonDetailsService personDetailsService;

    private Integer id;
    private Student student;
    private StudentCreateDto studentCreateDto;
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

        student = new Student(id);
        student.setPerson(person);

        studentCreateDto = new StudentCreateDto(username);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /students, USER",
            "GET, /students, STUDENT",
            "GET, /students, TEACHER",

            "GET, /students/1, USER",
            "GET, /students/1, TEACHER",

            "POST, /students, USER",
            "POST, /students, STUDENT",
            "POST, /students, TEACHER",
            "POST, /students, STUFF",

            "DELETE, /students/1, USER",
            "DELETE, /students/1, STUDENT",
            "DELETE, /students/1, TEACHER",
            "DELETE, /students/1, STUFF",

            "GET, /students/1/groups, USER",
            "GET, /students/1/groups, TEACHER"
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
            "GET, /students",
            "GET, /students/1",
            "POST, /students",
            "DELETE, /students/1",
            "GET, /students/1/groups"
    })
    void studentEndpoints_forAnonymousUser_shouldRedirectToLogin(HttpMethod method, String url) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlPattern("**/auth/login"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getStudentsPage_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        Page<Student> studentPage = new PageImpl<>(List.of(student));

        Mockito.when(studentService.findAll(Mockito.any(), Mockito.any())).thenReturn(studentPage);

        mockMvc.perform(MockMvcRequestBuilders.get("/students")
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/students/all"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("students", "paginationContainer"));

        Mockito.verify(studentService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getStudentPage_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        Mockito.when(studentService.getById(Mockito.any(Integer.class))).thenReturn(student);

        mockMvc.perform(MockMvcRequestBuilders.get("/students/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/students/student"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("student"))
                .andExpect(MockMvcResultMatchers.model().attribute("student", student));

        Mockito.verify(studentService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    void getStudentPage_ifStudentWithIdDoesExistAndIfUserIsOwner_shouldReturnAccessDeniedPage() throws Exception {
        Mockito.when(studentService.getById(Mockito.any(Integer.class))).thenReturn(student);

        mockMvc.perform(MockMvcRequestBuilders.get("/students/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/students/student"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("student"))
                .andExpect(MockMvcResultMatchers.model().attribute("student", student));

        Mockito.verify(studentService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    void getStudentPage_ifStudentWithIdDoesExistAndIfUserIsNotOwner_shouldReturnAccessDeniedPage() throws Exception {
        student.setPerson(new Person(2));
        Mockito.when(studentService.getById(Mockito.any(Integer.class))).thenReturn(student);

        mockMvc.perform(MockMvcRequestBuilders.get("/students/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        Mockito.verify(studentService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "STUDENT"})
    void getStudentPage_ifStudentWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(studentService.getById(Mockito.any(Integer.class))).thenThrow(StudentNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/students/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(studentService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getStudentCreatePage_ifAdmin_shouldReturnViewWithAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/students/new"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/students/new"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("studentCreateDto"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateStudent_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(studentService.findByPersonUsername(Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(studentService.createStudent(Mockito.any(StudentCreateDto.class))).thenReturn(student);

        mockMvc.perform(TestUtils.postForm(studentCreateDto, "/students"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/students"));

        Mockito.verify(studentService, Mockito.times(1)).findByPersonUsername(Mockito.any(String.class));
        Mockito.verify(studentService, Mockito.times(1)).createStudent(Mockito.any(StudentCreateDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateStudent_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/students")
                        .param("username", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/students/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("studentCreateDto", "username"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateStudent_ifPersonWithUsernameFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(studentService.findByPersonUsername(Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(studentService.createStudent(Mockito.any(StudentCreateDto.class))).thenThrow(new PersonNotFoundException(studentCreateDto.username()));

        mockMvc.perform(TestUtils.postForm(studentCreateDto, "/students"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/students/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("studentCreateDto", "username"));

        Mockito.verify(studentService, Mockito.times(1)).findByPersonUsername(Mockito.any(String.class));
        Mockito.verify(studentService, Mockito.times(1)).createStudent(Mockito.any(StudentCreateDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateStudent_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(studentService.findByPersonUsername(Mockito.any(String.class))).thenReturn(Optional.of(new Student(0)));

        mockMvc.perform(TestUtils.postForm(studentCreateDto, "/students"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/students/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("studentCreateDto", "username"));

        Mockito.verify(studentService, Mockito.times(1)).findByPersonUsername(Mockito.any(String.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performDeleteStudent_ifAdmin_shouldRedirect() throws Exception {
        Mockito.doNothing().when(studentService).deleteById(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/students/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/students"));

        Mockito.verify(studentService, Mockito.times(1)).deleteById(id);
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getStudentPageWithGroups_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        StudentGroupMembership membership = new StudentGroupMembership(1);
        membership.setMembershipRole(MembershipRole.ACTIVE);
        membership.setEnrollmentDate(LocalDateTime.now());
        membership.setStudent(student);
        Group group = new Group("G1", 1);
        group.setId(1);
        group.setGroupType(GroupType.MAIN);
        Course course = new Course(2000, 1, new Major("M1"));
        course.setId(1);
        group.setCourse(course);
        membership.setGroup(group);

        Page<StudentGroupMembership> membershipPage = new PageImpl<>(List.of(membership));

        Mockito.when(studentService.getById(Mockito.any(Integer.class))).thenReturn(student);
        Mockito.when(membershipService.findAll(Mockito.any(), Mockito.any())).thenReturn(membershipPage);

        mockMvc.perform(MockMvcRequestBuilders.get("/students/{id}/groups", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/students/studentWithGroups"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("student", "memberships", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("student", student));

        Mockito.verify(studentService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(membershipService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @Test
    void getStudentPageWithGroups_ifStudentWithIdDoesExistAndIfUserIsOwner_shouldReturnAccessDeniedPage() throws Exception {
        StudentGroupMembership membership = new StudentGroupMembership(1);
        membership.setMembershipRole(MembershipRole.ACTIVE);
        membership.setEnrollmentDate(LocalDateTime.now());
        membership.setStudent(student);
        Group group = new Group("G1", 1);
        group.setId(1);
        group.setGroupType(GroupType.MAIN);
        Course course = new Course(2000, 1, new Major("M1"));
        course.setId(1);
        group.setCourse(course);
        membership.setGroup(group);

        Page<StudentGroupMembership> membershipPage = new PageImpl<>(List.of(membership));

        Mockito.when(studentService.getById(Mockito.any(Integer.class))).thenReturn(student);
        Mockito.when(membershipService.findAll(Mockito.any(), Mockito.any())).thenReturn(membershipPage);

        mockMvc.perform(MockMvcRequestBuilders.get("/students/{id}/groups", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/students/studentWithGroups"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("student", "memberships", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("student", student));

        Mockito.verify(studentService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(membershipService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @Test
    void getStudentPageWithGroups_ifStudentWithIdDoesExistAndIfUserIsNotOwner_shouldReturnAccessDeniedPage() throws Exception {
        student.setPerson(new Person(2));
        Mockito.when(studentService.getById(Mockito.any(Integer.class))).thenReturn(student);

        mockMvc.perform(MockMvcRequestBuilders.get("/students/{id}/groups", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        Mockito.verify(studentService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "STUDENT"})
    void getStudentPageWithGroups_ifStudentWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(studentService.getById(Mockito.any(Integer.class))).thenThrow(StudentNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/students/{id}/groups", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(studentService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }
}
