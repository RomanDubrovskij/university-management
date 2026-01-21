package com.foxminded.foxstudent108237.university_cms.controllers;

import com.foxminded.foxstudent108237.university_cms.domain.models.dto.person.PersonCreateDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.security.RegistrationService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.orders.DefaultValidationOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
public class AuthenticationController {

    private final RegistrationService registrationService;

    @Autowired
    public AuthenticationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/login")
    public String getLoginPage() {
        return "/auth/login";
    }

    @GetMapping("/registration")
    public String getRegistrationPage(@ModelAttribute("personCreateDto") PersonCreateDto personCreateDto) {
        return "/auth/registration";
    }

    @PostMapping("/registration")
    public String performRegistration(@ModelAttribute("personCreateDto") @Validated(DefaultValidationOrder.class)
                                      PersonCreateDto personCreateDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "/auth/registration";
        }

        registrationService.performRegistration(personCreateDto);

        return "redirect:/auth/login";
    }
}
