package com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership;

import com.foxminded.foxstudent108237.university_cms.domain.models.MembershipRole;
import jakarta.validation.constraints.NotNull;

public record MembershipEditDto(@NotNull(message = "Id must be not null")
                                Integer id,
                                @NotNull(message = "Membership role should be not null")
                                MembershipRole membershipRole) {
}
