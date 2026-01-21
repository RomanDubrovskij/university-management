package com.foxminded.foxstudent108237.university_cms.domain.models;

import jakarta.persistence.*;
import org.hibernate.Hibernate;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "schedules")
public class Schedule {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "schedule_id_generator")
    @SequenceGenerator(name = "schedule_id_generator", sequenceName = "schedule_id_seq", allocationSize = 1)
    private Integer id;

    @Column(name = "date")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @ManyToOne
    @JoinColumn(name = "group_id", referencedColumnName = "id")
    private Group group;

    @OneToMany(mappedBy = "schedule", orphanRemoval = true, cascade = CascadeType.ALL)
    private List<ScheduleItem> scheduleItems = new ArrayList<>();

    public Schedule() {
    }

    public Schedule(Integer id) {
        this.id = id;
    }

    public Schedule(LocalDate date, Group group) {
        this.date = date;
        this.group = group;
    }

    public void addScheduleItem(ScheduleItem scheduleItem) {
        scheduleItems.add(scheduleItem);
        scheduleItem.setSchedule(this);
    }

    public void removeScheduleItem(ScheduleItem scheduleItem) {
        scheduleItems.remove(scheduleItem);
        scheduleItem.setSchedule(null);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Group getGroup() {
        return group;
    }

    public void setGroup(Group group) {
        this.group = group;
    }

    public List<ScheduleItem> getScheduleItems() {
        return scheduleItems;
    }

    public void setScheduleItems(List<ScheduleItem> scheduleItems) {
        this.scheduleItems = scheduleItems;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (Hibernate.getClass(this) != Hibernate.getClass(o)) return false;

        Schedule schedule = (Schedule) o;

        return id != null && Objects.equals(id, schedule.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
