package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.MajorMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import com.foxminded.foxstudent108237.university_cms.domain.models.Major;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.course.CourseFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.major.MajorCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.major.MajorEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.major.MajorFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.view.PaginationContainer;
import com.foxminded.foxstudent108237.university_cms.domain.services.MajorService;
import com.foxminded.foxstudent108237.university_cms.domain.services.PaginationService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.orders.DefaultValidationOrder;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.CourseSpecifications;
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
@RequestMapping("/majors")
public class MajorController {

    private final MajorService majorService;
    private final PaginationService<Course> coursePaginationService;
    private final MajorMapper majorMapper;

    @Autowired
    public MajorController(MajorService majorService, PaginationService<Course> coursePaginationService, MajorMapper majorMapper) {
        this.majorService = majorService;
        this.coursePaginationService = coursePaginationService;
        this.majorMapper = majorMapper;
    }

    @GetMapping
    public String getMajorsPage(@ModelAttribute("filter") MajorFilter filter,
                                @PageableDefault(sort = "id") Pageable pageable, Model model) {
        Page<Major> majorPage = majorService.findAll(filter.toSpecification(), pageable);

        model.addAttribute("majors", majorPage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(majorPage));

        return "/majors/all";
    }

    @GetMapping("/{id}")
    public String getMajorPage(@PathVariable("id") Integer id, Model model) {
        Major major = majorService.getById(id);

        model.addAttribute("major", major);

        return "/majors/major";
    }

    @GetMapping("/new")
    public String getMajorCreatePage(@ModelAttribute("majorCreateDto") MajorCreateDto majorCreateDto) {
        return "/majors/new";
    }

    @PostMapping
    public String performCreateMajor(@ModelAttribute("majorCreateDto") @Validated(DefaultValidationOrder.class)
                                     MajorCreateDto majorCreateDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/majors/new";
        }

        majorService.save(majorMapper.toMajorFromCreateDto(majorCreateDto));

        return "redirect:/majors";
    }

    @GetMapping("/{id}/edit")
    public String getMajorEditPage(@PathVariable("id") Integer id, Model model) {
        Major major = majorService.getById(id);

        model.addAttribute("majorEditDto", majorMapper.toMajorEditDto(major));

        return "/majors/edit";
    }

    @PatchMapping("/{id}")
    public String performEditMajor(@PathVariable("id") Integer id,
                                   @ModelAttribute("majorEditDto") @Validated(DefaultValidationOrder.class)
                                   MajorEditDto majorEditDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/majors/edit";
        }

        majorService.update(id, majorEditDto);

        return "redirect:/majors/" + id;
    }

    @DeleteMapping("/{id}")
    public String performDeleteMajor(@PathVariable("id") Integer id) {
        majorService.deleteById(id);

        return "redirect:/majors";
    }

    @GetMapping("/{majorId}/courses")
    public String getMajorPageWithCourses(@PathVariable("majorId") Integer majorId,
                                          @ModelAttribute("filter") CourseFilter filter,
                                          @PageableDefault(sort = "id") Pageable pageable,
                                          Model model) {
        Major major = majorService.getById(majorId);

        model.addAttribute("major", major);

        Page<Course> coursePage = coursePaginationService.findAll(filter.toSpecification(CourseSpecifications.hasMajorById(majorId)), pageable);

        model.addAttribute("courses", coursePage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(coursePage));

        return "/majors/majorWithCourses";
    }
}
