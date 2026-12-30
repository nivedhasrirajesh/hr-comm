-- Fictional sample data. The backend loads it once, when the users table is empty.
-- Every sample account uses the password: Password@123

INSERT INTO roles (id, name, description) VALUES
(1, 'EMPLOYEE', 'Views HR information and submits a resignation'),
(2, 'MANAGER', 'Reviews resignation requests from their team'),
(3, 'HR_ADMIN', 'Manages employees and all HR content');

INSERT INTO departments (id, name) VALUES
(1, 'Human Resources'), (2, 'Engineering'), (3, 'Finance'), (4, 'Marketing'), (5, 'Operations');

INSERT INTO users (id, employee_code, full_name, email, password_hash, designation, joining_date, role_id, department_id, manager_id) VALUES
(1, 'HR001', 'Meera Collins', 'hr@hrcomm.example', '$2a$10$uPrVjFLu0ZxMwq.XYY/lMe/o.AZerKI3IinvZQDhK2QCoTfELqo2i', 'HR Administrator', '2018-04-02', 3, 1, NULL),
(2, 'MGR001', 'Daniel Okafor', 'manager@hrcomm.example', '$2a$10$uPrVjFLu0ZxMwq.XYY/lMe/o.AZerKI3IinvZQDhK2QCoTfELqo2i', 'Engineering Manager', '2019-01-14', 2, 2, NULL),
(3, 'MGR002', 'Sofia Marin', 'sofia.marin@hrcomm.example', '$2a$10$uPrVjFLu0ZxMwq.XYY/lMe/o.AZerKI3IinvZQDhK2QCoTfELqo2i', 'Finance and Operations Manager', '2017-09-04', 2, 3, NULL),
(4, 'EMP001', 'Asha Verma', 'employee@hrcomm.example', '$2a$10$uPrVjFLu0ZxMwq.XYY/lMe/o.AZerKI3IinvZQDhK2QCoTfELqo2i', 'Software Engineer', '2022-06-06', 1, 2, 2),
(5, 'EMP002', 'Liam Chen', 'liam.chen@hrcomm.example', '$2a$10$uPrVjFLu0ZxMwq.XYY/lMe/o.AZerKI3IinvZQDhK2QCoTfELqo2i', 'QA Engineer', '2021-03-15', 1, 2, 2),
(6, 'EMP003', 'Noor Haddad', 'noor.haddad@hrcomm.example', '$2a$10$uPrVjFLu0ZxMwq.XYY/lMe/o.AZerKI3IinvZQDhK2QCoTfELqo2i', 'UI Designer', '2023-02-20', 1, 2, 2),
(7, 'EMP004', 'Peter Novak', 'peter.novak@hrcomm.example', '$2a$10$uPrVjFLu0ZxMwq.XYY/lMe/o.AZerKI3IinvZQDhK2QCoTfELqo2i', 'Accountant', '2020-11-09', 1, 3, 3),
(8, 'EMP005', 'Grace Mwangi', 'grace.mwangi@hrcomm.example', '$2a$10$uPrVjFLu0ZxMwq.XYY/lMe/o.AZerKI3IinvZQDhK2QCoTfELqo2i', 'Operations Analyst', '2021-08-23', 1, 5, 3),
(9, 'EMP006', 'Elena Rossi', 'elena.rossi@hrcomm.example', '$2a$10$uPrVjFLu0ZxMwq.XYY/lMe/o.AZerKI3IinvZQDhK2QCoTfELqo2i', 'Content Specialist', '2024-01-08', 1, 4, NULL),
(10, 'EMP007', 'Tom Becker', 'tom.becker@hrcomm.example', '$2a$10$uPrVjFLu0ZxMwq.XYY/lMe/o.AZerKI3IinvZQDhK2QCoTfELqo2i', 'DevOps Engineer', '2022-10-03', 1, 2, 2),
(11, 'HR002', 'Omar Haleem', 'omar.haleem@hrcomm.example', '$2a$10$uPrVjFLu0ZxMwq.XYY/lMe/o.AZerKI3IinvZQDhK2QCoTfELqo2i', 'HR Administrator', '2020-02-17', 3, 1, NULL);

-- Holidays for this year and next year
INSERT INTO holidays (name, holiday_date, type, description)
SELECT h.name, CAST(CONCAT(YEAR(CURRENT_DATE) + y.n, h.month_day) AS DATE), h.type, h.description
FROM (
    SELECT 'New Year''s Day' AS name, '-01-01' AS month_day, 'PUBLIC' AS type, 'The office is closed for the first day of the year.' AS description
    UNION ALL SELECT 'Founders'' Day', '-03-14', 'PUBLIC', 'Marks the day the company was founded.'
    UNION ALL SELECT 'Labour Day', '-05-01', 'PUBLIC', 'International Workers'' Day.'
    UNION ALL SELECT 'Wellness Day', '-06-19', 'OPTIONAL', 'An optional day off to rest and recharge.'
    UNION ALL SELECT 'World Mental Health Day', '-10-10', 'OPTIONAL', 'Take the day off or join the wellbeing sessions.'
    UNION ALL SELECT 'Christmas Eve', '-12-24', 'OPTIONAL', 'An optional holiday before Christmas.'
    UNION ALL SELECT 'Christmas Day', '-12-25', 'PUBLIC', 'The office is closed for Christmas.'
) h
CROSS JOIN (SELECT 0 AS n UNION ALL SELECT 1) y;

INSERT INTO events (title, description, venue, start_at, end_at, created_by) VALUES
('Quarterly Town Hall', 'Company results, plans for the next quarter and an open question session with the leadership team.', 'Main Auditorium', CAST(CURRENT_DATE AS DATETIME) + INTERVAL '3' DAY + INTERVAL '10' HOUR, CAST(CURRENT_DATE AS DATETIME) + INTERVAL '3' DAY + INTERVAL '12' HOUR, 1),
('Secure Coding Workshop', 'A hands-on session on common web security mistakes and how to avoid them. Bring your laptop.', 'Training Room 2', CAST(CURRENT_DATE AS DATETIME) + INTERVAL '8' DAY + INTERVAL '14' HOUR, CAST(CURRENT_DATE AS DATETIME) + INTERVAL '8' DAY + INTERVAL '17' HOUR, 1),
('New Joiner Lunch', 'Meet the colleagues who joined this month. Lunch is provided.', 'Cafeteria, Level 1', CAST(CURRENT_DATE AS DATETIME) + INTERVAL '13' DAY + INTERVAL '12' HOUR, CAST(CURRENT_DATE AS DATETIME) + INTERVAL '13' DAY + INTERVAL '14' HOUR, 1),
('Team Sports Day', 'Badminton, football and board games. All fitness levels are welcome.', 'City Sports Complex', CAST(CURRENT_DATE AS DATETIME) + INTERVAL '24' DAY + INTERVAL '9' HOUR, CAST(CURRENT_DATE AS DATETIME) + INTERVAL '24' DAY + INTERVAL '16' HOUR, 1),
('Benefits Information Session', 'An overview of health cover and retirement benefits.', 'Online', CAST(CURRENT_DATE AS DATETIME) - INTERVAL '6' DAY + INTERVAL '11' HOUR, CAST(CURRENT_DATE AS DATETIME) - INTERVAL '6' DAY + INTERVAL '12' HOUR, 1);

INSERT INTO announcements (title, content, start_date, end_date, notified, created_by) VALUES
('Updated remote work guidelines', 'Teams may now agree on up to two remote days each week. Please plan your days with your manager and keep your calendar up to date so that colleagues know where to find you.', CURRENT_DATE - INTERVAL '1' DAY, CURRENT_DATE + INTERVAL '30' DAY, TRUE, 1),
('Annual health check registration is open', 'Registration for the annual health check is open to all employees. Choose a time slot at the HR desk before the closing date.', CURRENT_DATE - INTERVAL '3' DAY, CURRENT_DATE + INTERVAL '12' DAY, TRUE, 1),
('Office access card renewal', 'Access cards issued before last year need to be renewed. Visit the reception desk between 9:00 and 17:00 with your current card.', CURRENT_DATE - INTERVAL '5' DAY, CURRENT_DATE + INTERVAL '5' DAY, TRUE, 1),
('Employee survey starts soon', 'The yearly engagement survey opens next week. It takes about ten minutes and your answers are anonymous.', CURRENT_DATE + INTERVAL '7' DAY, CURRENT_DATE + INTERVAL '21' DAY, FALSE, 1),
('Parking area maintenance', 'Parking level B2 was closed for maintenance.', CURRENT_DATE - INTERVAL '20' DAY, CURRENT_DATE - INTERVAL '10' DAY, TRUE, 1);

INSERT INTO daily_thoughts (content, author, thought_date) VALUES
('Good communication starts with listening to understand, not to reply.', 'HR Team', CURRENT_DATE - INTERVAL '1' DAY),
('Small, steady improvements add up to work you can be proud of.', 'HR Team', CURRENT_DATE),
('Ask the question early. It is easier to change a plan than a finished project.', 'HR Team', CURRENT_DATE + INTERVAL '1' DAY),
('A short thank-you can be the best part of a colleague''s day.', 'HR Team', CURRENT_DATE + INTERVAL '2' DAY),
('Rest is part of doing good work, not a break from it.', 'HR Team', CURRENT_DATE + INTERVAL '3' DAY);

INSERT INTO resignations (id, employee_id, reason, resignation_date, last_working_day, status, created_at) VALUES
(1, 5, 'I am relocating to another city to be closer to my family.', CURRENT_DATE - INTERVAL '2' DAY, CURRENT_DATE + INTERVAL '30' DAY, 'PENDING_MANAGER', CAST(CURRENT_DATE AS DATETIME) - INTERVAL '2' DAY + INTERVAL '10' HOUR),
(2, 7, 'I have decided to return to full-time education.', CURRENT_DATE - INTERVAL '6' DAY, CURRENT_DATE + INTERVAL '28' DAY, 'PENDING_HR', CAST(CURRENT_DATE AS DATETIME) - INTERVAL '6' DAY + INTERVAL '9' HOUR),
(3, 10, 'I have accepted a role with a different focus.', CURRENT_DATE - INTERVAL '20' DAY, CURRENT_DATE + INTERVAL '15' DAY, 'APPROVED', CAST(CURRENT_DATE AS DATETIME) - INTERVAL '20' DAY + INTERVAL '11' HOUR);

INSERT INTO approval_history (resignation_id, approver_id, stage, decision, comments, created_at) VALUES
(2, 3, 'MANAGER', 'APPROVED', 'Handover plan agreed. We wish Peter well.', CAST(CURRENT_DATE AS DATETIME) - INTERVAL '4' DAY + INTERVAL '15' HOUR),
(3, 2, 'MANAGER', 'APPROVED', 'Discussed in person. Knowledge transfer has started.', CAST(CURRENT_DATE AS DATETIME) - INTERVAL '18' DAY + INTERVAL '10' HOUR),
(3, 1, 'HR', 'APPROVED', 'Notice period confirmed.', CAST(CURRENT_DATE AS DATETIME) - INTERVAL '16' DAY + INTERVAL '14' HOUR);

INSERT INTO calendar_notes (user_id, title, details, note_date, note_time, color) VALUES
(4, 'Dentist appointment', 'Leave the office at 15:30.', CURRENT_DATE + INTERVAL '2' DAY, '16:00:00', 'PINK'),
(4, 'Finish the project report', NULL, CURRENT_DATE + INTERVAL '5' DAY, NULL, 'BLUE'),
(2, 'Prepare team reviews', 'Collect feedback from every team member.', CURRENT_DATE + INTERVAL '4' DAY, '09:30:00', 'PURPLE');

INSERT INTO notifications (user_id, type, title, message, link)
SELECT id, 'ANNOUNCEMENT', 'New announcement', 'Updated remote work guidelines', '/announcements' FROM users;
INSERT INTO notifications (user_id, type, title, message, link) VALUES
(2, 'RESIGNATION', 'Resignation to review', 'Liam Chen submitted a resignation request.', '/resignation'),
(1, 'RESIGNATION', 'Resignation to review', 'Peter Novak''s request was approved by their manager and needs HR review.', '/resignation');

-- Spread the creation times so that the recent activity list looks natural
UPDATE announcements SET created_at = CAST(start_date AS DATETIME) + INTERVAL '9' HOUR WHERE start_date < CURRENT_DATE;
UPDATE announcements SET created_at = CAST(CURRENT_DATE AS DATETIME) - INTERVAL '8' DAY WHERE start_date > CURRENT_DATE;
UPDATE events SET created_at = CAST(CURRENT_DATE AS DATETIME) - INTERVAL '9' DAY + INTERVAL '11' HOUR;
UPDATE events SET created_at = CAST(CURRENT_DATE AS DATETIME) - INTERVAL '2' DAY + INTERVAL '16' HOUR WHERE title = 'Quarterly Town Hall';
