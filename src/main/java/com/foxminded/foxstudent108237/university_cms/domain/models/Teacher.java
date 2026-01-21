package com.foxminded.foxstudent108237.university_cms.domain.models;

import jakarta.persistence.*;
import org.hibernate.Hibernate;

import java.util.*;

@Entity
@Table(name = "teachers")
public class Teacher {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "teacher_id_generator")
    @SequenceGenerator(name = "teacher_id_generator", sequenceName = "teacher_id_seq", allocationSize = 1)
    private Integer id;

    @OneToMany(mappedBy = "teacher", orphanRemoval = true, cascade = CascadeType.ALL)
    private List<ScheduleItem> scheduleItems = new ArrayList<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.DETACH, CascadeType.MERGE, CascadeType.REFRESH})
    @JoinTable(name = "teachers_disciplines",
            joinColumns = @JoinColumn(name = "teacher_id"),
            inverseJoinColumns = @JoinColumn(name = "discipline_id"))
    private Set<Discipline> disciplines = new HashSet<>();

    @OneToOne
    @JoinColumn(name = "person_id", referencedColumnName = "id")
    private Person person;

    public Teacher() {
    }

    public Teacher(Integer id) {
        this.id = id;
    }

    public Teacher(Person person) {
        this.person = person;
    }

    public void addScheduleItem(ScheduleItem scheduleItem) {
        scheduleItems.add(scheduleItem);
        scheduleItem.setTeacher(this);
    }

    public void removeScheduleItem(ScheduleItem scheduleItem) {
        scheduleItems.remove(scheduleItem);
        scheduleItem.setTeacher(null);
    }

    public void addDiscipline(Discipline discipline) {
        disciplines.add(discipline);
        if (Objects.isNull(discipline.getTeachers())) {
            discipline.setTeachers(new HashSet<>());
        }
        discipline.getTeachers().add(this);
    }

    public void removeDiscipline(Discipline discipline) {
        disciplines.remove(discipline);
        if (Objects.nonNull(discipline.getTeachers())) {
            discipline.getTeachers().remove(this);
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public List<ScheduleItem> getScheduleItems() {
        return scheduleItems;
    }

    public void setScheduleItems(List<ScheduleItem> scheduleItems) {
        this.scheduleItems = scheduleItems;
    }

    public Set<Discipline> getDisciplines() {
        return disciplines;
    }

    public void setDisciplines(Set<Discipline> disciplines) {
        this.disciplines = disciplines;
    }

    public Person getPerson() {
        return person;
    }

    public void setPerson(Person person) {
        this.person = person;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (Hibernate.getClass(this) != Hibernate.getClass(o)) return false;

        Teacher teacher = (Teacher) o;

        return id != null && Objects.equals(id, teacher.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
