insert into people as p
values (nextval('person_id_seq'), 'PN1', 'PSN1', 20, 'UN1', 'P1', 'E1@email.org');
insert into people as p
values (nextval('person_id_seq'), 'PN2', 'PSN2', 25, 'UN2', 'P2', 'E2@email.org');
insert into people as p
values (nextval('person_id_seq'), 'PN3', 'PSN3', 26, 'UN3', 'P3', 'E3@email.org');
insert into people as p
values (nextval('person_id_seq'), 'PN4', 'PSN4', 27, 'UN4', 'P4', 'E4@email.org');
insert into people as p
values (nextval('person_id_seq'), 'PN5', 'PSN5', 28, 'UN5', 'P5', 'E5@email.org');
insert into people as p
values (nextval('person_id_seq'), 'PN6', 'PSN6', 29, 'UN6', 'P6', 'E6@email.org');
insert into people as p
values (nextval('person_id_seq'), 'PN7', 'PSN7', 30, 'UN7', 'P7', 'E7@email.org');
insert into people as p
values (nextval('person_id_seq'), 'PN8', 'PSN8', 31, 'UN8', 'P8', 'E8@email.org');
insert into people as p
values (nextval('person_id_seq'), 'PN9', 'PSN9', 32, 'UN9', 'P9', 'E9@email.org');
insert into people as p
values (nextval('person_id_seq'), 'PN10', 'PSN10', 35, 'UN10', 'P10', 'E10@email.org');

insert into students as s
values (nextval('student_id_seq'), 1);
insert into students as s
values (nextval('student_id_seq'), 2);
insert into students as s
values (nextval('student_id_seq'), 3);
insert into students as s
values (nextval('student_id_seq'), 4);
insert into students as s
values (nextval('student_id_seq'), 5);

insert into majors as m
values (nextval('major_id_seq'), 'M1');
insert into majors as m
values (nextval('major_id_seq'), 'M2');
insert into majors as m
values (nextval('major_id_seq'), 'M3');
insert into majors as m
values (nextval('major_id_seq'), 'M4');
insert into majors as m
values (nextval('major_id_seq'), 'M5');

insert into courses as c
values (nextval('course_id_seq'), 2001, 1, 1);
insert into courses as c
values (nextval('course_id_seq'), 2002, 2, 1);
insert into courses as c
values (nextval('course_id_seq'), 2001, 1, 2);
insert into courses as c
values (nextval('course_id_seq'), 2002, 1, 2);
insert into courses as c
values (nextval('course_id_seq'), 2001, 1, 3);

insert into groups as g
values (nextval('group_id_seq'), 'G1', 1, 'MAIN', 1);
insert into groups as g
values (nextval('group_id_seq'), 'G1', 2, 'MAIN', 1);
insert into groups as g
values (nextval('group_id_seq'), 'G2', 1, 'MAIN', 2);
insert into groups as g
values (nextval('group_id_seq'), 'G3', 1, 'ELECTIVE', 3);
insert into groups as g
values (nextval('group_id_seq'), 'G3', 2, 'ELECTIVE', 3);

insert into student_group_memberships as sgm
values (nextval('student_group_membership_id_seq'), 1, 1, '2000-01-01 00:00:00', 'ACTIVE');
insert into student_group_memberships as sgm
values (nextval('student_group_membership_id_seq'), 1, 2, '2000-01-01 00:00:00', 'ACTIVE');
insert into student_group_memberships as sgm
values (nextval('student_group_membership_id_seq'), 2, 1, '2000-01-01 00:00:00', 'ACTIVE');
insert into student_group_memberships as sgm
values (nextval('student_group_membership_id_seq'), 2, 2, '2000-01-01 00:00:00', 'ACTIVE');
insert into student_group_memberships as sgm
values (nextval('student_group_membership_id_seq'), 1, 3, '2000-01-01 00:00:00', 'ACTIVE');

insert into schedules as s
values (nextval('schedule_id_seq'), '2000-01-01 00:00:00', 1);
insert into schedules as s
values (nextval('schedule_id_seq'), '2000-01-02 00:00:00', 1);
insert into schedules as s
values (nextval('schedule_id_seq'), '2000-01-01 00:00:00', 2);
insert into schedules as s
values (nextval('schedule_id_seq'), '2000-01-01 00:00:00', 3);
insert into schedules as s
values (nextval('schedule_id_seq'), '2000-01-01 00:00:00', 4);
insert into schedules as s
values (nextval('schedule_id_seq'), '2000-01-01 00:00:00', 5);
insert into schedules as s
values (nextval('schedule_id_seq'), '2000-01-02 00:00:00', 5);

insert into teachers as t
values (nextval('teacher_id_seq'), 6);
insert into teachers as t
values (nextval('teacher_id_seq'), 7);
insert into teachers as t
values (nextval('teacher_id_seq'), 8);
insert into teachers as t
values (nextval('teacher_id_seq'), 9);
insert into teachers as t
values (nextval('teacher_id_seq'), 10);

insert into disciplines as d
values (nextval('discipline_id_seq'), 'DN1');
insert into disciplines as d
values (nextval('discipline_id_seq'), 'DN2');
insert into disciplines as d
values (nextval('discipline_id_seq'), 'DN3');
insert into disciplines as d
values (nextval('discipline_id_seq'), 'DN4');
insert into disciplines as d
values (nextval('discipline_id_seq'), 'DN5');
insert into disciplines as d
values (nextval('discipline_id_seq'), 'DN6');
insert into disciplines as d
values (nextval('discipline_id_seq'), 'DN7');
insert into disciplines as d
values (nextval('discipline_id_seq'), 'DN8');
insert into disciplines as d
values (nextval('discipline_id_seq'), 'DN9');
insert into disciplines as d
values (nextval('discipline_id_seq'), 'DN10');

insert into schedule_items as si
values (nextval('schedule_item_id_seq'), 1, 'LECTURE', 'A1', '2000-01-01 00:00:00', '2000-01-01 01:00:00', 5, 1, 1);
insert into schedule_items as si
values (nextval('schedule_item_id_seq'), 2, 'LECTURE', 'A2', '2000-01-01 01:05:00', '2000-01-01 02:05:00', 3, 1, 5);
insert into schedule_items as si
values (nextval('schedule_item_id_seq'), 3, 'LECTURE', 'A3', '2000-01-01 02:10:00', '2000-01-01 03:10:00', 2, 1, 4);
insert into schedule_items as si
values (nextval('schedule_item_id_seq'), 1, 'LECTURE', 'A4', '2000-01-01 00:00:00', '2000-01-01 01:00:00', 4, 2, 3);
insert into schedule_items as si
values (nextval('schedule_item_id_seq'), 2, 'LECTURE', 'A5', '2000-01-01 01:05:00', '2000-01-01 02:05:00', 1, 2, 2);
insert into schedule_items as si
values (nextval('schedule_item_id_seq'), 1, 'LECTURE', 'A6', '2000-01-01 00:00:00', '2000-01-01 01:00:00', 3, 3, 5);
insert into schedule_items as si
values (nextval('schedule_item_id_seq'), 2, 'LECTURE', 'A7', '2000-01-01 01:05:00', '2000-01-01 02:05:00', 5, 3, 1);
insert into schedule_items as si
values (nextval('schedule_item_id_seq'), 3, 'LECTURE', 'A3', '2000-01-01 02:10:00', '2000-01-01 03:10:00', 4, 3, 3);
insert into schedule_items as si
values (nextval('schedule_item_id_seq'), 1, 'EXAM', 'A9', '2000-01-01 00:00:00', '2000-01-01 01:00:00', 1, 4, 2);
insert into schedule_items as si
values (nextval('schedule_item_id_seq'), 1, 'EXAM', 'A10', '2000-01-01 00:00:00', '2000-01-01 01:00:00', 5, 5, 1);

insert into teachers_disciplines as td
values (1, 2);
insert into teachers_disciplines as td
values (1, 6);
insert into teachers_disciplines as td
values (2, 4);
insert into teachers_disciplines as td
values (2, 7);
insert into teachers_disciplines as td
values (3, 5);
insert into teachers_disciplines as td
values (3, 8);
insert into teachers_disciplines as td
values (4, 3);
insert into teachers_disciplines as td
values (4, 9);
insert into teachers_disciplines as td
values (5, 1);
insert into teachers_disciplines as td
values (5, 10);
insert into teachers_disciplines as td
values (5, 5);

insert into courses_disciplines as cd
values (1, 1);
insert into courses_disciplines as cd
values (1, 2);
insert into courses_disciplines as cd
values (1, 3);
insert into courses_disciplines as cd
values (1, 4);
insert into courses_disciplines as cd
values (1, 5);
insert into courses_disciplines as cd
values (2, 2);
insert into courses_disciplines as cd
values (2, 3);
insert into courses_disciplines as cd
values (2, 4);
insert into courses_disciplines as cd
values (2, 5);
insert into courses_disciplines as cd
values (3, 3);
insert into courses_disciplines as cd
values (3, 4);
insert into courses_disciplines as cd
values (3, 5);
insert into courses_disciplines as cd
values (4, 4);
insert into courses_disciplines as cd
values (4, 5);
insert into courses_disciplines as cd
values (5, 5);