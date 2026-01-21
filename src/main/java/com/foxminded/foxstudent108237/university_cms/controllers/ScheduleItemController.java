package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.ScheduleItemMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.ScheduleItem;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.scheduleItem.ScheduleItemEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.ScheduleItemService;
import com.foxminded.foxstudent108237.university_cms.domain.services.exceptions.*;
import com.foxminded.foxstudent108237.university_cms.domain.validation.orders.DefaultValidationOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/scheduleItems")
public class ScheduleItemController {

    private final ScheduleItemService scheduleItemService;
    private final ScheduleItemMapper scheduleItemMapper;

    @Autowired
    public ScheduleItemController(ScheduleItemService scheduleItemService, ScheduleItemMapper scheduleItemMapper) {
        this.scheduleItemService = scheduleItemService;
        this.scheduleItemMapper = scheduleItemMapper;
    }

    @GetMapping("/{id}")
    public String getScheduleItemPage(@PathVariable("id") Integer id, Model model) {
        ScheduleItem scheduleItem = scheduleItemService.getById(id);

        model.addAttribute("scheduleItem", scheduleItem);

        return "/scheduleItems/scheduleItem";
    }

    @PostMapping
    public String performCreateScheduleItem(@ModelAttribute("scheduleItemCreateDto") @Validated(DefaultValidationOrder.class)
                                            ScheduleItemCreateDto scheduleItemCreateDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/scheduleItems/new";
        }

        try {
            ScheduleItem scheduleItem = scheduleItemService.createScheduleItem(scheduleItemCreateDto);

            return "redirect:/scheduleItems/" + scheduleItem.getId();
        } catch (ScheduleNotFoundException scheduleNotFoundException) {
            bindingResult.rejectValue("scheduleId", "", "Schedule with id: %s does not exist"
                    .formatted(scheduleItemCreateDto.scheduleId()));
        } catch (TeacherNotFoundException teacherNotFoundException) {
            bindingResult.rejectValue("teacherId", "", "Teacher with id: %s does not exist"
                    .formatted(scheduleItemCreateDto.teacherId()));
        } catch (DisciplineNotFoundException disciplineNotFoundException) {
            bindingResult.rejectValue("disciplineId", "", "Discipline with id: %s does not exist"
                    .formatted(scheduleItemCreateDto.disciplineId()));
        } catch (InvalidScheduleItemDateException scheduleItemDateException) {
            bindingResult.rejectValue("start", "", scheduleItemDateException.getMessage());
        } catch (TeacherDisciplineMismatchException teacherDisciplineMismatchException) {
            bindingResult.rejectValue("teacherId", "", teacherDisciplineMismatchException.getMessage());
        }

        return "/scheduleItems/new";
    }

    @GetMapping("/{id}/edit")
    public String getScheduleItemEditPage(@PathVariable("id") Integer id, Model model) {
        ScheduleItem scheduleItem = scheduleItemService.getById(id);

        ScheduleItemEditDto scheduleItemEditDto = scheduleItemMapper.toScheduleItemEditDto(scheduleItem);

        model.addAttribute("scheduleItemEditDto", scheduleItemEditDto);

        return "/scheduleItems/edit";
    }

    @PatchMapping("/{id}")
    public String performEditScheduleItem(@PathVariable("id") Integer id,
                                          @ModelAttribute("scheduleItemEditDto") @Validated(DefaultValidationOrder.class)
                                          ScheduleItemEditDto scheduleItemEditDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/scheduleItems/edit";
        }

        try {
            ScheduleItem scheduleItem = scheduleItemService.update(id, scheduleItemEditDto);

            return "redirect:/scheduleItems/" + scheduleItem.getId();
        } catch (ScheduleNotFoundException scheduleNotFoundException) {
            bindingResult.rejectValue("scheduleId", "", "Schedule with id: %s does not exist"
                    .formatted(scheduleItemEditDto.scheduleId()));
        } catch (TeacherNotFoundException teacherNotFoundException) {
            bindingResult.rejectValue("teacherId", "", "Teacher with id: %s does not exist"
                    .formatted(scheduleItemEditDto.teacherId()));
        } catch (DisciplineNotFoundException disciplineNotFoundException) {
            bindingResult.rejectValue("disciplineId", "", "Discipline with id: %s does not exist"
                    .formatted(scheduleItemEditDto.disciplineId()));
        } catch (InvalidScheduleItemDateException scheduleItemDateException) {
            bindingResult.rejectValue("start", "", scheduleItemDateException.getMessage());
        } catch (TeacherDisciplineMismatchException teacherDisciplineMismatchException) {
            bindingResult.rejectValue("teacherId", "", teacherDisciplineMismatchException.getMessage());
        }

        return "/scheduleItems/edit";
    }

    @DeleteMapping("/{id}")
    public String performDeleteScheduleItem(@PathVariable("id") Integer id) {
        scheduleItemService.deleteById(id);

        return "redirect:/schedules";
    }
}
