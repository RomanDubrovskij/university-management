package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.config.UniversityCmsConfig;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.PersonMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.SimplePersonDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.Authority;
import com.foxminded.foxstudent108237.university_cms.domain.services.PersonService;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentGroupMembershipService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.PersonNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.PersonDetailsService;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.RegistrationService;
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

import java.util.List;
import java.util.Optional;

@WebMvcTest(PersonController.class)
@Import({UniversityCmsConfig.class, SecurityService.class})
class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    PersonService personService;
    @MockitoBean
    RegistrationService registrationService;
    @MockitoBean
    PersonMapper personMapper;
    @MockitoSpyBean
    SecurityService securityService;

    @MockitoBean
    StudentGroupMembershipService membershipService;

    @MockitoBean
    PersonDetailsService personDetailsService;

    private Integer id;
    private Person person;
    private PersonCreateDto personCreateDto;
    private PersonEditDto personEditDto;

    @BeforeEach
    void setUp() {
        id = 1;
        String firstName = "TestFirstName";
        String lastName = "TestLastName";
        String username = "TestUsername";
        String email = "TestEmail@mail.com";
        String password = "TestPassword";
        Integer age = 20;

        person = new Person();
        person.setId(id);
        person.setFirstName(firstName);
        person.setLastName(lastName);
        person.setUsername(username);
        person.setEmail(email);
        person.setPassword(password);
        person.setAge(age);

        personCreateDto = new PersonCreateDto(firstName, lastName, age, username, password, password, email);

        personEditDto = new PersonEditDto(id, firstName, lastName, age, username, email);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /people, USER",
            "GET, /people, STUDENT",
            "GET, /people, TEACHER",

            "GET, /people/1, STUDENT",
            "GET, /people/1, TEACHER",

            "POST, /people, USER",
            "POST, /people, STUDENT",
            "POST, /people, TEACHER",
            "POST, /people, STUFF",

            "GET, /people/1/edit, USER",
            "GET, /people/1/edit, STUDENT",
            "GET, /people/1/edit, TEACHER",
            "GET, /people/1/edit, STUFF",

            "PATCH, /people/1, USER",
            "PATCH, /people/1, STUDENT",
            "PATCH, /people/1, TEACHER",
            "PATCH, /people/1, STUFF",

            "DELETE, /people/1, USER",
            "DELETE, /people/1, STUDENT",
            "DELETE, /people/1, TEACHER",
            "DELETE, /people/1, STUFF",
    })
    void personEndpoints_forForbiddenAuthorities_shouldReturnForbidden(
            HttpMethod method, String url, String authority) throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority)))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /people",
            "GET, /people/1",
            "POST, /people",
            "GET, /people/1/edit",
            "PATCH, /people/1",
            "DELETE, /people/1",
    })
    void personEndpoints_forAnonymousUser_shouldRedirectToLogin(HttpMethod method, String url) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlPattern("**/auth/login"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getPeoplePage_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        Page<Person> personPage = new PageImpl<>(List.of(person));

        Mockito.when(personService.findAll(Mockito.any(), Mockito.any())).thenReturn(personPage);
        Mockito.when(personMapper.toSimplePersonDto(Mockito.any(Person.class))).thenReturn(new SimplePersonDto(person.getId(), person.getUsername(),
                person.getEmail(), person.getFirstName(), person.getLastName(), person.getAge()));

        mockMvc.perform(MockMvcRequestBuilders.get("/people")
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/people/all"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("people", "paginationContainer"));

        Mockito.verify(personService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
        Mockito.verify(personMapper, Mockito.times(1)).toSimplePersonDto(Mockito.any(Person.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getPersonPage_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        Mockito.when(personService.getById(Mockito.any(Integer.class))).thenReturn(person);

        mockMvc.perform(MockMvcRequestBuilders.get("/people/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/people/person"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("person"))
                .andExpect(MockMvcResultMatchers.model().attribute("person", person));

        Mockito.verify(personService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    void getPersonPage_ifPersonWithIdDoesExistIfUserIsOwner_shouldReturnAccessDeniedPage() throws Exception {
        Mockito.when(personService.getById(Mockito.any(Integer.class))).thenReturn(person);

        mockMvc.perform(MockMvcRequestBuilders.get("/people/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.USER))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/people/person"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("person"))
                .andExpect(MockMvcResultMatchers.model().attribute("person", person));

        Mockito.verify(personService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    void getPersonPage_ifPersonWithIdDoesExistIfUserIsNotOwner_shouldReturnAccessDeniedPage() throws Exception {
        Person newPerson = new Person(2);

        Mockito.when(personService.getById(Mockito.any(Integer.class))).thenReturn(person);

        mockMvc.perform(MockMvcRequestBuilders.get("/people/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(newPerson, Authority.USER))))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        Mockito.verify(personService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF", "USER"})
    void getPersonPage_ifPersonWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(personService.getById(Mockito.any(Integer.class))).thenThrow(PersonNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/people/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user(TestUtils.personDetails(person, Authority.valueOf(authority)))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(personService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getPersonCreatePage_ifAdmin_shouldReturnViewWithAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/people/new"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/people/new"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("personCreateDto"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreatePerson_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(personService.findByUsername(Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(personService.findByEmail(Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(registrationService.performRegistration(Mockito.any(PersonCreateDto.class))).thenReturn(person);

        mockMvc.perform(TestUtils.postForm(personCreateDto, "/people"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/people"));

        Mockito.verify(personService, Mockito.times(1)).findByUsername(Mockito.any(String.class));
        Mockito.verify(personService, Mockito.times(1)).findByEmail(Mockito.any(String.class));
        Mockito.verify(registrationService, Mockito.times(1)).performRegistration(Mockito.any(PersonCreateDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreatePerson_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/people")
                        .param("firstName", "")
                        .param("lastName", "")
                        .param("age", "")
                        .param("username", "")
                        .param("email", "")
                        .param("password", "")
                        .param("confirmPassword", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/people/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("personCreateDto", "firstName", "lastName",
                        "age", "username", "email", "password", "confirmPassword"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreatePerson_ifDtoHasPasswordMismatchError_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/people")
                        .param("firstName", personCreateDto.firstName())
                        .param("lastName", personCreateDto.lastName())
                        .param("age", personCreateDto.age().toString())
                        .param("username", personCreateDto.username())
                        .param("email", personCreateDto.email())
                        .param("password", "password")
                        .param("confirmPassword", "passwords")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/people/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("personCreateDto", "confirmPassword"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreatePerson_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(personService.findByUsername(Mockito.any(String.class))).thenReturn(Optional.of(new Person(0)));
        Mockito.when(personService.findByEmail(Mockito.any(String.class))).thenReturn(Optional.of(new Person(0)));

        mockMvc.perform(TestUtils.postForm(personCreateDto, "/people"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/people/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("personCreateDto", "username", "email"));

        Mockito.verify(personService, Mockito.times(1)).findByUsername(Mockito.any(String.class));
        Mockito.verify(personService, Mockito.times(1)).findByEmail(Mockito.any(String.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getPersonEditPage_ifPersonWithIdDoesExist_shouldReturnViewWithAttributes() throws Exception {
        Mockito.when(personService.getById(Mockito.any(Integer.class))).thenReturn(person);
        Mockito.when(personMapper.toPersonEditDto(Mockito.any(Person.class))).thenReturn(personEditDto);

        mockMvc.perform(MockMvcRequestBuilders.get("/people/{id}/edit", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/people/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("personEditDto"))
                .andExpect(MockMvcResultMatchers.model().attribute("personEditDto", personEditDto));

        Mockito.verify(personService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(personMapper, Mockito.times(1)).toPersonEditDto(Mockito.any(Person.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getPersonEditPage_ifPersonWithIdDoesNotExist_shouldReturnNotFoundPage() throws Exception {
        Mockito.when(personService.getById(Mockito.any(Integer.class))).thenThrow(PersonNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/people/{id}/edit", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(personService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditPerson_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(personService.findByUsername(Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(personService.findByEmail(Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(personService.update(Mockito.any(Integer.class), Mockito.any(PersonEditDto.class))).thenReturn(person);

        mockMvc.perform(TestUtils.patchForm(personEditDto, "/people/{id}", id))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/people/{id}", id));

        Mockito.verify(personService, Mockito.times(1)).findByUsername(Mockito.any(String.class));
        Mockito.verify(personService, Mockito.times(1)).findByEmail(Mockito.any(String.class));
        Mockito.verify(personService, Mockito.times(1)).update(Mockito.any(Integer.class), Mockito.any(PersonEditDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditPerson_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.patch("/people/{id}", id)
                        .param("id", "")
                        .param("firstName", "")
                        .param("lastName", "")
                        .param("username", "")
                        .param("email", "")
                        .param("age", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/people/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("personEditDto", "firstName", "lastName",
                        "username", "email", "age"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditPerson_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(personService.findByUsername(Mockito.any(String.class))).thenReturn(Optional.of(new Person(0)));
        Mockito.when(personService.findByEmail(Mockito.any(String.class))).thenReturn(Optional.of(new Person(0)));

        mockMvc.perform(TestUtils.patchForm(personEditDto, "/people/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/people/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("personEditDto", "username", "email"));

        Mockito.verify(personService, Mockito.times(1)).findByUsername(Mockito.any(String.class));
        Mockito.verify(personService, Mockito.times(1)).findByEmail(Mockito.any(String.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performDeletePerson_ifAdmin_shouldRedirect() throws Exception {
        Mockito.doNothing().when(personService).deleteById(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/people/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/people"));

        Mockito.verify(personService, Mockito.times(1)).deleteById(id);
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performAssignAdmin_ifPersonWithIdDoesExist_shouldRedirect() throws Exception {
        Mockito.when(personService.assignAdmin(Mockito.any(Integer.class))).thenReturn(Mockito.any(Person.class));

        mockMvc.perform(MockMvcRequestBuilders.patch("/people/{id}/assignAdmin", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/people/{id}", id));

        Mockito.verify(personService, Mockito.times(1)).assignAdmin(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performAssignAdmin_ifPersonWithIdDoesNotExist_shouldReturnNotFoundPage() throws Exception {
        Mockito.when(personService.assignAdmin(Mockito.any(Integer.class))).thenThrow(PersonNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.patch("/people/{id}/assignAdmin", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(personService, Mockito.times(1)).assignAdmin(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performUnassignAdmin_ifPersonWithIdDoesExist_shouldRedirect() throws Exception {
        Mockito.when(personService.unassignAdmin(Mockito.any(Integer.class))).thenReturn(Mockito.any(Person.class));

        mockMvc.perform(MockMvcRequestBuilders.patch("/people/{id}/unassignAdmin", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/people/{id}", id));

        Mockito.verify(personService, Mockito.times(1)).unassignAdmin(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performUnassignAdmin_ifPersonWithIdDoesNotExist_shouldReturnNotFoundPage() throws Exception {
        Mockito.when(personService.unassignAdmin(Mockito.any(Integer.class))).thenThrow(PersonNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.patch("/people/{id}/unassignAdmin", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(personService, Mockito.times(1)).unassignAdmin(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performAssignStuff_ifPersonWithIdDoesExist_shouldRedirect() throws Exception {
        Mockito.when(personService.assignStuff(Mockito.any(Integer.class))).thenReturn(Mockito.any(Person.class));

        mockMvc.perform(MockMvcRequestBuilders.patch("/people/{id}/assignStuff", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/people/{id}", id));

        Mockito.verify(personService, Mockito.times(1)).assignStuff(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performAssignStuff_ifPersonWithIdDoesNotExist_shouldReturnNotFoundPage() throws Exception {
        Mockito.when(personService.assignStuff(Mockito.any(Integer.class))).thenThrow(PersonNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.patch("/people/{id}/assignStuff", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(personService, Mockito.times(1)).assignStuff(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performUnassignStuff_ifPersonWithIdDoesExist_shouldRedirect() throws Exception {
        Mockito.when(personService.unassignStuff(Mockito.any(Integer.class))).thenReturn(Mockito.any(Person.class));

        mockMvc.perform(MockMvcRequestBuilders.patch("/people/{id}/unassignStuff", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/people/{id}", id));

        Mockito.verify(personService, Mockito.times(1)).unassignStuff(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performUnassignStuff_ifPersonWithIdDoesNotExist_shouldReturnNotFoundPage() throws Exception {
        Mockito.when(personService.unassignStuff(Mockito.any(Integer.class))).thenThrow(PersonNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.patch("/people/{id}/unassignStuff", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(personService, Mockito.times(1)).unassignStuff(Mockito.any(Integer.class));
    }
}
