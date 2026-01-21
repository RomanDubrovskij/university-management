create table people
(
    id         int primary key,
    first_name varchar               not null,
    last_name  varchar               not null,
    age        int check ( age > 0 ) not null,
    username   varchar unique        not null,
    password   varchar               not null,
    email      varchar unique        not null
);

create sequence person_id_seq start with 1 increment by 1;

create table majors
(
    id   int primary key,
    name varchar not null unique
);

create sequence major_id_seq start with 1 increment by 1;

create table courses
(
    id            int primary key,
    year_of_study int check ( year_of_study > 0 )              not null,
    academic_year int check ( academic_year > 0 )              not null,
    major_id      int references majors (id) on delete cascade not null,
    UNIQUE (year_of_study, academic_year, major_id)
);

create sequence course_id_seq start with 1 increment by 1;

create table groups
(
    id         int primary key,
    name       varchar                                       not null,
    number     int check ( number > 0 )                      not null,
    group_type varchar                                       not null,
    course_id  int references courses (id) on delete cascade not null,
    UNIQUE (name, number, course_id)
);

create sequence group_id_seq start with 1 increment by 1;

create table students
(
    id        int primary key,
    person_id int references people (id) on delete cascade not null unique
);

create sequence student_id_seq start with 1 increment by 1;

create table schedules
(
    id       int primary key,
    date     timestamp                                    not null,
    group_id int references groups (id) on delete cascade not null
);

create sequence schedule_id_seq start with 1 increment by 1;

create table teachers
(
    id        int primary key,
    person_id int references people (id) on delete cascade not null unique
);

create sequence teacher_id_seq start with 1 increment by 1;

create table disciplines
(
    id   int primary key,
    name varchar unique not null
);

create sequence discipline_id_seq start with 1 increment by 1;

create table schedule_items
(
    id            int primary key,
    order_item    int check ( order_item > 0 )                      not null,
    activity_type varchar                                           not null,
    audience      varchar                                           not null,
    start         timestamp                                         not null,
    finish        timestamp                                         not null,
    teacher_id    int references teachers (id) on delete cascade    not null,
    schedule_id   int references schedules (id) on delete cascade   not null,
    discipline_id int references disciplines (id) on delete cascade not null
);

create sequence schedule_item_id_seq start with 1 increment by 1;

create table student_group_memberships
(
    id              int primary key,
    student_id      int references students (id) on delete cascade,
    group_id        int references groups (id) on delete cascade,
    enrollment_date timestamp not null,
    role            varchar   not null,
    UNIQUE (student_id, group_id)
);

create sequence student_group_membership_id_seq start with 1 increment by 1;

create table teachers_disciplines
(
    teacher_id    int references teachers (id) on delete cascade,
    discipline_id int references disciplines (id) on delete cascade,
    primary key (teacher_id, discipline_id)
);

create table courses_disciplines
(
    course_id     int references courses (id) on delete cascade,
    discipline_id int references disciplines (id) on delete cascade,
    primary key (course_id, discipline_id)
);

create table people_authorities
(
    person_id      int references people (id) on delete cascade,
    authority_name varchar not null,
    primary key (person_id, authority_name)
);