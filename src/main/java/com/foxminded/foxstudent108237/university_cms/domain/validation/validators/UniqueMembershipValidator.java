package com.foxminded.foxstudent108237.university_cms.domain.validation.validators;

import com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership.MembershipIdentityDto;
import com.foxminded.foxstudent108237.university_cms.domain.services.StudentGroupMembershipService;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueMembership;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UniqueMembershipValidator implements ConstraintValidator<UniqueMembership, MembershipIdentityDto> {

    private final StudentGroupMembershipService membershipService;
    private String field;

    @Autowired
    public UniqueMembershipValidator(StudentGroupMembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @Override
    public void initialize(UniqueMembership constraintAnnotation) {
        this.field = constraintAnnotation.field();
    }

    @Override
    public boolean isValid(MembershipIdentityDto membershipIdentityDto, ConstraintValidatorContext constraintValidatorContext) {
        String studentUsername = membershipIdentityDto.studentUsername();
        Integer groupId = membershipIdentityDto.groupId();

        boolean unique = membershipService.findByStudentPersonUsernameAndGroupId(studentUsername, groupId).isEmpty();

        if (!unique) {
            constraintValidatorContext.disableDefaultConstraintViolation();
            constraintValidatorContext.buildConstraintViolationWithTemplate(constraintValidatorContext.getDefaultConstraintMessageTemplate())
                    .addPropertyNode(field)
                    .addConstraintViolation();
        }

        return unique;
    }
}
