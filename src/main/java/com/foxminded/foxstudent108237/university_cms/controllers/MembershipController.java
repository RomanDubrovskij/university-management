package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.MembershipMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.StudentGroupMembership;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.PersonDetails;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentGroupMembershipService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.GroupNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.StudentNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.SecurityService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.orders.DefaultValidationOrder;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/memberships")
public class MembershipController {

    private final StudentGroupMembershipService membershipService;
    private final MembershipMapper membershipMapper;
    private final SecurityService securityService;

    @Autowired
    public MembershipController(StudentGroupMembershipService membershipService, MembershipMapper membershipMapper,
                                SecurityService securityService) {
        this.membershipService = membershipService;
        this.membershipMapper = membershipMapper;
        this.securityService = securityService;
    }

    @GetMapping("/{id}")
    public String getMembershipPage(@PathVariable("id") Integer id, Model model,
                                    @AuthenticationPrincipal PersonDetails personDetails) {
        StudentGroupMembership membership = membershipService.getById(id);

        securityService.canAccessPerson(membership.getStudent().getPerson().getId(), personDetails);

        model.addAttribute("membership", membership);

        return "/memberships/membership";
    }

    @PostMapping
    public String performCreateMembership(@ModelAttribute("membershipCreateDto") @Validated(DefaultValidationOrder.class)
                                          MembershipCreateDto membershipCreateDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/memberships/new";
        }

        try {
            StudentGroupMembership membership = membershipService.createNewMembership(membershipCreateDto);

            return "redirect:/memberships/" + membership.getId();
        } catch (StudentNotFoundException studentNotFoundException) {
            bindingResult.rejectValue("studentUsername", "", "Student with username: %s does not exist"
                    .formatted(membershipCreateDto.studentUsername()));
            return "/memberships/new";
        } catch (GroupNotFoundException groupNotFoundException) {
            bindingResult.rejectValue("groupId", "", "Group with id: %s does not exist"
                    .formatted(membershipCreateDto.groupId()));
            return "/memberships/new";
        }
    }

    @GetMapping("/{id}/edit")
    public String getMembershipEditPage(@PathVariable("id") Integer id, Model model) {
        StudentGroupMembership membership = membershipService.getById(id);

        model.addAttribute("membershipEditDto", membershipMapper.toMembershipEditDto(membership));

        return "/memberships/edit";
    }

    @PatchMapping("/{id}")
    public String performEditMembership(@PathVariable("id") Integer id,
                                        @ModelAttribute("membershipEditDto") @Valid MembershipEditDto membershipEditDto,
                                        BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/memberships/edit";
        }

        membershipService.update(id, membershipEditDto);

        return "redirect:/memberships/" + id;
    }

    @DeleteMapping("/{id}")
    public String performDeleteMembership(@PathVariable("id") Integer id) {
        membershipService.deleteById(id);

        return "redirect:/groups";
    }
}
