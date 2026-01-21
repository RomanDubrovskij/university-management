package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.config.UniversityCmsConfig;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.MembershipMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.*;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.Authority;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentGroupMembershipService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.DisciplineNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.MembershipNotFoundException;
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
import java.util.Optional;

@WebMvcTest(MembershipController.class)
@Import({UniversityCmsConfig.class, SecurityService.class})
class MembershipControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    StudentGroupMembershipService membershipService;
    @MockitoBean
    MembershipMapper membershipMapper;
    @MockitoSpyBean
    SecurityService securityService;

    @MockitoBean
    PersonDetailsService personDetailsService;

    private Integer id;
    private StudentGroupMembership membership;
    private MembershipCreateDto membershipCreateDto;
    private MembershipEditDto membershipEditDto;
    private Person person;

    @BeforeEach
    void setUp() {
        String username = "UN1";

        person = new Person();
        person.setId(1);
        person.setUsername(username);

        Student student = new Student();
        student.setId(1);
        person.setStudent(student);
        student.setPerson(person);

        Integer groupId = 1;

        Group group = new Group();
        group.setId(groupId);
        group.setName("Test");
        group.setNumber(1);
        group.setGroupType(GroupType.MAIN);

        id = 1;
        LocalDateTime enrollmentDate = LocalDateTime.now();
        MembershipRole membershipRole = MembershipRole.ACTIVE;

        membership = new StudentGroupMembership();
        membership.setId(id);
        membership.setEnrollmentDate(enrollmentDate);
        membership.setMembershipRole(membershipRole);
        membership.setStudent(student);
        membership.setGroup(group);

        membershipCreateDto = new MembershipCreateDto(groupId, username, membershipRole);

        membershipEditDto = new MembershipEditDto(id, membershipRole);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /memberships/1, USER",
            "GET, /memberships/1, TEACHER",

            "POST, /memberships, USER",
            "POST, /memberships, STUDENT",
            "POST, /memberships, TEACHER",
            "POST, /memberships, STUFF",

            "GET, /memberships/1/edit, USER",
            "GET, /memberships/1/edit, STUDENT",
            "GET, /memberships/1/edit, TEACHER",
            "GET, /memberships/1/edit, STUFF",

            "PATCH, /memberships/1, USER",
            "PATCH, /memberships/1, STUDENT",
            "PATCH, /memberships/1, TEACHER",
            "PATCH, /memberships/1, STUFF",

            "DELETE, /memberships/1, USER",
            "DELETE, /memberships/1, STUDENT",
            "DELETE, /memberships/1, TEACHER",
            "DELETE, /memberships/1, STUFF",
    })
    void membershipEndpoints_forForbiddenAuthorities_shouldReturnForbidden(
            HttpMethod method, String url, String authority) throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority)))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /memberships/1",
            "POST, /memberships",
            "GET, /memberships/1/edit",
            "PATCH, /memberships/1",
            "DELETE, /memberships/1",
    })
    void membershipEndpoints_forAnonymousUser_shouldRedirectToLogin(HttpMethod method, String url) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlPattern("**/auth/login"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getMembershipPage_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        Mockito.when(membershipService.getById(Mockito.any(Integer.class))).thenReturn(membership);

        mockMvc.perform(MockMvcRequestBuilders.get("/memberships/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/memberships/membership"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("membership"))
                .andExpect(MockMvcResultMatchers.model().attribute("membership", membership));

        Mockito.verify(membershipService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    void getMembershipPage_ifMembershipWithIdDoesExistAndIfUserIsThisMembership_shouldReturnAccessDeniedPage() throws Exception {
        Mockito.when(membershipService.getById(Mockito.any(Integer.class))).thenReturn(membership);

        mockMvc.perform(MockMvcRequestBuilders.get("/memberships/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/memberships/membership"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("membership"))
                .andExpect(MockMvcResultMatchers.model().attribute("membership", membership));

        Mockito.verify(membershipService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    void getMembershipPage_ifMembershipWithIdDoesExistAndIfUserIsNotThisMembership_shouldReturnAccessDeniedPage() throws Exception {
        Person newPerson = new Person(2);
        Student student = new Student(2);
        student.setPerson(newPerson);
        membership.setStudent(student);
        Mockito.when(membershipService.getById(Mockito.any(Integer.class))).thenReturn(membership);

        mockMvc.perform(MockMvcRequestBuilders.get("/memberships/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.STUDENT))))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        Mockito.verify(membershipService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "STUDENT"})
    void getMembershipPage_ifMembershipWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(membershipService.getById(Mockito.any(Integer.class))).thenThrow(DisciplineNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/memberships/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(membershipService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateMembership_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(membershipService.findByStudentPersonUsernameAndGroupId(Mockito.any(String.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.empty());
        Mockito.when(membershipService.createNewMembership(Mockito.any(MembershipCreateDto.class))).thenReturn(membership);

        mockMvc.perform(TestUtils.postForm(membershipCreateDto, "/memberships"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/memberships/{id}", membership.getId()));

        Mockito.verify(membershipService, Mockito.times(1)).findByStudentPersonUsernameAndGroupId(Mockito.any(String.class),
                Mockito.any(Integer.class));
        Mockito.verify(membershipService, Mockito.times(1)).createNewMembership(Mockito.any(MembershipCreateDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateMembership_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/memberships")
                        .param("studentUsername", "")
                        .param("groupId", "")
                        .param("membershipRole", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/memberships/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("membershipCreateDto", "studentUsername", "groupId", "membershipRole"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateMembership_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(membershipService.findByStudentPersonUsernameAndGroupId(Mockito.any(String.class), Mockito.any(Integer.class)))
                .thenReturn(Optional.of(membership));

        mockMvc.perform(TestUtils.postForm(membershipCreateDto, "/memberships"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/memberships/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("membershipCreateDto", "groupId"));

        Mockito.verify(membershipService, Mockito.times(1)).findByStudentPersonUsernameAndGroupId(Mockito.any(String.class),
                Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getMembershipEditPage_ifMembershipWithIdDoesExist_shouldReturnViewWithAttributes() throws Exception {
        Mockito.when(membershipService.getById(Mockito.any(Integer.class))).thenReturn(membership);
        Mockito.when(membershipMapper.toMembershipEditDto(Mockito.any(StudentGroupMembership.class))).thenReturn(membershipEditDto);

        mockMvc.perform(MockMvcRequestBuilders.get("/memberships/{id}/edit", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/memberships/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("membershipEditDto"))
                .andExpect(MockMvcResultMatchers.model().attribute("membershipEditDto", membershipEditDto));

        Mockito.verify(membershipService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(membershipMapper, Mockito.times(1)).toMembershipEditDto(Mockito.any(StudentGroupMembership.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getMembershipEditPage_ifMembershipWithIdDoesNotExist_shouldReturnNotFoundPage() throws Exception {
        Mockito.when(membershipService.getById(Mockito.any(Integer.class))).thenThrow(MembershipNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/memberships/{id}/edit", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(membershipService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditMembership_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(membershipService.update(Mockito.any(Integer.class), Mockito.any(MembershipEditDto.class))).thenReturn(membership);

        mockMvc.perform(TestUtils.patchForm(membershipEditDto, "/memberships/{id}", id))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/memberships/{id}", id));

        Mockito.verify(membershipService, Mockito.times(1)).update(Mockito.any(Integer.class), Mockito.any(MembershipEditDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditMembership_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.patch("/memberships/{id}", id)
                        .param("id", "")
                        .param("membershipRole", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/memberships/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("membershipEditDto", "membershipRole"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performDeleteMembership_ifAdmin_shouldRedirect() throws Exception {
        Mockito.doNothing().when(membershipService).deleteById(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/memberships/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/groups"));

        Mockito.verify(membershipService, Mockito.times(1)).deleteById(id);
    }
}
