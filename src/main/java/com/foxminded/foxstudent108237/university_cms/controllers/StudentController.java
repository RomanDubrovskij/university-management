package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.domain.models.Student;
import com.foxminded.foxstudent108237.university_cms.domain.models.StudentGroupMembership;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.student.StudentCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.student.StudentFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.view.PaginationContainer;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.PersonDetails;
import com.foxminded.foxstudent108237.university_cms.domain.services.PaginationService;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.PersonNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.SecurityService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.orders.DefaultValidationOrder;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.MembershipSpecifications;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/students")
public class StudentController {
    private final StudentService studentService;
    private final PaginationService<StudentGroupMembership> membershipPaginationService;
    private final SecurityService securityService;

    @Autowired
    public StudentController(StudentService studentService, PaginationService<StudentGroupMembership> membershipPaginationService,
                             SecurityService securityService) {
        this.studentService = studentService;
        this.membershipPaginationService = membershipPaginationService;
        this.securityService = securityService;
    }

    @GetMapping
    public String getStudentsPage(@ModelAttribute("filter") StudentFilter filter,
                                  @PageableDefault(sort = "id") Pageable pageable, Model model) {
        Page<Student> studentPage = studentService.findAll(filter.toSpecification(), pageable);

        model.addAttribute("students", studentPage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(studentPage));

        return "/students/all";
    }

    @GetMapping("/{id}")
    public String getStudentPage(@PathVariable("id") Integer id, Model model,
                                 @AuthenticationPrincipal PersonDetails personDetails) {
        Student student = studentService.getById(id);

        securityService.canAccessPerson(student.getPerson().getId(), personDetails);

        model.addAttribute("student", student);

        return "/students/student";
    }

    @GetMapping("/new")
    public String getStudentCreatePage(@ModelAttribute("studentCreateDto") StudentCreateDto studentCreateDto) {
        return "/students/new";
    }

    @PostMapping
    public String performCreateStudent(@ModelAttribute("studentCreateDto") @Validated(DefaultValidationOrder.class)
                                       StudentCreateDto studentCreateDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/students/new";
        }

        try {
            studentService.createStudent(studentCreateDto);

            return "redirect:/students";
        } catch (PersonNotFoundException personNotFoundException) {
            bindingResult.rejectValue("username", "", "Person with username: %s does not exist"
                    .formatted(studentCreateDto.username()));
            return "/students/new";
        }
    }

    @DeleteMapping("/{id}")
    public String performDeleteStudent(@PathVariable("id") Integer id) {
        studentService.deleteById(id);

        return "redirect:/students";
    }

    @GetMapping("/{studentId}/groups")
    public String getStudentPageWithGroups(@PathVariable("studentId") Integer studentId,
                                           @ModelAttribute("filter") MembershipFilter filter,
                                           @PageableDefault(sort = "id") Pageable pageable,
                                           Model model, @AuthenticationPrincipal PersonDetails personDetails) {
        Student student = studentService.getById(studentId);

        securityService.canAccessPerson(student.getPerson().getId(), personDetails);

        model.addAttribute("student", student);

        Page<StudentGroupMembership> membershipPage = membershipPaginationService.findAll(
                filter.toSpecification(MembershipSpecifications.hasStudentId(studentId)), pageable
        );

        model.addAttribute("memberships", membershipPage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(membershipPage));

        return "/students/studentWithGroups";
    }
}
