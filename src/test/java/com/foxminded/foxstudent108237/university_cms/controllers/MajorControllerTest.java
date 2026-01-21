package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.config.UniversityCmsConfig;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.MajorMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.Major;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.major.MajorCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.major.MajorEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.MajorService;
import com.foxminded.foxstudent108237.university_cms.domain.services.PaginationService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.MajorNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.PersonDetailsService;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.List;
import java.util.Optional;

@WebMvcTest(MajorController.class)
@Import(UniversityCmsConfig.class)
class MajorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    MajorService majorService;
    @MockitoBean
    MajorMapper majorMapper;
    @MockitoBean
    PaginationService<Course> coursePaginationService;

    @MockitoBean
    PersonDetailsService personDetailsService;

    private Integer id;
    private Major major;
    private MajorCreateDto majorCreateDto;
    private MajorEditDto majorEditDto;

    @BeforeEach
    void setUp() {
        id = 1;
        String name = "Java";

        major = new Major();
        major.setId(id);
        major.setName(name);

        majorCreateDto = new MajorCreateDto(name);
        majorEditDto = new MajorEditDto(id, name);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /majors, USER",
            "GET, /majors, STUDENT",
            "GET, /majors, TEACHER",

            "GET, /majors/1, USER",
            "GET, /majors/1, STUDENT",
            "GET, /majors/1, TEACHER",

            "GET, /majors/new, USER",
            "GET, /majors/new, STUDENT",
            "GET, /majors/new, TEACHER",
            "GET, /majors/new, STUFF",

            "POST, /majors, USER",
            "POST, /majors, STUDENT",
            "POST, /majors, TEACHER",
            "POST, /majors, STUFF",

            "GET, /majors/1/edit, USER",
            "GET, /majors/1/edit, STUDENT",
            "GET, /majors/1/edit, TEACHER",
            "GET, /majors/1/edit, STUFF",

            "PATCH, /majors/1, USER",
            "PATCH, /majors/1, STUDENT",
            "PATCH, /majors/1, TEACHER",
            "PATCH, /majors/1, STUFF",

            "DELETE, /majors/1, USER",
            "DELETE, /majors/1, STUDENT",
            "DELETE, /majors/1, TEACHER",
            "DELETE, /majors/1, STUFF",

            "GET, /majors/1/courses, USER",
            "GET, /majors/1/courses, STUDENT",
            "GET, /majors/1/courses, TEACHER",
    })
    void majorEndpoints_forForbiddenAuthorities_shouldReturnForbidden(
            HttpMethod method, String url, String authority) throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority)))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /majors",
            "GET, /majors/1",
            "GET, /majors/new",
            "POST, /majors",
            "GET, /majors/1/edit",
            "PATCH, /majors/1",
            "DELETE, /majors/1",
            "GET, /majors/1/courses"
    })
    void majorEndpoints_forAnonymousUser_shouldRedirectToLogin(HttpMethod method, String url) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlPattern("**/auth/login"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getMajorsPage_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        Page<Major> majorPage = new PageImpl<>(List.of(major));

        Mockito.when(majorService.findAll(Mockito.any(), Mockito.any())).thenReturn(majorPage);

        mockMvc.perform(MockMvcRequestBuilders.get("/majors")
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/majors/all"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("majors", "paginationContainer"));

        Mockito.verify(majorService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getMajorPage_ifMajorWithIdDoesExist_shouldReturnViewWithAttributes(String authority) throws Exception {
        Mockito.when(majorService.getById(Mockito.any(Integer.class))).thenReturn(major);

        mockMvc.perform(MockMvcRequestBuilders.get("/majors/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/majors/major"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("major"))
                .andExpect(MockMvcResultMatchers.model().attribute("major", major));

        Mockito.verify(majorService, Mockito.times(1)).getById(Mockito.any(Integer.class));

    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getMajorPage_ifMajorWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(majorService.getById(Mockito.any(Integer.class))).thenThrow(MajorNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/majors/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(majorService, Mockito.times(1)).getById(Mockito.any(Integer.class));

    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getMajorCreatePage_ifAdmin_shouldReturnViewWithAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/majors/new"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/majors/new"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("majorCreateDto"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateMajor_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(majorService.findByName(Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(majorMapper.toMajorFromCreateDto(Mockito.any(MajorCreateDto.class))).thenReturn(major);
        Mockito.when(majorService.save(Mockito.any(Major.class))).thenReturn(major);

        mockMvc.perform(TestUtils.postForm(majorCreateDto, "/majors"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/majors"));

        Mockito.verify(majorService, Mockito.times(1)).findByName(Mockito.any(String.class));
        Mockito.verify(majorMapper, Mockito.times(1)).toMajorFromCreateDto(Mockito.any(MajorCreateDto.class));
        Mockito.verify(majorService, Mockito.times(1)).save(Mockito.any(Major.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateMajor_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/majors")
                        .param("name", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/majors/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("majorCreateDto", "name"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateMajor_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(majorService.findByName(Mockito.any(String.class))).thenReturn(Optional.of(new Major(0)));

        mockMvc.perform(TestUtils.postForm(majorCreateDto, "/majors"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/majors/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("majorCreateDto", "name"));

        Mockito.verify(majorService, Mockito.times(1)).findByName(Mockito.any(String.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getMajorEditPage_ifMajorWithIdDoesExist_shouldReturnViewWithAttributes() throws Exception {
        Mockito.when(majorService.getById(Mockito.any(Integer.class))).thenReturn(major);
        Mockito.when(majorMapper.toMajorEditDto(Mockito.any(Major.class))).thenReturn(majorEditDto);

        mockMvc.perform(MockMvcRequestBuilders.get("/majors/{id}/edit", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/majors/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("majorEditDto"))
                .andExpect(MockMvcResultMatchers.model().attribute("majorEditDto", majorEditDto));

        Mockito.verify(majorService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(majorMapper, Mockito.times(1)).toMajorEditDto(Mockito.any(Major.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getMajorEditPage_ifMajorWithIdDoesNotExist_shouldReturnNotFoundPage() throws Exception {
        Mockito.when(majorService.getById(Mockito.any(Integer.class))).thenThrow(MajorNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/majors/{id}/edit", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(majorService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditMajor_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(majorService.findByName(Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(majorService.update(Mockito.any(Integer.class), Mockito.any(MajorEditDto.class))).thenReturn(major);

        mockMvc.perform(TestUtils.patchForm(majorEditDto, "/majors/{id}", id))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/majors/{id}", id));

        Mockito.verify(majorService, Mockito.times(1)).findByName(Mockito.any(String.class));
        Mockito.verify(majorService, Mockito.times(1)).update(Mockito.any(Integer.class), Mockito.any(MajorEditDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditMajor_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.patch("/majors/{id}", id)
                        .param("id", "")
                        .param("name", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/majors/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("majorEditDto", "name"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditMajor_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(majorService.findByName(Mockito.any(String.class))).thenReturn(Optional.of(new Major(0)));

        mockMvc.perform(TestUtils.patchForm(majorEditDto, "/majors/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/majors/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("majorEditDto", "name"));

        Mockito.verify(majorService, Mockito.times(1)).findByName(Mockito.any());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performDeleteMajor_ifAdmin_shouldRedirect() throws Exception {
        Mockito.doNothing().when(majorService).deleteById(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/majors/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/majors"));

        Mockito.verify(majorService, Mockito.times(1)).deleteById(id);
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getMajorPageWithCourses_ifMajorWithIdDoesExist_shouldReturnViewWithAttributes(String authority) throws Exception {
        Course course = new Course(2000, 1, new Major("M1"));
        course.setId(1);
        course.setMajor(major);

        Page<Course> coursePage = new PageImpl<>(List.of(course));

        Mockito.when(majorService.getById(Mockito.any(Integer.class))).thenReturn(major);
        Mockito.when(coursePaginationService.findAll(Mockito.any(), Mockito.any())).thenReturn(coursePage);

        mockMvc.perform(MockMvcRequestBuilders.get("/majors/{id}/courses", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/majors/majorWithCourses"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("major", "courses", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("major", major));

        Mockito.verify(majorService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(coursePaginationService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getMajorPageWithCourses_ifMajorWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(majorService.getById(Mockito.any(Integer.class))).thenThrow(MajorNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/majors/{id}/courses", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(majorService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }
}
