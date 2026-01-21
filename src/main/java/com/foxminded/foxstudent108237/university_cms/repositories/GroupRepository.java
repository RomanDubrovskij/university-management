package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.Group;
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
public interface GroupRepository extends JpaRepository<Group, Integer>, JpaSpecificationExecutor<Group> {

    @EntityGraph(attributePaths = "course")
    Optional<Group> findByNameAndNumberAndCourseId(String name, Integer number, Integer courseId);

    @EntityGraph(attributePaths = {"course", "schedules"})
    Optional<Group> findWithSchedulesById(@Param("id") Integer id);

    @EntityGraph(attributePaths = {"course", "memberships"})
    Optional<Group> findWithMembershipsById(@Param("id") Integer id);

    @Override
    @EntityGraph(attributePaths = "course")
    Page<Group> findAll(Specification<Group> spec, Pageable pageable);
}
