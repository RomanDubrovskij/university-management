package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.Student;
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
public interface StudentRepository extends JpaRepository<Student, Integer>, JpaSpecificationExecutor<Student> {

    @EntityGraph(attributePaths = "person.teacher")
    Optional<Student> findByPersonId(Integer id);

    @EntityGraph(attributePaths = "person.teacher")
    Optional<Student> findByPersonUsername(String username);

    @EntityGraph(attributePaths = {"person.teacher", "memberships"})
    Optional<Student> findWithMembershipsByPersonUsername(@Param("username") String username);

    @Override
    @EntityGraph(attributePaths = "person.teacher")
    Page<Student> findAll(Specification<Student> spec, Pageable pageable);
}
