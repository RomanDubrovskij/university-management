package com.foxminded.foxstudent108237.university_cms.domain.models.dto.person;

import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.PasswordMatch;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniquePerson;
import com.foxminded.foxstudent108237.university_cms.domain.validation.groups.Unique;
import jakarta.validation.constraints.*;

@UniquePerson(groups = Unique.class)
@PasswordMatch(message = "Passwords must be match", field = "confirmPassword")
public record PersonCreateDto(@NotEmpty(message = "First name should not be empty")
                              @Size(min = 2, max = 32, message = "First name should be between 2 and 32 characters")
                              String firstName,
                              @NotEmpty(message = "Last name should not be empty")
                              @Size(min = 2, max = 32, message = "Last name should be between 2 and 32 characters")
                              String lastName,
                              @NotNull(message = "Age should not be null")
                              @Min(value = 16, message = "Age should be at least 16")
                              Integer age,
                              @NotEmpty(message = "Username should not be empty")
                              @Size(min = 4, max = 64, message = "Username should be between 4 and 64 characters")
                              String username,
                              @NotEmpty(message = "Password should not be empty")
                              @Size(min = 8, message = "Password should be at least 8 characters")
                              String password,
                              @NotEmpty(message = "Confirm password should not be empty")
                              @Size(min = 8, message = "Confirm password should be at least 8 characters")
                              String confirmPassword,
                              @NotEmpty(message = "Email should not be empty")
                              @Email(message = "Invalid email format")
                              String email) implements PersonIdentityDto {
}
