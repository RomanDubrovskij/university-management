delete
from people p;

alter sequence person_id_seq restart with 1 increment by 1;

delete
from majors m;

alter sequence major_id_seq restart with 1 increment by 1;

delete
from courses c;

alter sequence course_id_seq restart with 1 increment by 1;

delete
from groups g;

alter sequence group_id_seq restart with 1 increment by 1;

delete
from students s;

alter sequence student_id_seq restart with 1 increment by 1;

delete
from schedules s;

alter sequence schedule_id_seq restart with 1 increment by 1;

delete
from teachers t;

alter sequence teacher_id_seq restart with 1 increment by 1;

delete
from disciplines d;

alter sequence discipline_id_seq restart with 1 increment by 1;

delete
from schedule_items si;

alter sequence schedule_item_id_seq restart with 1 increment by 1;

delete
from teachers_disciplines td;

delete
from courses_disciplines cd;

delete
from student_group_memberships sgm;

alter sequence student_group_membership_id_seq restart with 1 increment by 1;