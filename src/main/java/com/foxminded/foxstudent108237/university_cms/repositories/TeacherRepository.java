package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.Teacher;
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
public interface TeacherRepository extends JpaRepository<Teacher, Integer>, JpaSpecificationExecutor<Teacher> {

    @EntityGraph(attributePaths = {"person.student", "disciplines"})
    Optional<Teacher> findWithDisciplinesById(@Param("id") Integer id);

    @EntityGraph(attributePaths = {"person.student", "scheduleItems"})
    Optional<Teacher> findWithScheduleItemsById(@Param("id") Integer id);

    @EntityGraph(attributePaths = "person.student")
    Optional<Teacher> findByPersonUsername(String username);

    @Override
    @EntityGraph(attributePaths = "person.student")
    Page<Teacher> findAll(Specification<Teacher> spec, Pageable pageable);
}
