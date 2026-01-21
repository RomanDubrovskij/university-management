package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.Student;
import com.foxminded.foxstudent108237.university_cms.domain.models.Teacher;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.PersonDetails;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String homePage() {
        return "index";
    }

    @GetMapping("/profile")
    public String getProfilePage(Authentication authentication) {
        Person person = ((PersonDetails) authentication.getPrincipal()).person();

        return "redirect:/people/" + person.getId();
    }

    @GetMapping("/student/groups")
    public String getGroupsForStudent(Authentication authentication) {
        Person person = ((PersonDetails) authentication.getPrincipal()).person();

        Student student = person.getStudent();

        return "redirect:/students/%d/groups".formatted(student.getId());
    }

    @GetMapping("/teacher/schedules")
    public String getSchedulesForTeacher(Authentication authentication) {
        Person person = ((PersonDetails) authentication.getPrincipal()).person();

        Teacher teacher = person.getTeacher();

        return "redirect:/teachers/%d/schedules".formatted(teacher.getId());
    }

    @GetMapping("/teacher/disciplines")
    public String getDisciplinesForTeacher(Authentication authentication) {
        Person person = ((PersonDetails) authentication.getPrincipal()).person();

        Teacher teacher = person.getTeacher();

        return "redirect:/teachers/%d/disciplines".formatted(teacher.getId());
    }
}
