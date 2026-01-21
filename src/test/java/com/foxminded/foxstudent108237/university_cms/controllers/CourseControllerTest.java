package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.config.UniversityCmsConfig;
import com.foxminded.foxstudent108237.university_cms.domain.mappers.CourseMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.*;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseDisciplineDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.CourseService;
import com.foxminded.foxstudent108237.university_cms.domain.services.PaginationService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.CourseNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.DisciplineNotFoundException;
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

@WebMvcTest(CourseController.class)
@Import(UniversityCmsConfig.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    CourseService courseService;
    @MockitoBean
    CourseMapper courseMapper;
    @MockitoBean
    PaginationService<Discipline> disciplinePaginationService;
    @MockitoBean
    PaginationService<Group> groupPaginationService;
    @MockitoBean
    PersonDetailsService personDetailsService;

    private Course course;
    private CourseCreateDto courseCreateDto;
    private CourseEditDto courseEditDto;
    private CourseDisciplineDto courseDisciplineDto;
    private Integer id;

    @BeforeEach
    void setUp() {
        id = 1;
        Integer yearOfStudy = 2000;
        Integer academicYear = 1;
        String majorName = "Java";

        Major major = new Major();
        major.setId(1);

        course = new Course();
        course.setId(id);
        course.setAcademicYear(academicYear);
        course.setYearOfStudy(yearOfStudy);
        major.addCourse(course);

        courseCreateDto = new CourseCreateDto(yearOfStudy, academicYear, majorName);
        courseEditDto = new CourseEditDto(id, yearOfStudy, academicYear, majorName);

        courseDisciplineDto = new CourseDisciplineDto(course.getId(), 1);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /courses, STUDENT",
            "GET, /courses, TEACHER",
            "GET, /courses, USER",

            "GET, /courses/1, STUDENT",
            "GET, /courses/1, TEACHER",
            "GET, /courses/1, USER",

            "GET, /courses/new, STUFF",
            "GET, /courses/new, STUDENT",
            "GET, /courses/new, TEACHER",
            "GET, /courses/new, USER",

            "POST, /courses, STUFF",
            "POST, /courses, TEACHER",
            "POST, /courses, STUDENT",
            "POST, /courses, USER",

            "GET, /courses/1/edit, USER",
            "GET, /courses/1/edit, STUDENT",
            "GET, /courses/1/edit, TEACHER",
            "GET, /courses/1/edit, STUFF",

            "PATCH, /courses/1, USER",
            "PATCH, /courses/1, STUDENT",
            "PATCH, /courses/1, TEACHER",
            "PATCH, /courses/1, STUFF",

            "DELETE, /courses/1, USER",
            "DELETE, /courses/1, STUDENT",
            "DELETE, /courses/1, TEACHER",
            "DELETE, /courses/1, STUFF",

            "GET, /courses/1/add-discipline, USER",
            "GET, /courses/1/add-discipline, STUDENT",
            "GET, /courses/1/add-discipline, TEACHER",
            "GET, /courses/1/add-discipline, STUFF",

            "POST, /courses/add-discipline, USER",
            "POST, /courses/add-discipline, STUDENT",
            "POST, /courses/add-discipline, TEACHER",
            "POST, /courses/add-discipline, STUFF",

            "GET, /courses/1/remove-discipline, USER",
            "GET, /courses/1/remove-discipline, STUDENT",
            "GET, /courses/1/remove-discipline, TEACHER",
            "GET, /courses/1/remove-discipline, STUFF",

            "POST, /courses/remove-discipline, USER",
            "POST, /courses/remove-discipline, STUDENT",
            "POST, /courses/remove-discipline, TEACHER",
            "POST, /courses/remove-discipline, STUFF",

            "GET, /courses/1/disciplines, USER",
            "GET, /courses/1/disciplines, STUDENT",
            "GET, /courses/1/disciplines, TEACHER",

            "GET, /courses/1/groups, USER",
            "GET, /courses/1/groups, STUDENT",
            "GET, /courses/1/groups, TEACHER",
    })
    void courseEndpoints_forForbiddenAuthorities_shouldReturnForbidden(
            HttpMethod method, String url, String authority) throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority)))
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /courses",
            "GET, /courses/1",
            "GET, /courses/new",
            "POST, /courses",
            "GET, /courses/1/edit",
            "PATCH, /courses/1",
            "DELETE, /courses/1",
            "GET, /courses/1/add-discipline",
            "POST, /courses/add-discipline",
            "GET, /courses/1/remove-discipline",
            "POST, /courses/remove-discipline",
            "GET, /courses/1/disciplines",
            "GET, /courses/1/groups"
    })
    void courseEndpoints_forAnonymousUser_shouldRedirectToLogin(HttpMethod method, String url) throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.request(method, url)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlPattern("**/auth/login"));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getCoursesPage_ifAdminOrStuff_shouldReturnViewWithAttributes(String authority) throws Exception {
        Page<Course> coursePage = new PageImpl<>(List.of(course));
        Mockito.when(courseService.findAll(Mockito.any(), Mockito.any())).thenReturn(coursePage);

        mockMvc.perform(MockMvcRequestBuilders.get("/courses")
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/all"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("courses", "paginationContainer"));

        Mockito.verify(courseService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getCoursePage_ifCourseWithIdDoesExist_shouldReturnViewWithAttributes(String authority) throws Exception {
        Mockito.when(courseService.getById(Mockito.any(Integer.class))).thenReturn(course);

        mockMvc.perform(MockMvcRequestBuilders.get("/courses/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/course"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("course"))
                .andExpect(MockMvcResultMatchers.model().attribute("course", course));

        Mockito.verify(courseService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getCoursePage_ifCourseWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(courseService.getById(Mockito.any(Integer.class))).thenThrow(CourseNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/courses/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(courseService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getCourseCreatePage_ifAdminOrStuff_shouldReturnViewWithAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/courses/new"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/new"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("courseCreateDto"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateCourse_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(courseService.findByYearOfStudyAndAcademicYearAndMajorName(Mockito.any(Integer.class), Mockito.any(Integer.class),
                Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(courseService.createCourse(Mockito.any(CourseCreateDto.class))).thenReturn(course);

        mockMvc.perform(TestUtils.postForm(courseCreateDto, "/courses"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/courses"));

        Mockito.verify(courseService, Mockito.times(1)).createCourse(Mockito.any(CourseCreateDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateCourse_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/courses")
                        .param("yearOfStudy", "")
                        .param("academicYear", "")
                        .param("majorName", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("courseCreateDto", "yearOfStudy", "academicYear", "majorName"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateCourse_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(courseService.findByYearOfStudyAndAcademicYearAndMajorName(Mockito.any(Integer.class), Mockito.any(Integer.class),
                Mockito.any(String.class))).thenReturn(Optional.of(new Course(0)));

        mockMvc.perform(TestUtils.postForm(courseCreateDto, "/courses"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("courseCreateDto", "majorName"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performCreateCourse_ifMajorWithNameFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(courseService.findByYearOfStudyAndAcademicYearAndMajorName(Mockito.any(Integer.class), Mockito.any(Integer.class),
                Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(courseService.createCourse(Mockito.any(CourseCreateDto.class))).thenThrow(new MajorNotFoundException(courseCreateDto.majorName()));

        mockMvc.perform(TestUtils.postForm(courseCreateDto, "/courses"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/new"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("courseCreateDto", "majorName"));

        Mockito.verify(courseService, Mockito.times(1)).createCourse(Mockito.any(CourseCreateDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getCourseEditPage_ifCourseWithIdDoesExist_shouldReturnViewWithAttributes() throws Exception {
        Mockito.when(courseService.getById(Mockito.any(Integer.class))).thenReturn(course);
        Mockito.when(courseMapper.toCourseEditDto(Mockito.any(Course.class))).thenReturn(courseEditDto);

        mockMvc.perform(MockMvcRequestBuilders.get("/courses/{id}/edit", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("courseEditDto"))
                .andExpect(MockMvcResultMatchers.model().attribute("courseEditDto", courseEditDto));

        Mockito.verify(courseService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(courseMapper, Mockito.times(1)).toCourseEditDto(Mockito.any(Course.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getCourseEditPage_ifCourseWithIdDoesNotExist_shouldReturnNotFoundPage() throws Exception {
        Mockito.when(courseService.getById(Mockito.any(Integer.class))).thenThrow(CourseNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/courses/{id}/edit", id))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(courseService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditCourse_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(courseService.findByYearOfStudyAndAcademicYearAndMajorName(Mockito.any(Integer.class), Mockito.any(Integer.class),
                Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(courseService.update(Mockito.eq(id), Mockito.any(CourseEditDto.class))).thenReturn(course);

        mockMvc.perform(TestUtils.patchForm(courseEditDto, "/courses/{id}", id))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/courses/{id}", id));

        Mockito.verify(courseService, Mockito.times(1)).update(Mockito.eq(id), Mockito.any(CourseEditDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditCourse_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.patch("/courses/{id}", id)
                        .param("id", "")
                        .param("yearOfStudy", "")
                        .param("academicYear", "")
                        .param("majorName", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("courseEditDto", "id", "yearOfStudy", "academicYear", "majorName"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditCourse_ifDtoHasUniqueErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(courseService.findByYearOfStudyAndAcademicYearAndMajorName(Mockito.any(Integer.class), Mockito.any(Integer.class),
                Mockito.any(String.class))).thenReturn(Optional.of(new Course(0)));

        mockMvc.perform(TestUtils.patchForm(courseEditDto, "/courses/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("courseEditDto", "majorName"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performEditCourse_ifMajorWithNameFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(courseService.findByYearOfStudyAndAcademicYearAndMajorName(Mockito.any(Integer.class), Mockito.any(Integer.class),
                Mockito.any(String.class))).thenReturn(Optional.empty());
        Mockito.when(courseService.update(Mockito.eq(id), Mockito.any(CourseEditDto.class))).thenThrow(new MajorNotFoundException(courseEditDto.majorName()));

        mockMvc.perform(TestUtils.patchForm(courseEditDto, "/courses/{id}", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/edit"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("courseEditDto", "majorName"));

        Mockito.verify(courseService, Mockito.times(1)).update(Mockito.eq(id), Mockito.any(CourseEditDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performDeleteCourse_ifAdmin_shouldRedirect() throws Exception {
        Mockito.doNothing().when(courseService).deleteById(id);

        mockMvc.perform(MockMvcRequestBuilders.delete("/courses/{id}", id)
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/courses"));

        Mockito.verify(courseService, Mockito.times(1)).deleteById(id);
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getCoursePageWithDisciplines_ifCourseWithIdDoesExist_shouldReturnViewWithAttributes(String authority) throws Exception {
        Discipline discipline = new Discipline("DN1");

        Page<Discipline> disciplinePage = new PageImpl<>(List.of(discipline));

        Mockito.when(courseService.getById(Mockito.any(Integer.class))).thenReturn(course);
        Mockito.when(disciplinePaginationService.findAll(Mockito.any(), Mockito.any())).thenReturn(disciplinePage);

        mockMvc.perform(MockMvcRequestBuilders.get("/courses/{id}/disciplines", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/courseWithDisciplines"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("course", "disciplines", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("course", course));

        Mockito.verify(courseService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(disciplinePaginationService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getCoursePageWithDisciplines_ifCourseWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(courseService.getById(Mockito.any(Integer.class))).thenThrow(CourseNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/courses/{id}/disciplines", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(courseService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getCoursePageWithGroups_ifCourseWithIdDoesExist_shouldReturnViewWithAttributes(String authority) throws Exception {
        Group group = new Group("G1", 1);
        group.setId(1);
        group.setGroupType(GroupType.MAIN);

        Page<Group> groupPage = new PageImpl<>(List.of(group));

        Mockito.when(courseService.getById(Mockito.any(Integer.class))).thenReturn(course);
        Mockito.when(groupPaginationService.findAll(Mockito.any(), Mockito.any())).thenReturn(groupPage);

        mockMvc.perform(MockMvcRequestBuilders.get("/courses/{id}/groups", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/courseWithGroups"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("course", "groups", "paginationContainer"))
                .andExpect(MockMvcResultMatchers.model().attribute("course", course));

        Mockito.verify(courseService, Mockito.times(1)).getById(Mockito.any(Integer.class));
        Mockito.verify(groupPaginationService, Mockito.times(1)).findAll(Mockito.any(), Mockito.any());
    }

    @ParameterizedTest
    @CsvSource({"ADMIN", "STUFF"})
    void getCoursePageWithGroups_ifCourseWithIdDoesNotExist_shouldReturnNotFoundPage(String authority) throws Exception {
        Mockito.when(courseService.getById(Mockito.any(Integer.class))).thenThrow(CourseNotFoundException.class);

        mockMvc.perform(MockMvcRequestBuilders.get("/courses/{id}/groups", id)
                        .with(SecurityMockMvcRequestPostProcessors.user("testUser")
                                .authorities(new SimpleGrantedAuthority(authority))))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.view().name("/error/404"));

        Mockito.verify(courseService, Mockito.times(1)).getById(Mockito.any(Integer.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getAddingDisciplinePage_ifAdmin_shouldReturnViewWithAttributes() throws Exception {
        courseDisciplineDto = new CourseDisciplineDto(id, null);

        mockMvc.perform(MockMvcRequestBuilders.get("/courses/{id}/add-discipline", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/addDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("courseDisciplineDto"))
                .andExpect(MockMvcResultMatchers.model().attribute("courseDisciplineDto", courseDisciplineDto));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performAddDiscipline_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(courseService.addDiscipline(Mockito.any(CourseDisciplineDto.class))).thenReturn(course);

        mockMvc.perform(TestUtils.postForm(courseDisciplineDto, "/courses/add-discipline"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/courses/{id}", courseDisciplineDto.courseId()));

        Mockito.verify(courseService, Mockito.times(1)).addDiscipline(Mockito.any(CourseDisciplineDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performAddDiscipline_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/courses/add-discipline")
                        .param("courseId", "")
                        .param("disciplineId", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/addDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("courseDisciplineDto", "courseId", "disciplineId"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performAddDiscipline_ifCourseWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(courseService.addDiscipline(Mockito.any(CourseDisciplineDto.class))).thenThrow(new CourseNotFoundException("Course Not Found"));

        mockMvc.perform(TestUtils.postForm(courseDisciplineDto, "/courses/add-discipline"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/addDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("courseDisciplineDto", "courseId"));

        Mockito.verify(courseService, Mockito.times(1)).addDiscipline(Mockito.any(CourseDisciplineDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performAddDiscipline_ifDisciplineWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(courseService.addDiscipline(Mockito.any(CourseDisciplineDto.class))).thenThrow(new DisciplineNotFoundException("Discipline Not Found"));

        mockMvc.perform(TestUtils.postForm(courseDisciplineDto, "/courses/add-discipline"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/addDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("courseDisciplineDto", "disciplineId"));

        Mockito.verify(courseService, Mockito.times(1)).addDiscipline(Mockito.any(CourseDisciplineDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getRemoveDisciplinePage_ifAdmin_shouldReturnViewWithAttributes() throws Exception {
        courseDisciplineDto = new CourseDisciplineDto(id, null);

        mockMvc.perform(MockMvcRequestBuilders.get("/courses/{id}/remove-discipline", id))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/removeDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("courseDisciplineDto"))
                .andExpect(MockMvcResultMatchers.model().attribute("courseDisciplineDto", courseDisciplineDto));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performRemoveDiscipline_ifDtoIsCorrect_shouldRedirect() throws Exception {
        Mockito.when(courseService.removeDiscipline(Mockito.any(CourseDisciplineDto.class))).thenReturn(course);

        mockMvc.perform(TestUtils.postForm(courseDisciplineDto, "/courses/remove-discipline"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrlTemplate("/courses/{id}", courseDisciplineDto.courseId()));

        Mockito.verify(courseService, Mockito.times(1)).removeDiscipline(Mockito.any(CourseDisciplineDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performRemoveDiscipline_ifDtoHasErrors_shouldReturnViewWithErrorAttributes() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/courses/remove-discipline")
                        .param("courseId", "")
                        .param("disciplineId", "")
                        .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/removeDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("courseDisciplineDto", "courseId", "disciplineId"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performRemoveDiscipline_ifCourseWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(courseService.removeDiscipline(Mockito.any(CourseDisciplineDto.class))).thenThrow(new CourseNotFoundException("Course Not Found"));

        mockMvc.perform(TestUtils.postForm(courseDisciplineDto, "/courses/remove-discipline"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/removeDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("courseDisciplineDto", "courseId"));

        Mockito.verify(courseService, Mockito.times(1)).removeDiscipline(Mockito.any(CourseDisciplineDto.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void performRemoveDiscipline_ifDisciplineWithIdFromDtoDoesNotExist_shouldReturnViewWithErrorAttributes() throws Exception {
        Mockito.when(courseService.removeDiscipline(Mockito.any(CourseDisciplineDto.class))).thenThrow(new DisciplineNotFoundException("Discipline Not Found"));

        mockMvc.perform(TestUtils.postForm(courseDisciplineDto, "/courses/remove-discipline"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("/courses/removeDiscipline"))
                .andExpect(MockMvcResultMatchers.model().attributeHasFieldErrors("courseDisciplineDto", "disciplineId"));

        Mockito.verify(courseService, Mockito.times(1)).removeDiscipline(Mockito.any(CourseDisciplineDto.class));
    }
}
