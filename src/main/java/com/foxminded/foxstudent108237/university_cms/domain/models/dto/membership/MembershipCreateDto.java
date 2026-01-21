package com.foxminded.foxstudent108237.university_cms.domain.models.dto.membership;

import com.foxminded.foxstudent108237.university_cms.domain.models.MembershipRole;
import com.foxminded.foxstudent108237.university_cms.domain.validation.annotation.UniqueMembership;
import com.foxminded.foxstudent108237.university_cms.domain.validation.groups.Unique;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@UniqueMembership(field = "groupId", message = "Student is already enroll to group", groups = Unique.class)
public record MembershipCreateDto(@NotNull(message = "Group id should be not null")
                                  Integer groupId,
                                  @NotEmpty(message = "Student username should not be empty")
                                  String studentUsername,
                                  @NotNull(message = "Membership role should be not null")
                                  MembershipRole membershipRole) implements MembershipIdentityDto {
}
