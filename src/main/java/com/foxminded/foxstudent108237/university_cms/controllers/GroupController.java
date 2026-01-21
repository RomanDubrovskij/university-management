package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.GroupMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
import com.foxminded.foxstudent108237.university_cms.domain.models.Schedule;
import com.foxminded.foxstudent108237.university_cms.domain.models.StudentGroupMembership;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.group.GroupFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.view.PaginationContainer;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.PersonDetails;
import com.foxminded.foxstudent108237.university_cms.domain.services.GroupService;
import com.foxminded.foxstudent108237.university_cms.domain.services.PaginationService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.CourseNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.SecurityService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.orders.DefaultValidationOrder;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.MembershipSpecifications;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.ScheduleSpecifications;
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
@RequestMapping("/groups")
public class GroupController {

    private final GroupService groupService;
    private final PaginationService<Schedule> schedulePaginationService;
    private final PaginationService<StudentGroupMembership> membershipPaginationService;
    private final GroupMapper groupMapper;
    private final SecurityService securityService;

    @Autowired
    public GroupController(GroupService groupService, PaginationService<Schedule> schedulePaginationService,
                           PaginationService<StudentGroupMembership> membershipPaginationService,
                           GroupMapper groupMapper, SecurityService securityService) {
        this.groupService = groupService;
        this.schedulePaginationService = schedulePaginationService;
        this.membershipPaginationService = membershipPaginationService;
        this.groupMapper = groupMapper;
        this.securityService = securityService;
    }

    @GetMapping
    public String getGroupsPage(@ModelAttribute("filter") GroupFilter filter,
                                @PageableDefault(sort = "id") Pageable pageable, Model model) {
        Page<Group> groupPage = groupService.findAll(filter.toSpecification(), pageable);

        model.addAttribute("groups", groupPage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(groupPage));

        return "/groups/all";
    }

    @GetMapping("/{id}")
    public String getGroupPage(@PathVariable("id") Integer id, Model model, @AuthenticationPrincipal PersonDetails personDetails) {
        Group group = groupService.getById(id);

        securityService.canAccessGroup(group.getId(), personDetails);

        model.addAttribute("group", group);

        return "/groups/group";
    }

    @GetMapping("/new")
    public String getGroupCreatePage(@ModelAttribute("groupCreateDto") GroupCreateDto groupCreateDto) {
        return "/groups/new";
    }

    @PostMapping
    public String performCreateGroup(@ModelAttribute("groupCreateDto") @Validated(DefaultValidationOrder.class)
                                     GroupCreateDto groupCreateDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/groups/new";
        }

        try {
            groupService.createGroup(groupCreateDto);

            return "redirect:/groups";
        } catch (CourseNotFoundException courseNotFoundException) {
            bindingResult.rejectValue("courseId", "", "Course with id: %s does not exist"
                    .formatted(groupCreateDto.courseId()));
            return "/groups/new";
        }
    }

    @GetMapping("/{id}/edit")
    public String getGroupEditPage(@PathVariable("id") Integer id, Model model) {
        Group group = groupService.getById(id);

        GroupEditDto groupEditDto = groupMapper.toGroupEditDto(group);

        model.addAttribute("groupEditDto", groupEditDto);

        return "/groups/edit";
    }

    @PatchMapping("/{id}")
    public String performEditGroup(@PathVariable("id") Integer id,
                                   @ModelAttribute("groupEditDto") @Validated(DefaultValidationOrder.class)
                                   GroupEditDto groupEditDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/groups/edit";
        }

        try {
            groupService.update(id, groupEditDto);

            return "redirect:/groups/" + id;
        } catch (CourseNotFoundException courseNotFoundException) {
            bindingResult.rejectValue("courseId", "", "Course with id: %s does not exist"
                    .formatted(groupEditDto.courseId()));
            return "/groups/edit";
        }
    }

    @DeleteMapping("/{id}")
    public String performDeleteGroup(@PathVariable("id") Integer id) {
        groupService.deleteById(id);

        return "redirect:/groups";
    }

    @GetMapping("/{groupId}/students")
    public String getGroupPageWithStudents(@PathVariable("groupId") Integer groupId,
                                           @ModelAttribute("filter") MembershipFilter filter,
                                           @PageableDefault(sort = "id") Pageable pageable,
                                           Model model, @AuthenticationPrincipal PersonDetails personDetails) {
        Group group = groupService.getById(groupId);

        securityService.canAccessGroup(group.getId(), personDetails);

        model.addAttribute("group", group);

        Page<StudentGroupMembership> membershipPage = membershipPaginationService.findAll(
                filter.toSpecification(MembershipSpecifications.hasGroupId(groupId)), pageable
        );

        model.addAttribute("memberships", membershipPage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(membershipPage));

        return "/groups/groupWithStudents";
    }

    @GetMapping("/{id}/enroll")
    public String getEnrollStudentPage(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("membershipCreateDto", new MembershipCreateDto(id, null, null));

        return "/memberships/new";
    }

    @GetMapping("/{groupId}/schedules")
    public String getSchedulePageForGroup(@PathVariable("groupId") Integer groupId,
                                          @ModelAttribute("filter") ScheduleFilter filter,
                                          @PageableDefault(sort = "id") Pageable pageable,
                                          Model model, @AuthenticationPrincipal PersonDetails personDetails) {
        Group group = groupService.getById(groupId);

        securityService.canAccessGroup(group.getId(), personDetails);

        model.addAttribute("group", group);

        Page<Schedule> schedulePage = schedulePaginationService.findAll(filter.toSpecification(ScheduleSpecifications.hasGroupId(groupId)),
                pageable);

        model.addAttribute("schedules", schedulePage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(schedulePage));

        return "/groups/groupWithSchedules";
    }
}
