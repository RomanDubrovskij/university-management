package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import com.foxminded.foxstudent108237.university_cms.domain.models.ScheduleItem;
import com.foxminded.foxstudent108237.university_cms.domain.models.Teacher;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.discipline.DisciplineFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher.TeacherCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher.TeacherDisciplineDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.teacher.TeacherFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.view.PaginationContainer;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.PersonDetails;
import com.foxminded.foxstudent108237.university_cms.domain.services.PaginationService;
import com.foxminded.foxstudent108237.university_cms.domain.services.TeacherService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.DisciplineNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.PersonNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.TeacherNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.SecurityService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.orders.DefaultValidationOrder;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.ScheduleItemSpecifications;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/teachers")
public class TeacherController {
    private final TeacherService teacherService;
    private final PaginationService<Discipline> disciplinePaginationService;
    private final PaginationService<ScheduleItem> scheduleItemPaginationService;
    private final SecurityService securityService;

    @Autowired
    public TeacherController(TeacherService teacherService,
                             PaginationService<Discipline> disciplinePaginationService,
                             PaginationService<ScheduleItem> scheduleItemPaginationService, SecurityService securityService) {
        this.teacherService = teacherService;
        this.disciplinePaginationService = disciplinePaginationService;
        this.scheduleItemPaginationService = scheduleItemPaginationService;
        this.securityService = securityService;
    }

    @GetMapping
    public String teachersPage(@ModelAttribute("filter") TeacherFilter filter,
                               @PageableDefault(sort = "id") Pageable pageable, Model model) {
        Page<Teacher> teacherPage = teacherService.findAll(filter.toSpecification(), pageable);

        model.addAttribute("teachers", teacherPage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(teacherPage));

        return "/teachers/all";
    }

    @GetMapping("/{id}")
    public String getTeacherPage(@PathVariable("id") Integer id, Model model,
                                 @AuthenticationPrincipal PersonDetails personDetails) {
        Teacher teacher = teacherService.getById(id);

        securityService.canAccessPerson(teacher.getPerson().getId(), personDetails);

        model.addAttribute("teacher", teacher);

        return "/teachers/teacher";
    }

    @GetMapping("/new")
    public String getTeacherCreatePage(@ModelAttribute("teacherCreateDto") TeacherCreateDto teacherCreateDto) {
        return "/teachers/new";
    }

    @PostMapping
    public String performCreateTeacher(@ModelAttribute("teacherCreateDto") @Validated(DefaultValidationOrder.class)
                                       TeacherCreateDto teacherCreateDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/teachers/new";
        }

        try {
            teacherService.createTeacher(teacherCreateDto);

            return "redirect:/teachers";
        } catch (PersonNotFoundException personNotFoundException) {
            bindingResult.rejectValue("username", "", "Person with username: %s does not exist"
                    .formatted(teacherCreateDto.username()));
            return "/teachers/new";
        }
    }

    @DeleteMapping("/{id}")
    public String performDeleteTeacher(@PathVariable("id") Integer id) {
        teacherService.deleteById(id);

        return "redirect:/teachers";
    }

    @GetMapping("/{teacherId}/disciplines")
    public String getTeacherPageWithDisciplines(@PathVariable("teacherId") Integer teacherId,
                                                @ModelAttribute("filter") DisciplineFilter filter,
                                                @PageableDefault(sort = "id") Pageable pageable,
                                                Model model, @AuthenticationPrincipal PersonDetails personDetails) {
        Teacher teacher = teacherService.getById(teacherId);

        securityService.canAccessPerson(teacher.getPerson().getId(), personDetails);

        model.addAttribute("teacher", teacher);

        Specification<Discipline> specification = filter.toSpecification(((root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("teachers").get("id"), teacherId)));

        Page<Discipline> disciplinePage = disciplinePaginationService.findAll(specification, pageable);

        model.addAttribute("disciplines", disciplinePage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(disciplinePage));

        return "/teachers/teacherWithDisciplines";
    }

    @GetMapping("/{id}/add-discipline")
    public String getAddingDisciplinePage(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("teacherDisciplineDto", new TeacherDisciplineDto(id, null));

        return "/teachers/addDiscipline";
    }

    @PostMapping("/add-discipline")
    public String performAddDiscipline(@ModelAttribute("teacherDisciplineDto") @Valid TeacherDisciplineDto teacherDisciplineDto,
                                       BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/teachers/addDiscipline";
        }

        try {
            teacherService.addDiscipline(teacherDisciplineDto);

            return "redirect:/teachers/" + teacherDisciplineDto.teacherId();
        } catch (TeacherNotFoundException teacherNotFoundException) {
            bindingResult.rejectValue("teacherId", "", teacherNotFoundException.getMessage());
        } catch (DisciplineNotFoundException disciplineNotFoundException) {
            bindingResult.rejectValue("disciplineId", "", disciplineNotFoundException.getMessage());
        }

        return "/teachers/addDiscipline";
    }

    @GetMapping("/{id}/remove-discipline")
    public String getRemoveDisciplinePage(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("teacherDisciplineDto", new TeacherDisciplineDto(id, null));

        return "/teachers/removeDiscipline";
    }

    @PostMapping("/remove-discipline")
    public String performRemoveDiscipline(@ModelAttribute("teacherDisciplineDto") @Valid TeacherDisciplineDto teacherDisciplineDto,
                                       BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/teachers/removeDiscipline";
        }

        try {
            teacherService.removeDiscipline(teacherDisciplineDto);

            return "redirect:/teachers/" + teacherDisciplineDto.teacherId();
        } catch (TeacherNotFoundException teacherNotFoundException) {
            bindingResult.rejectValue("teacherId", "", teacherNotFoundException.getMessage());
        } catch (DisciplineNotFoundException disciplineNotFoundException) {
            bindingResult.rejectValue("disciplineId", "", disciplineNotFoundException.getMessage());
        }

        return "/teachers/removeDiscipline";
    }


    @GetMapping("/{teacherId}/schedules")
    public String getSchedulePageForTeacher(@PathVariable("teacherId") Integer teacherId,
                                            @ModelAttribute("filter") ScheduleItemFilter filter,
                                            @PageableDefault(sort = "start") Pageable pageable,
                                            Model model, @AuthenticationPrincipal PersonDetails personDetails) {
        Teacher teacher = teacherService.getById(teacherId);

        securityService.canAccessPerson(teacher.getPerson().getId(), personDetails);

        model.addAttribute("teacher", teacher);

        Page<ScheduleItem> scheduleItemPage = scheduleItemPaginationService.findAll(
                filter.toSpecification(ScheduleItemSpecifications.hasTeacherId(teacherId)), pageable
        );

        model.addAttribute("scheduleItems", scheduleItemPage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(scheduleItemPage));

        return "/teachers/teacherWithSchedule";
    }
}