
package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.config.UniversityCmsConfig;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.DisciplineMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.*;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline.DisciplineCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline.DisciplineDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.DisciplineService;
import com.foxminded.foxstudent108237.university_cms.domain.services.PaginationService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.DisciplineNotFoundException;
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

@WebMvcTest(DisciplineController.class)
@Import(UniversityCmsConfig.class)
class DisciplineControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    DisciplineService disciplineService;
    @MockitoBean
    DisciplineMapper disciplineMapper;
    @MockitoBean
    PaginationService<Course> coursePaginationService;
    @MockitoBean
    PaginationService<Teacher> teacherPaginationService;
    @MockitoBean
    PersonDetailsService personDetailsService;

    private Discipline discipline;
    private DisciplineDto disciplineDto;
    private DisciplineCreateDto disciplineCreateDto;
    private Integer id;

    @BeforeEach
    void setUp() {
        id = 1;
        String name = "Junit";

        discipline = new Discipline();
        discipline.setId(id);
        discipline.setName(name);

        disciplineDto = new DisciplineDto(id, name);
        disciplineCreateDto = new DisciplineCreateDto(name);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /disciplines, STUDENT",
            "GET, /disciplines, TEACHER",
            "GET, /disciplines, USER",

            "GET, /disciplines/1, STUDENT",
            "GET, /disciplines/1, TEACHER",
            "GET, /disciplines/1, USER",

            "GET, /disciplines/new, STUFF",
            "GET, /disciplines/new, STUDENT",
            "GET, /disciplines/new, TEACHER",
            "GET, /disciplines/new, USER",

            "POST, /disciplines, STUFF",
            "POST, /disciplines, TEACHER",
            "POST, /disciplines, STUDENT",
            "POST, /disciplines, USER",

            "GET, /disciplines/1/edit, USER",
            "GET, /disciplines/1/edit, STUDENT",
            "GET, /disciplines/1/edit, TEACHER",
            "GET, /disciplines/1/edit, STUFF",

            "PATCH, /disciplines/1, USER",
            "PATCH, /disciplines/1, STUDENT",
            "PATCH, /disciplines/1, TEACHER",
            "PATCH, /disciplines/1, STUFF",

            "DELETE, /disciplines/1, USER",
            "DELETE, /disciplines/1, STUDENT",
            "DELETE, /disciplines/1, TEACHER",
            "DELETE, /disciplines/1, STUFF",

            "GET, /disciplines/1/courses, USER",
            "GET, /disciplines/1/courses, STUDENT",
            "GET, /disciplines/1/courses, TEACHER",

            "GET, /disciplines/1/teachers, USER",
            "GET, /disciplines/1/teachers, STUDENT",
            "GET, /disciplines/1/teachers, TEACHER",

    })
    void disciplineEndpoints_forForbiddenAuthorities_shouldReturnForbidden(
            HttpMethod method, String url, String authority) throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority)))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /disciplines",
            "GET, /disciplines/1",
            "GET, /disciplines/new",
            "POST, /disciplines",
            "GET, /disciplines/1/edit",
            "PATCH, /disciplines/1",
            "DELETE, /disciplines/1",
            "GET, /disciplines/1/courses",
            "GET, /disciplines/1/teachers",
    })
    void disciplineEndpoints_forAnonymousUser_shouldRedirectToLogin(HttpMethod method, String url) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlPattern("**/auth/login"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getDisciplinesPage_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        Page<Discipline> disciplinePage = new PageImpl<>(List.of(discipline));

        Mockito.when(disciplineService.findAll(Mockito.any(), Mockito.any())).thenReturn(disciplinePage);

        mockMvc.perform(MockMvcRequestBuilders.get("/disciplines")
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/disciplines/all"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("disciplines", "paginationContainer"));

        Mockito.verify(disciplineService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getDisciplinePage_ifDisciplineWithIdDoesExist_shouldReturnViewWithAttributes(String authority) throws Exception {
        Mockito.when(disciplineService.getById(Mockito.any(Integer.class))).thenReturn(discipline);

        mockMvc.perform(MockMvcRequestBuilders.get("/disciplines/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/disciplines/discipline"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("discipline"))
                .andExpect(MockMvcResultMatchers.model().attribute("discipline", discipline));

        Mockito.verify(disciplineService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getDisciplinePage_ifDisciplineWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(disciplineService.getById(Mockito.any(Integer.class))).thenThrow(DisciplineNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/disciplines/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(disciplineService, Mockito.times(1)).getById(Mockito.any(Integer.class));

    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getDisciplineCreatePage_ifAdmin_shouldReturnViewWithAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/disciplines/new"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/disciplines/new"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("disciplineCreateDto"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateDiscipline_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(disciplineService.findByName(Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(disciplineMapper.toDisciplineFromCreateDto(Mockito.any(DisciplineCreateDto.class))).thenReturn(discipline);
        Mockito.when(disciplineService.save(Mockito.any(Discipline.class))).thenReturn(discipline);

        mockMvc.perform(TestUtils.postForm(disciplineCreateDto, "/disciplines"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/disciplines"));

        Mockito.verify(disciplineService, Mockito.times(1)).findByName(Mockito.any(String.class));
        Mockito.verify(disciplineMapper, Mockito.times(1)).toDisciplineFromCreateDto(Mockito.any(DisciplineCreateDto.class));
        Mockito.verify(disciplineService, Mockito.times(1)).save(Mockito.any(Discipline.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateDiscipline_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/disciplines")
                        .param("name", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/disciplines/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("disciplineCreateDto", "name"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateDiscipline_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(disciplineService.findByName(Mockito.any(String.class))).thenReturn(Optional.of(new Discipline(id)));

        mockMvc.perform(TestUtils.postForm(disciplineCreateDto, "/disciplines"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/disciplines/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("disciplineCreateDto", "name"));

        Mockito.verify(disciplineService, Mockito.times(1)).findByName(Mockito.any(String.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getDisciplineEditPage_ifDisciplineWithIdDoesExist_shouldReturnViewWithAttributes() throws Exception {
        Mockito.when(disciplineService.getById(Mockito.any(Integer.class))).thenReturn(discipline);
        Mockito.when(disciplineMapper.toDisciplineDto(Mockito.any(Discipline.class))).thenReturn(disciplineDto);

        mockMvc.perform(MockMvcRequestBuilders.get("/disciplines/{id}/edit", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/disciplines/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("disciplineDto"))
                .andExpect(MockMvcResultMatchers.model().attribute("disciplineDto", disciplineDto));

        Mockito.verify(disciplineService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(disciplineMapper, Mockito.times(1)).toDisciplineDto(Mockito.any(Discipline.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getDisciplineEditPage_ifDisciplineWithIdDoesNotExist_shouldReturnNotFoundPage() throws Exception {
        Mockito.when(disciplineService.getById(Mockito.any(Integer.class))).thenThrow(DisciplineNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/disciplines/{id}/edit", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(disciplineService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditDiscipline_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(disciplineService.findByName(Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(disciplineService.update(Mockito.eq(id), Mockito.any(DisciplineDto.class))).thenReturn(discipline);

        mockMvc.perform(TestUtils.patchForm(disciplineDto, "/disciplines/{id}", id))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/disciplines/{id}", id));

        Mockito.verify(disciplineService, Mockito.times(1)).findByName(Mockito.any(String.class));
        Mockito.verify(disciplineService, Mockito.times(1)).update(Mockito.eq(id), Mockito.any(DisciplineDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditDiscipline_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.patch("/disciplines/{id}", id)
                        .param("id", "")
                        .param("name", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/disciplines/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("disciplineDto", "name"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditDiscipline_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(disciplineService.findByName(Mockito.any(String.class))).thenReturn(Optional.of(new Discipline(0)));

        mockMvc.perform(TestUtils.patchForm(disciplineDto, "/disciplines/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/disciplines/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("disciplineDto", "name"));

        Mockito.verify(disciplineService, Mockito.times(1)).findByName(Mockito.any(String.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performDeleteDiscipline_ifAdmin_shouldRedirect() throws Exception {
        Mockito.doNothing().when(disciplineService).deleteById(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/disciplines/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/disciplines"));

        Mockito.verify(disciplineService, Mockito.times(1)).deleteById(id);
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getDisciplinePageWithCourses_ifDisciplineWithIdDoesExist_shouldReturnViewWithAttributes(String authority) throws Exception {
        Course course = new Course(2000, 1, new Major("M1"));
        course.setId(1);

        Page<Course> coursePage = new PageImpl<>(List.of(course));

        Mockito.when(disciplineService.getById(Mockito.any(Integer.class))).thenReturn(discipline);
        Mockito.when(coursePaginationService.findAll(Mockito.any(), Mockito.any())).thenReturn(coursePage);

        mockMvc.perform(MockMvcRequestBuilders.get("/disciplines/{id}/courses", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/disciplines/disciplineWithCourses"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("discipline"))
                .andExpect(MockMvcResultMatchers.model().attribute("discipline", discipline))
                .andExpect(MockMvcResultMatchers.model().attributeExists("courses"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("paginationContainer"));

        Mockito.verify(disciplineService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(coursePaginationService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getDisciplinePageWithCourses_ifDisciplineWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(disciplineService.getById(Mockito.any(Integer.class))).thenThrow(DisciplineNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/disciplines/{id}/courses", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(disciplineService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getDisciplinePageWithTeachers_ifDisciplineWithIdDoesExist_shouldReturnViewWithAttributes(String authority) throws Exception {
        Teacher teacher = new Teacher(new Person("UN1"));
        teacher.setId(1);

        Page<Teacher> teacherPage = new PageImpl<>(List.of(teacher));

        Mockito.when(disciplineService.getById(Mockito.any(Integer.class))).thenReturn(discipline);
        Mockito.when(teacherPaginationService.findAll(Mockito.any(), Mockito.any())).thenReturn(teacherPage);

        mockMvc.perform(MockMvcRequestBuilders.get("/disciplines/{id}/teachers", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/disciplines/disciplineWithTeachers"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("discipline"))
                .andExpect(MockMvcResultMatchers.model().attribute("discipline", discipline))
                .andExpect(MockMvcResultMatchers.model().attributeExists("teachers"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("paginationContainer"));

        Mockito.verify(disciplineService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(teacherPaginationService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getDisciplinePageWithTeachers_ifDisciplineWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(disciplineService.getById(Mockito.any(Integer.class))).thenThrow(DisciplineNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/disciplines/{id}/teachers", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(disciplineService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }
}
