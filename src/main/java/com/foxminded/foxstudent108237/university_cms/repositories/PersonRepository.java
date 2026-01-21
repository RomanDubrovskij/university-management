package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, Integer>, JpaSpecificationExecutor<Person> {

    @EntityGraph(attributePaths = {"student", "teacher", "authorities"})
    Optional<Person> findByUsername(String username);

    @EntityGraph(attributePaths = {"student", "teacher", "authorities"})
    Optional<Person> findByEmail(String email);

    @Override
    @EntityGraph(attributePaths = {"student", "teacher"})
    Page<Person> findAll(Specification<Person> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"student", "teacher", "authorities"})
    Optional<Person> findById(Integer integer);
}
