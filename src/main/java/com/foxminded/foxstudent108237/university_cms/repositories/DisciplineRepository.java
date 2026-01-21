package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.Discipline;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DisciplineRepository extends JpaRepository<Discipline, Integer>, JpaSpecificationExecutor<Discipline> {

    Optional<Discipline> findByName(String name);

    @EntityGraph(attributePaths = {"scheduleItems"})
    Optional<Discipline> findWithSchedulesItemsById(@Param("disciplineId") Integer disciplineId);

    @EntityGraph(attributePaths = {"courses"})
    Optional<Discipline> findWithCoursesById(@Param("disciplineId") Integer disciplineId);

    @EntityGraph(attributePaths = {"teachers"})
    Optional<Discipline> findWithTeachersById(@Param("disciplineId") Integer disciplineId);
}
