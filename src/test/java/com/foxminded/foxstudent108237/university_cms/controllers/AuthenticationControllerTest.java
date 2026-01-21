package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.config.UniversityCmsConfig;
import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.PersonService;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.PersonDetailsService;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.RegistrationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Optional;

@WebMvcTest(AuthenticationController.class)
@Import({UniversityCmsConfig.class})
class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    RegistrationService registrationService;

    @MockitoBean
    PersonDetailsService personDetailsService;

    @MockitoBean
    PersonService personService;

    private PersonCreateDto personCreateDto;

    @BeforeEach
    void setUp() {
        personCreateDto = new PersonCreateDto("TestFirstName", "TestLastName", 20,
                "TestUsername", "TestPassword", "TestPassword", "test@mail.com");
    }

    @Test
    void getLoginPage_ifAnyAuthorities_shouldReturnView() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/auth/login"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/auth/login"));
    }

    @Test
    void getRegistrationPage_ifAnyAuthorities_shouldReturnView() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/auth/registration"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/auth/registration"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("personCreateDto"));
    }

    @Test
    void performRegistration_ifDtoIsCorrect_shouldRedirectToLoginPage() throws Exception {
        Mockito.when(personService.findByUsername(Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(personService.findByEmail(Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(registrationService.performRegistration(Mockito.any(PersonCreateDto.class))).thenReturn(new Person());

        mockMvc.perform(TestUtils.postForm(personCreateDto, "/auth/registration"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/auth/login"));

        Mockito.verify(registrationService, Mockito.times(1)).performRegistration(Mockito.any(PersonCreateDto.class));
    }

    @Test
    void performRegistration_ifPasswordAndConfirmPasswordDoesNotMatchInDto_shouldReturnViewWithErrorsAttributes() throws Exception {
        mockMvc.perform(TestUtils.postForm(new PersonCreateDto(personCreateDto.firstName(), personCreateDto.lastName(),
                        personCreateDto.age(), personCreateDto.username(), personCreateDto.password(),
                        "password", personCreateDto.email()), "/auth/registration"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/auth/registration"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("personCreateDto", "confirmPassword"));
    }

    @Test
    void performRegistration_ifDtoHasErrors_shouldReturnViewWithErrorsAttributes() throws Exception {
        mockMvc.perform(TestUtils.postForm(new PersonCreateDto(personCreateDto.firstName(), personCreateDto.lastName(),
                        personCreateDto.age(), "", personCreateDto.password(),
                        personCreateDto.confirmPassword(), personCreateDto.email()), "/auth/registration"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/auth/registration"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("personCreateDto", "username"));
    }

    @Test
    void performRegistration_ifDtoHasUniqueErrors_shouldReturnViewWithErrorsAttributes() throws Exception {
        Mockito.when(personService.findByUsername(Mockito.any(String.class))).thenReturn(Optional.of(new Person(0)));
        Mockito.when(personService.findByEmail(Mockito.any(String.class))).thenReturn(Optional.of(new Person(0)));

        mockMvc.perform(TestUtils.postForm(personCreateDto, "/auth/registration"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/auth/registration"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("personCreateDto", "username", "email"));
    }
}
