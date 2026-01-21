package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.config.UniversityCmsConfig;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.GroupMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.*;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.Authority;
import com.foxminded.foxstudent108237.university_cms.domain.services.GroupService;
import com.foxminded.foxstudent108237.university_cms.domain.services.PaginationService;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentGroupMembershipService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.CourseNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.GroupNotFoundException;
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

@WebMvcTest(GroupController.class)
@Import({UniversityCmsConfig.class, SecurityService.class})
class GroupControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    GroupService groupService;
    @MockitoBean
    GroupMapper groupMapper;
    @MockitoBean
    PaginationService<Schedule> schedulePaginationService;
    @MockitoSpyBean
    SecurityService securityService;
    @MockitoBean
    StudentGroupMembershipService membershipService;
    @MockitoBean
    PersonDetailsService personDetailsService;

    private Group group;
    private Integer id;
    private GroupCreateDto groupCreateDto;
    private GroupEditDto groupEditDto;

    private Person person;

    @BeforeEach
    void setUp() {
        person = new Person(1);
        Student student = new Student(1);
        person.setStudent(student);
        student.setPerson(person);

        id = 1;
        String name = "Test";
        Integer number = 1;
        GroupType groupType = GroupType.MAIN;
        Integer courseId = 1;

        Course course = new Course();
        course.setId(courseId);
        course.setAcademicYear(1);
        course.setYearOfStudy(2000);

        group = new Group();
        group.setId(id);
        group.setName(name);
        group.setNumber(number);
        group.setGroupType(groupType);
        course.addGroup(group);

        groupCreateDto = new GroupCreateDto(name, number, groupType, courseId);
        groupEditDto = new GroupEditDto(id, name, number, groupType, courseId);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /groups, USER",
            "GET, /groups, STUDENT",

            "GET, /groups/1, USER",

            "GET, /groups/new, USER",
            "GET, /groups/new, STUDENT",
            "GET, /groups/new, TEACHER",
            "GET, /groups/new, STUFF",

            "POST, /groups, USER",
            "POST, /groups, STUDENT",
            "POST, /groups, TEACHER",
            "POST, /groups, STUFF",

            "GET, /groups/1/edit, USER",
            "GET, /groups/1/edit, STUDENT",
            "GET, /groups/1/edit, TEACHER",
            "GET, /groups/1/edit, STUFF",

            "PATCH, /groups/1, USER",
            "PATCH, /groups/1, STUDENT",
            "PATCH, /groups/1, TEACHER",
            "PATCH, /groups/1, STUFF",

            "DELETE, /groups/1, USER",
            "DELETE, /groups/1, STUDENT",
            "DELETE, /groups/1, TEACHER",
            "DELETE, /groups/1, STUFF",

            "GET, /groups/1/schedules, USER",

            "GET, /groups/1/students, USER",

            "GET, /groups/1/enroll, USER",
            "GET, /groups/1/enroll, STUDENT",
            "GET, /groups/1/enroll, TEACHER",
            "GET, /groups/1/enroll, STUFF"
    })
    void groupEndpoints_forForbiddenAuthorities_shouldReturnForbidden(
            HttpMethod method, String url, String authority) throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority)))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /groups",
            "GET, /groups/1",
            "GET, /groups/new",
            "POST, /groups",
            "GET, /groups/1/edit",
            "PATCH, /groups/1",
            "DELETE, /groups/1",
            "GET, /groups/1/schedules",
            "GET, /groups/1/students",
            "GET, /groups/1/enroll"
    })
    void groupEndpoints_forAnonymousUser_shouldRedirectToLogin(HttpMethod method, String url) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlPattern("**/auth/login"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "TEACHER"})
    void getGroupsPage_ifAdminOrStuffOrTeacher_shouldReturnViewWithAttributes(String authority) throws Exception {
        Page<Group> groupPage = new PageImpl<>(List.of(group));

        Mockito.when(groupService.findAll(Mockito.any(), Mockito.any())).thenReturn(groupPage);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups")
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/all"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("groups", "paginationContainer"));

        Mockito.verify(groupService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "TEACHER"})
    void getGroupPage_ifAdminOrStuffOrTeacher_shouldReturnViewWithAttributes(String authority) throws Exception {
        Mockito.when(groupService.getById(Mockito.any(Integer.class))).thenReturn(group);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/group"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("group"))
                .andExpect(MockMvcResultMatchers.model().attribute("group", group));

        Mockito.verify(groupService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    void getGroupPage_ifGroupWithIdDoesExistAndStudentIsMembershipThisGroup_shouldReturnViewWithAttributes() throws Exception {
        Mockito.when(groupService.getById(Mockito.any(Integer.class))).thenReturn(group);
        Mockito.when(membershipService.isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class))).thenReturn(true);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/group"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("group"))
                .andExpect(MockMvcResultMatchers.model().attribute("group", group));

        Mockito.verify(groupService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(membershipService, Mockito.times(1)).isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class));
    }

    @Test
    void getGroupPage_ifGroupWithIdDoesExistAndStudentIsMembershipNoInThisGroup_shouldReturnAccessDeniedPage() throws Exception {
        Mockito.when(groupService.getById(Mockito.any(Integer.class))).thenReturn(group);
        Mockito.when(membershipService.isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class))).thenReturn(false);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        Mockito.verify(groupService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(membershipService, Mockito.times(1)).isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "TEACHER", "STUDENT"})
    void getGroupPage_ifGroupWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(groupService.getById(Mockito.any(Integer.class))).thenThrow(GroupNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(groupService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getGroupCreatePage_ifAdmin_shouldReturnViewWithAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/groups/new"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/new"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("groupCreateDto"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateGroup_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(groupService.createGroup(Mockito.any(GroupCreateDto.class))).thenReturn(group);

        mockMvc.perform(TestUtils.postForm(groupCreateDto, "/groups"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/groups"));

        Mockito.verify(groupService, Mockito.times(1)).createGroup(Mockito.any(GroupCreateDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateGroup_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/groups")
                        .param("name", "")
                        .param("number", "")
                        .param("groupType", "")
                        .param("courseId", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("groupCreateDto", "name", "number", "groupType", "courseId"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateGroup_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(groupService.findByNameAndNumberAndCourseId(Mockito.any(String.class), Mockito.any(Integer.class),
                Mockito.any(Integer.class))).thenReturn(Optional.of(new Group(0)));

        mockMvc.perform(TestUtils.postForm(groupCreateDto, "/groups"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("groupCreateDto", "courseId"));

        Mockito.verify(groupService, Mockito.times(1)).findByNameAndNumberAndCourseId(Mockito.any(String.class),
                Mockito.any(Integer.class), Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateGroup_ifCourseWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(groupService.findByNameAndNumberAndCourseId(Mockito.any(String.class), Mockito.any(Integer.class),
                Mockito.any(Integer.class))).thenReturn(Optional.empty());
        Mockito.when(groupService.createGroup(Mockito.any(GroupCreateDto.class))).thenThrow(new CourseNotFoundException(groupCreateDto.courseId()));

        mockMvc.perform(TestUtils.postForm(groupCreateDto, "/groups"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("groupCreateDto", "courseId"));

        Mockito.verify(groupService, Mockito.times(1)).findByNameAndNumberAndCourseId(Mockito.any(String.class),
                Mockito.any(Integer.class), Mockito.any(Integer.class));
        Mockito.verify(groupService, Mockito.times(1)).createGroup(Mockito.any(GroupCreateDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getGroupEditPage_ifCourseWithIdDoesExist_shouldReturnViewWithAttributes() throws Exception {
        Mockito.when(groupService.getById(Mockito.any(Integer.class))).thenReturn(group);
        Mockito.when(groupMapper.toGroupEditDto(Mockito.any(Group.class))).thenReturn(groupEditDto);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}/edit", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("groupEditDto"))
                .andExpect(MockMvcResultMatchers.model().attribute("groupEditDto", groupEditDto));

        Mockito.verify(groupService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(groupMapper, Mockito.times(1)).toGroupEditDto(Mockito.any(Group.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getGroupEditPage_ifCourseWithIdDoesNotExist_shouldReturnNotFoundPage() throws Exception {
        Mockito.when(groupService.getById(Mockito.any(Integer.class))).thenThrow(CourseNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}/edit", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(groupService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditGroup_ifGDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(groupService.findByNameAndNumberAndCourseId(Mockito.any(String.class), Mockito.any(Integer.class)
                , Mockito.any(Integer.class))).thenReturn(Optional.empty());
        Mockito.when(groupService.update(Mockito.any(Integer.class), Mockito.any(GroupEditDto.class))).thenReturn(group);

        mockMvc.perform(TestUtils.patchForm(groupEditDto, "/groups/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/groups/{id}", id));

        Mockito.verify(groupService, Mockito.times(1)).findByNameAndNumberAndCourseId(Mockito.any(String.class),
                Mockito.any(Integer.class), Mockito.any(Integer.class));
        Mockito.verify(groupService, Mockito.times(1)).update(Mockito.any(Integer.class), Mockito.any(GroupEditDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditGroup_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.patch("/groups/{id}", id)
                        .param("id", "")
                        .param("name", "")
                        .param("number", "")
                        .param("groupType", "")
                        .param("courseId", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("groupEditDto", "name", "number", "groupType", "courseId"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditGroup_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(groupService.findByNameAndNumberAndCourseId(Mockito.any(String.class), Mockito.any(Integer.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.of(new Group(0)));

        mockMvc.perform(TestUtils.patchForm(groupEditDto, "/groups/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("groupEditDto", "courseId"));

        Mockito.verify(groupService, Mockito.times(1)).findByNameAndNumberAndCourseId(Mockito.any(String.class),
                Mockito.any(Integer.class), Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditGroup_ifCourseWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(groupService.findByNameAndNumberAndCourseId(Mockito.any(String.class), Mockito.any(Integer.class),
                Mockito.any(Integer.class))).thenReturn(Optional.empty());
        Mockito.when(groupService.update(Mockito.any(Integer.class), Mockito.any(GroupEditDto.class))).thenThrow(new CourseNotFoundException(groupEditDto.courseId()));

        mockMvc.perform(TestUtils.patchForm(groupEditDto, "/groups/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("groupEditDto", "courseId"));

        Mockito.verify(groupService, Mockito.times(1)).findByNameAndNumberAndCourseId(Mockito.any(String.class),
                Mockito.any(Integer.class), Mockito.any(Integer.class));
        Mockito.verify(groupService, Mockito.times(1)).update(Mockito.any(Integer.class), Mockito.any(GroupEditDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performDeleteGroup_ifAdmin_shouldRedirect() throws Exception {
        Mockito.doNothing().when(groupService).deleteById(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/groups/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/groups"));

        Mockito.verify(groupService, Mockito.times(1)).deleteById(id);
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "TEACHER"})
    void getGroupPageWithStudents_ifAdminOrStuffOrTeacher_shouldReturnViewWithAttributes(String authority) throws Exception {
        StudentGroupMembership membership = new StudentGroupMembership(1);
        membership.setMembershipRole(MembershipRole.ACTIVE);
        membership.setEnrollmentDate(LocalDateTime.now());
        membership.setStudent(new Student(new Person("UN1")));
        membership.setGroup(group);

        Page<StudentGroupMembership> membershipPage = new PageImpl<>(List.of(membership));

        Mockito.when(groupService.getById(Mockito.any(Integer.class))).thenReturn(group);
        Mockito.when(membershipService.findAll(Mockito.any(), Mockito.any())).thenReturn(membershipPage);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}/students", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/groupWithStudents"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("group", "memberships", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("group", group));

        Mockito.verify(groupService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(membershipService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @Test
    void getGroupPageWithStudents_ifGroupWithIdDoesExistAndStudentIsMembershipThisGroup_shouldReturnViewWithAttributes() throws Exception {
        StudentGroupMembership membership = new StudentGroupMembership(1);
        membership.setMembershipRole(MembershipRole.ACTIVE);
        membership.setEnrollmentDate(LocalDateTime.now());
        membership.setStudent(new Student(new Person("UN1")));
        membership.setGroup(group);

        Page<StudentGroupMembership> membershipPage = new PageImpl<>(List.of(membership));

        Mockito.when(groupService.getById(Mockito.any(Integer.class))).thenReturn(group);
        Mockito.when(membershipService.isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class))).thenReturn(true);
        Mockito.when(membershipService.findAll(Mockito.any(), Mockito.any())).thenReturn(membershipPage);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}/students", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/groupWithStudents"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("group", "memberships", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("group", group));

        Mockito.verify(groupService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(membershipService, Mockito.times(1)).isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class));
    }

    @Test
    void getGroupPageWithStudents_ifGroupWithIdDoesExistAndStudentIsMembershipNoInThisGroup_shouldReturnAccessDeniedPage() throws Exception {
        Mockito.when(groupService.getById(Mockito.any(Integer.class))).thenReturn(group);
        Mockito.when(membershipService.isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class))).thenReturn(false);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}/students", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        Mockito.verify(groupService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(membershipService, Mockito.times(1)).isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "TEACHER", "STUDENT"})
    void getGroupPageWithStudents_ifGroupWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(groupService.getById(Mockito.any(Integer.class))).thenThrow(GroupNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}/students", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(groupService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getEnrollStudentPage_ifAdmin_shouldReturnViewWithAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}/enroll", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/memberships/new"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("membershipCreateDto"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "TEACHER"})
    void getSchedulePageForGroup_ifAdminOrStuffOrTeacher_shouldReturnViewWithAttributes(String authority) throws Exception {
        Schedule schedule = new Schedule(1);
        schedule.setDate(LocalDate.of(2000, 1, 1));
        schedule.setGroup(group);

        Page<Schedule> schedulePage = new PageImpl<>(List.of(schedule));

        Mockito.when(groupService.getById(Mockito.any(Integer.class))).thenReturn(group);
        Mockito.when(schedulePaginationService.findAll(Mockito.any(), Mockito.any())).thenReturn(schedulePage);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}/schedules", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/groupWithSchedules"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("group", "schedules", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("group", group));

        Mockito.verify(groupService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(schedulePaginationService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @Test
    void getSchedulePageForGroup_ifGroupWithIdDoesExistAndStudentIsMembershipInThisGroup_shouldReturnViewWithAttributes() throws Exception {
        Schedule schedule = new Schedule(1);
        schedule.setDate(LocalDate.of(2000, 1, 1));
        schedule.setGroup(group);

        Page<Schedule> schedulePage = new PageImpl<>(List.of(schedule));

        Mockito.when(groupService.getById(Mockito.any(Integer.class))).thenReturn(group);
        Mockito.when(membershipService.isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class))).thenReturn(true);
        Mockito.when(schedulePaginationService.findAll(Mockito.any(), Mockito.any())).thenReturn(schedulePage);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}/schedules", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/groups/groupWithSchedules"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("group", "schedules", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("group", group));

        Mockito.verify(groupService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(schedulePaginationService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @Test
    void getSchedulePageForGroup_ifGroupWithIdDoesExistAndStudentIsMembershipNoInThisGroup_shouldReturnAccessDeniedPage() throws Exception {
        Mockito.when(groupService.getById(Mockito.any(Integer.class))).thenReturn(group);
        Mockito.when(membershipService.isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class))).thenReturn(false);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}/schedules", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        Mockito.verify(groupService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(membershipService, Mockito.times(1)).isStudentInGroup(Mockito.any(Integer.class), Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "TEACHER", "STUDENT"})
    void getSchedulePageForGroup_ifGroupWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(groupService.getById(Mockito.any(Integer.class))).thenThrow(GroupNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/groups/{id}/schedules", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(groupService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }
}