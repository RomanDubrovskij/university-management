package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.Schedule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Integer>, JpaSpecificationExecutor<Schedule> {

    @EntityGraph(attributePaths = {"group", "scheduleItems"})
    Optional<Schedule> findWithScheduleItemsById(@Param("scheduleId") Integer scheduleId);

    @EntityGraph(attributePaths = "group")
    Optional<Schedule> findByDateAndGroupId(LocalDate date, Integer groupId);

    @Override
    @EntityGraph(attributePaths = "group")
    Page<Schedule> findAll(Specification<Schedule> spec, Pageable pageable);
}
