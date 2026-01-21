package com.foxminded.foxstudent108237.university_cms.repositories;

import com.foxminded.foxstudent108237.university_cms.domain.models.ScheduleItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ScheduleItemRepository extends JpaRepository<ScheduleItem, Integer>, JpaSpecificationExecutor<ScheduleItem> {

    @EntityGraph(attributePaths = {"schedule", "teacher", "discipline"})
    Optional<ScheduleItem> findByScheduleIdAndOrderItem(Integer scheduleId, Integer orderItem);

    @Override
    @EntityGraph(attributePaths = {"schedule", "teacher", "discipline"})
    Page<ScheduleItem> findAll(Specification<ScheduleItem> spec, Pageable pageable);
}
