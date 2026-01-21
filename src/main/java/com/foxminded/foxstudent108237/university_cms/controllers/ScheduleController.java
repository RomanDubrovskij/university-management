package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.ScheduleMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Schedule;
import com.foxminded.foxstudent108237.university_cms.domain.models.ScheduleItem;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.schedule.ScheduleFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.view.PaginationContainer;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.PersonDetails;
import com.foxminded.foxstudent108237.university_cms.domain.services.PaginationService;
import com.foxminded.foxstudent108237.university_cms.domain.services.ScheduleService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.GroupNotFoundException;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.SecurityService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.orders.DefaultValidationOrder;
import com.foxminded.foxstudent108237.university_cms.repositories.specifications.ScheduleItemSpecifications;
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
@RequestMapping("/schedules")
public class ScheduleController {
    private final ScheduleService scheduleService;
    private final ScheduleMapper scheduleMapper;
    private final PaginationService<ScheduleItem> scheduleItemPaginationService;
    private final SecurityService securityService;

    @Autowired
    public ScheduleController(ScheduleService scheduleService, ScheduleMapper scheduleMapper,
                              PaginationService<ScheduleItem> scheduleItemPaginationService, SecurityService securityService) {
        this.scheduleService = scheduleService;
        this.scheduleMapper = scheduleMapper;
        this.scheduleItemPaginationService = scheduleItemPaginationService;
        this.securityService = securityService;
    }

    @GetMapping
    public String getSchedulesPage(@ModelAttribute("filter") ScheduleFilter filter,
                                   @PageableDefault(sort = "id") Pageable pageable, Model model) {
        Page<Schedule> schedulePage = scheduleService.findAll(filter.toSpecification(), pageable);

        model.addAttribute("schedules", schedulePage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(schedulePage));

        return "/schedules/all";
    }

    @GetMapping("/{id}")
    public String getSchedulePage(@PathVariable("id") Integer id, Model model,
                                  @AuthenticationPrincipal PersonDetails personDetails) {
        Schedule schedule = scheduleService.getById(id);

        securityService.canAccessGroup(schedule.getGroup().getId(), personDetails);

        model.addAttribute("schedule", schedule);

        return "/schedules/schedule";
    }

    @GetMapping("/new")
    public String getScheduleCreatePage(@ModelAttribute("scheduleCreateDto") ScheduleCreateDto scheduleCreateDto) {
        return "/schedules/new";
    }

    @PostMapping
    public String performCreateSchedule(@ModelAttribute("scheduleCreateDto") @Validated(DefaultValidationOrder.class)
                                        ScheduleCreateDto scheduleCreateDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/schedules/new";
        }

        try {
            scheduleService.createSchedule(scheduleCreateDto);

            return "redirect:/schedules";
        } catch (GroupNotFoundException groupNotFoundException) {
            bindingResult.rejectValue("groupId", "", "Group with id: %s does not exist"
                    .formatted(scheduleCreateDto.groupId()));
            return "/schedules/new";
        }
    }

    @GetMapping("/{id}/edit")
    public String getScheduleEditPage(@PathVariable("id") Integer id, Model model) {
        Schedule schedule = scheduleService.getById(id);

        ScheduleEditDto scheduleEditDto = scheduleMapper.toScheduleEditDto(schedule);

        model.addAttribute("scheduleEditDto", scheduleEditDto);

        return "/schedules/edit";
    }

    @PatchMapping("/{id}")
    public String performEditSchedule(@PathVariable("id") Integer id,
                                      @ModelAttribute("scheduleEditDto") @Validated(DefaultValidationOrder.class)
                                      ScheduleEditDto scheduleEditDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/schedules/edit";
        }

        try {
            scheduleService.update(id, scheduleEditDto);

            return "redirect:/schedules/" + id;
        } catch (GroupNotFoundException groupNotFoundException) {
            bindingResult.rejectValue("groupId", "", "Group with id: %s does not exist"
                    .formatted(scheduleEditDto.groupId()));
            return "/schedules/edit";
        }
    }

    @DeleteMapping("/{id}")
    public String performDeleteSchedule(@PathVariable("id") Integer id) {
        scheduleService.deleteById(id);

        return "redirect:/schedules";
    }

    @GetMapping("/{scheduleId}/scheduleItems")
    public String getSchedulePageWithScheduleItems(@PathVariable("scheduleId") Integer scheduleId,
                                                   @ModelAttribute("filter") ScheduleItemFilter filter,
                                                   @PageableDefault(sort = "start") Pageable pageable, Model model,
                                                   @AuthenticationPrincipal PersonDetails personDetails) {
        Schedule schedule = scheduleService.getById(scheduleId);

        securityService.canAccessGroup(schedule.getGroup().getId(), personDetails);

        Page<ScheduleItem> scheduleItems = scheduleItemPaginationService.findAll(
                filter.toSpecification(ScheduleItemSpecifications.hasScheduleId(scheduleId)), pageable
        );

        model.addAttribute("schedule", schedule);
        model.addAttribute("scheduleItems", scheduleItems.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(scheduleItems));

        return "/schedules/scheduleWithScheduleItems";
    }

    @GetMapping("/{id}/new")
    public String getScheduleItemCreatePage(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("scheduleItemCreateDto", new ScheduleItemCreateDto(null, null,
                null, null, null, id, null, null));

        return "/scheduleItems/new";
    }
}
