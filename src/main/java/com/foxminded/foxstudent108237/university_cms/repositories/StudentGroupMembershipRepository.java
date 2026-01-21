package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.StudentGroupMembership;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentGroupMembershipRepository extends JpaRepository<StudentGroupMembership, Integer>, JpaSpecificationExecutor<StudentGroupMembership> {

    @Override
    @EntityGraph(attributePaths = {"student.person.teacher", "group"})
    Page<StudentGroupMembership> findAll(Specification<StudentGroupMembership> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"student.person.teacher", "group"})
    Optional<StudentGroupMembership> findById(Integer integer);

    @EntityGraph(attributePaths = {"student", "group"})
    Optional<StudentGroupMembership> findByStudentPersonUsernameAndGroupId(@Param("studentUsername") String studentUsername,
                                                                           @Param("groupId") Integer groupId);

    boolean existsStudentGroupMembershipByStudentIdAndGroupId(Integer studentId, Integer groupId);
}
