package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Integer>, JpaSpecificationExecutor<Course> {

    @Override
    @EntityGraph(attributePaths = "major")
    Page<Course> findAll(Specification<Course> spec, Pageable pageable);

    Optional<Course> findByYearOfStudyAndAcademicYearAndMajorName(Integer yearOfStudy, Integer academicYear, String majorName);

    @EntityGraph(attributePaths = "groups")
    Optional<Course> findWithGroupsById(Integer id);

    @EntityGraph(attributePaths = "disciplines")
    Optional<Course> findWithDisciplinesById(Integer id);
}
