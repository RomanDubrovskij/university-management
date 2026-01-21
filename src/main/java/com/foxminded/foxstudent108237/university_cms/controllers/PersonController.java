package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.domain.mappers.PersonMapper;
import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonEditDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonFilter;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.SimplePersonDto;
import com.foxminded.foxstudent108237.university_cms.domain.models.dto.view.PaginationContainer;
import com.foxminded.foxstudent108237.university_cms.domain.models.security.PersonDetails;
import com.foxminded.foxstudent108237.university_cms.domain.services.PersonService;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.RegistrationService;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.SecurityService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.orders.DefaultValidationOrder;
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
@RequestMapping("/people")
public class PersonController {

    private final PersonService personService;
    private final PersonMapper personMapper;
    private final RegistrationService registrationService;
    private final SecurityService securityService;

    @Autowired
    public PersonController(PersonService personService, RegistrationService registrationService,
                            PersonMapper personMapper, SecurityService securityService) {
        this.personService = personService;
        this.registrationService = registrationService;
        this.personMapper = personMapper;
        this.securityService = securityService;
    }

    @GetMapping
    public String getPeoplePage(@ModelAttribute("filter") PersonFilter filter,
                                @PageableDefault(sort = "id", size = 20) Pageable pageable, Model model) {
        Page<SimplePersonDto> personPage = personService.findAll(filter.toSpecification(), pageable)
                .map(personMapper::toSimplePersonDto);

        model.addAttribute("people", personPage.getContent());
        model.addAttribute("paginationContainer", new PaginationContainer(personPage));

        return "/people/all";
    }

    @GetMapping("/{id}")
    public String getPersonPage(@PathVariable("id") Integer id, Model model,
                                @AuthenticationPrincipal PersonDetails personDetails) {
        Person person = personService.getById(id);

        securityService.canAccessPerson(person.getId(), personDetails);

        model.addAttribute("person", person);

        return "/people/person";
    }

    @GetMapping("/new")
    public String getPersonCreatePage(@ModelAttribute("personCreateDto") PersonCreateDto personCreateDto) {
        return "/people/new";
    }

    @PostMapping
    public String performCreatePerson(@ModelAttribute("personCreateDto") @Validated(DefaultValidationOrder.class)
                                      PersonCreateDto personCreateDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/people/new";
        }

        registrationService.performRegistration(personCreateDto);

        return "redirect:/people";
    }

    @GetMapping("/{id}/edit")
    public String getPersonEditPage(@PathVariable("id") Integer id, Model model) {
        Person person = personService.getById(id);

        model.addAttribute("personEditDto", personMapper.toPersonEditDto(person));

        return "/people/edit";
    }

    @PatchMapping("/{id}")
    public String performEditPerson(@PathVariable("id") Integer id,
                                    @ModelAttribute("personEditDto") @Validated(DefaultValidationOrder.class) PersonEditDto personEditDto,
                                    BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/people/edit";
        }

        personService.update(id, personEditDto);

        return "redirect:/people/" + id;
    }

    @DeleteMapping("/{id}")
    public String performDeletePerson(@PathVariable("id") Integer id) {
        personService.deleteById(id);

        return "redirect:/people";
    }

    @PatchMapping("/{id}/assignAdmin")
    public String performAssignAdmin(@PathVariable("id") Integer id) {
        personService.assignAdmin(id);

        return "redirect:/people/" + id;
    }

    @PatchMapping("/{id}/unassignAdmin")
    public String performUnassignAdmin(@PathVariable("id") Integer id) {
        personService.unassignAdmin(id);

        return "redirect:/people/" + id;
    }

    @PatchMapping("/{id}/assignStuff")
    public String performAssignStuff(@PathVariable("id") Integer id) {
        personService.assignStuff(id);

        return "redirect:/people/" + id;
    }

    @PatchMapping("/{id}/unassignStuff")
    public String performUnassignStuff(@PathVariable("id") Integer id) {
        personService.unassignStuff(id);

        return "redirect:/people/" + id;
    }
}
