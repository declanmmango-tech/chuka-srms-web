CREATE DATABASE IF NOT EXISTS chuka_university_db;
USE chuka_university_db;

CREATE TABLE IF NOT EXISTS students (
  student_id VARCHAR(50) PRIMARY KEY,
  first_name VARCHAR(50) NOT NULL,
  last_name VARCHAR(50) NOT NULL,
  date_of_birth DATE,
  major VARCHAR(50),
  current_semester INT DEFAULT 1,
  current_year INT DEFAULT 1,
  academic_status VARCHAR(50) DEFAULT 'Active',
  email VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS courses (
  course_id VARCHAR(50) PRIMARY KEY,
  course_name VARCHAR(100) NOT NULL,
  credits INT NOT NULL,
  department VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS tutors (
  tutor_id VARCHAR(50) PRIMARY KEY,
  first_name VARCHAR(50) NOT NULL,
  last_name VARCHAR(50) NOT NULL,
  department VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS enrollments (
    enrollment_id VARCHAR(50) PRIMARY KEY,
    student_id VARCHAR(50) NOT NULL,
    course_id VARCHAR(50) NOT NULL,
    semester INT NOT NULL,
    year INT NOT NULL,
    enrollment_date DATE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS examination_results (
    result_id VARCHAR(50) PRIMARY KEY,
    enrollment_id VARCHAR(50) NOT NULL,
    score INT NOT NULL,
    grade VARCHAR(5) NOT NULL,
    semester INT NOT NULL,
    year INT NOT NULL,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS course_allocations (
    allocation_id VARCHAR(50) PRIMARY KEY,
    course_id VARCHAR(50) NOT NULL,
    tutor_id VARCHAR(50) NOT NULL,
    semester INT NOT NULL,
    year INT NOT NULL,
    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE,
    FOREIGN KEY (tutor_id) REFERENCES tutors(tutor_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(50) PRIMARY KEY,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    linked_student_id VARCHAR(50),
    FOREIGN KEY (linked_student_id) REFERENCES students(student_id) ON DELETE SET NULL
);

INSERT INTO students VALUES
('CHUKA/COMP/2023/001','Alice','Smith','2002-09-01','Computer Science',1,1,'Active','alice@example.com'),
('CHUKA/COMP/2023/002','Bob','Johnson','2001-03-15','Computer Science',1,1,'Active','bob@example.com');

INSERT INTO courses VALUES
('CSCI223','Introduction to Java Programming',3,'Computer Science'),
('MATH210','Calculus I',4,'Mathematics'),
('PHY101','Physics for Engineers',3,'Physics');

INSERT INTO tutors VALUES
('TUT001','Dr. Jane','Doe','Computer Science'),
('TUT002','Prof. John','Smith','Mathematics');

INSERT INTO enrollments VALUES
('ENR2024S1C001','CHUKA/COMP/2023/001','CSCI223',1,1,'2024-01-10'),
('ENR2024S1C002','CHUKA/COMP/2023/001','MATH210',1,1,'2024-01-10');

INSERT INTO examination_results VALUES
('RES2024S1E001','ENR2024S1C001',85,'A',1,1),
('RES2024S1E002','ENR2024S1C002',70,'B',1,1);

INSERT INTO course_allocations VALUES
('ALLOC2024S1C001','CSCI223','TUT001',1,1),
('ALLOC2024S1C002','MATH210','TUT002',1,1);

INSERT INTO users (username, password_hash, role, linked_student_id) VALUES
('admin', '$2a$10$ZsCuphf1lFjoXPbTdsYcJOtl3drD4uy/mA0aYRnNS7wQrx05eeDxS', 'ADMIN', NULL),
('alice', '$2a$10$ZsCuphf1lFjoXPbTdsYcJOtl3drD4uy/mA0aYRnNS7wQrx05eeDxS', 'STUDENT', 'CHUKA/COMP/2023/001');