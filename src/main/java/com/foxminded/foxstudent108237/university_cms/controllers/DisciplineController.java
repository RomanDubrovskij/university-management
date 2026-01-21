package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.DisciplineMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.Teacher;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline.DisciplineCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline.DisciplineDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline.DisciplineFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher.TeacherFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.view.PaginationContainer;
import com.foxminded.foxstudent108237.university_cms.domain.services.DisciplineService;
import com.foxminded.foxstudent108237.university_cms.domain.services.PaginationService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.orders.DefaultValidationOrder;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.CourseSpecifications;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.TeacherSpecifications;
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
@RequestMapping("/disciplines")
public class DisciplineController {

    private final DisciplineService disciplineService;
    private final PaginationService<Course> coursePaginationService;
    private final PaginationService<Teacher> teacherPaginationService;
    private final DisciplineMapper disciplineMapper;

    @Autowired
    public DisciplineController(DisciplineService disciplineService, PaginationService<Course> coursePaginationService, PaginationService<Teacher> teacherPaginationService, DisciplineMapper disciplineMapper) {
        this.disciplineService = disciplineService;
        this.coursePaginationService = coursePaginationService;
        this.teacherPaginationService = teacherPaginationService;
        this.disciplineMapper = disciplineMapper;
    }

    @GetMapping
    public String getDisciplinesPage(@ModelAttribute("filter") DisciplineFilter filter,
                                     @PageableDefault(sort = "id") Pageable pageable, Model model) {
        Page<Discipline> disciplinePage = disciplineService.findAll(filter.toSpecification(), pageable);

        model.addAttribute("disciplines", disciplinePage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(disciplinePage));

        return "/disciplines/all";
    }

    @GetMapping("/{id}")
    public String getDisciplinePage(@PathVariable("id") Integer id, Model model) {
        Discipline discipline = disciplineService.getById(id);

        model.addAttribute("discipline", discipline);

        return "/disciplines/discipline";
    }

    @GetMapping("/new")
    public String getDisciplineCreatePage(@ModelAttribute("disciplineCreateDto") DisciplineCreateDto disciplineCreateDto) {
        return "/disciplines/new";
    }

    @PostMapping
    public String performCreateDiscipline(@ModelAttribute("disciplineCreateDto") @Validated(DefaultValidationOrder.class)
                                          DisciplineCreateDto disciplineCreateDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/disciplines/new";
        }

        disciplineService.save(disciplineMapper.toDisciplineFromCreateDto(disciplineCreateDto));

        return "redirect:/disciplines";
    }

    @GetMapping("/{id}/edit")
    public String getDisciplineEditPage(@PathVariable("id") Integer id, Model model) {
        Discipline discipline = disciplineService.getById(id);

        model.addAttribute("disciplineDto", disciplineMapper.toDisciplineDto(discipline));

        return "/disciplines/edit";
    }

    @PatchMapping("/{id}")
    public String performEditDiscipline(@PathVariable("id") Integer id,
                                        @ModelAttribute("disciplineDto") @Validated(DefaultValidationOrder.class)
                                        DisciplineDto disciplineDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/disciplines/edit";
        }

        disciplineService.update(id, disciplineDto);

        return "redirect:/disciplines/" + id;
    }

    @DeleteMapping("/{id}")
    public String performDeleteDiscipline(@PathVariable("id") Integer id) {
        disciplineService.deleteById(id);

        return "redirect:/disciplines";
    }

    @GetMapping("/{disciplineId}/courses")
    public String getDisciplinePageWithCourses(@PathVariable("disciplineId") Integer disciplineId,
                                               @ModelAttribute("filter") CourseFilter filter,
                                               @PageableDefault(sort = "id") Pageable pageable, Model model) {
        Discipline discipline = disciplineService.getById(disciplineId);

        model.addAttribute("discipline", discipline);

        Page<Course> coursePage = coursePaginationService.findAll(
                filter.toSpecification(CourseSpecifications.hasDisciplinesById(disciplineId)), pageable
        );

        model.addAttribute("courses", coursePage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(coursePage));

        return "/disciplines/disciplineWithCourses";
    }

    @GetMapping("/{disciplineId}/teachers")
    public String getDisciplinePageWithTeachers(@PathVariable("disciplineId") Integer disciplineId,
                                                @ModelAttribute("filter") TeacherFilter filter,
                                                @PageableDefault(sort = "id") Pageable pageable, Model model) {
        Discipline discipline = disciplineService.getById(disciplineId);

        model.addAttribute("discipline", discipline);

        Page<Teacher> teacherPage = teacherPaginationService.findAll(
                filter.toSpecification(TeacherSpecifications.hasDisciplineId(disciplineId)), pageable
        );

        model.addAttribute("teachers", teacherPage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(teacherPage));

        return "/disciplines/disciplineWithTeachers";
    }
}
