package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.CourseMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseDisciplineDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline.DisciplineFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.view.PaginationContainer;
import com.foxminded.foxstudent108237.university_cms.domain.services.CourseService;
import com.foxminded.foxstudent108237.university_cms.domain.services.PaginationService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.CourseNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.DisciplineNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.MajorNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.validation.orders.DefaultValidationOrder;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.DisciplineSpecifications;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.GroupSpecifications;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;
    private final PaginationService<Discipline> disciplinePaginationService;
    private final PaginationService<Group> groupPaginationService;
    private final CourseMapper courseMapper;

    @Autowired
    public CourseController(CourseService courseService, PaginationService<Discipline> disciplinePaginationService,
                            PaginationService<Group> groupPaginationService, CourseMapper courseMapper) {
        this.courseService = courseService;
        this.disciplinePaginationService = disciplinePaginationService;
        this.groupPaginationService = groupPaginationService;
        this.courseMapper = courseMapper;
    }

    @GetMapping
    public String getCoursesPage(@ModelAttribute("filter") CourseFilter filter,
                                 @PageableDefault(sort = "id") Pageable pageable, Model model) {
        Page<Course> coursePage = courseService.findAll(filter.toSpecification(), pageable);

        model.addAttribute("courses", coursePage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(coursePage));

        return "/courses/all";
    }

    @GetMapping("/{id}")
    public String getCoursePage(@PathVariable("id") Integer id, Model model) {
        Course course = courseService.getById(id);

        model.addAttribute("course", course);

        return "/courses/course";
    }

    @GetMapping("/new")
    public String getCourseCreatePage(@ModelAttribute("courseCreateDto") CourseCreateDto courseCreateDto) {
        return "/courses/new";
    }

    @PostMapping
    public String performCreateCourse(@ModelAttribute("courseCreateDto") @Validated(DefaultValidationOrder.class)
                                      CourseCreateDto courseCreateDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/courses/new";
        }

        try {
            courseService.createCourse(courseCreateDto);

            return "redirect:/courses";
        } catch (MajorNotFoundException e) {
            bindingResult.rejectValue("majorName", "", "Major with name: %s does not exist"
                    .formatted(courseCreateDto.majorName()));
            return "/courses/new";
        }
    }

    @GetMapping("/{id}/edit")
    public String getCourseEditPage(@PathVariable("id") Integer id, Model model) {
        Course course = courseService.getById(id);

        CourseEditDto courseEditDto = courseMapper.toCourseEditDto(course);

        model.addAttribute("courseEditDto", courseEditDto);

        return "/courses/edit";
    }

    @PatchMapping("/{id}")
    public String performEditCourse(@PathVariable("id") Integer id,
                                    @ModelAttribute("courseEditDto") @Validated(DefaultValidationOrder.class) CourseEditDto courseEditDto,
                                    BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/courses/edit";
        }

        try {
            courseService.update(id, courseEditDto);

            return "redirect:/courses/" + id;
        } catch (MajorNotFoundException e) {
            bindingResult.rejectValue("majorName", "", "Major with name: %s does not exist"
                    .formatted(courseEditDto.majorName()));
            return "/courses/edit";
        }
    }

    @DeleteMapping("/{id}")
    public String performDeleteCourse(@PathVariable("id") Integer id) {
        courseService.deleteById(id);

        return "redirect:/courses";
    }

    @GetMapping("/{courseId}/disciplines")
    public String getCoursePageWithDisciplines(@PathVariable("courseId") Integer courseId,
                                               @ModelAttribute("filter") DisciplineFilter filter,
                                               @PageableDefault(sort = "id") Pageable pageable, Model model) {
        Course course = courseService.getById(courseId);

        model.addAttribute("course", course);

        Page<Discipline> disciplinePage = disciplinePaginationService.findAll(
                filter.toSpecification(DisciplineSpecifications.hasCourseId(courseId)), pageable
        );

        model.addAttribute("disciplines", disciplinePage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(disciplinePage));

        return "/courses/courseWithDisciplines";
    }

    @GetMapping("/{courseId}/groups")
    public String getCoursePageWithGroups(@PathVariable("courseId") Integer courseId,
                                          @ModelAttribute("filter") GroupFilter filter,
                                          @PageableDefault(sort = "id") Pageable pageable, Model model) {
        Course course = courseService.getById(courseId);

        model.addAttribute("course", course);

        Page<Group> groupPage = groupPaginationService.findAll(
                filter.toSpecification(GroupSpecifications.hasCourseId(courseId)), pageable
        );

        model.addAttribute("groups", groupPage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(groupPage));

        return "/courses/courseWithGroups";
    }

    @GetMapping("/{id}/add-discipline")
    public String getAddingDisciplinePage(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("courseDisciplineDto", new CourseDisciplineDto(id, null));

        return "/courses/addDiscipline";
    }

    @PostMapping("/add-discipline")
    public String performAddDiscipline(@ModelAttribute("courseDisciplineDto") @Valid CourseDisciplineDto courseDisciplineDto,
                                       BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/courses/addDiscipline";
        }

        try {
            courseService.addDiscipline(courseDisciplineDto);

            return "redirect:/courses/" + courseDisciplineDto.courseId();
        } catch (CourseNotFoundException courseNotFoundException) {
            bindingResult.rejectValue("courseId", "", courseNotFoundException.getMessage());
        } catch (DisciplineNotFoundException disciplineNotFoundException) {
            bindingResult.rejectValue("disciplineId", "", disciplineNotFoundException.getMessage());
        }

        return "/courses/addDiscipline";
    }

    @GetMapping("/{id}/remove-discipline")
    public String getRemoveDisciplinePage(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("courseDisciplineDto", new CourseDisciplineDto(id, null));

        return "/courses/removeDiscipline";
    }

    @PostMapping("/remove-discipline")
    public String performRemoveDiscipline(@ModelAttribute("courseDisciplineDto") @Valid CourseDisciplineDto courseDisciplineDto,
                                       BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/courses/removeDiscipline";
        }

        try {
            courseService.removeDiscipline(courseDisciplineDto);

            return "redirect:/courses/" + courseDisciplineDto.courseId();
        } catch (CourseNotFoundException courseNotFoundException) {
            bindingResult.rejectValue("courseId", "", courseNotFoundException.getMessage());
        } catch (DisciplineNotFoundException disciplineNotFoundException) {
            bindingResult.rejectValue("disciplineId", "", disciplineNotFoundException.getMessage());
        }

        return "/courses/removeDiscipline";
    }
}
