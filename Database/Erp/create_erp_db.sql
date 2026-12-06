-- In PostgreSQL, 'USE <database>' is not supported.
-- Connect to the 'Erp_db' database using your SQL client, for example: \c Erp_db
-- This script also assumes that the tables from 'Auth_db' exist in a schema named 'auth' within the same database.

-- Drop existing objects to ensure a clean slate
DROP TABLE IF EXISTS
    students, instructors, admins, courses, programs, sections,
    allowed_programs_section, section_timings, enrollments,
    assessment_components, assessment_scores, final_grades,
    section_grade_slabs, settings
    CASCADE;

DROP TYPE IF EXISTS semester_enum, day_enum, class_type_enum, enrollment_status_enum CASCADE;

-- Create custom ENUM types
CREATE TYPE semester_enum AS ENUM('Summer', 'Monsoon', 'Winter');
CREATE TYPE day_enum AS ENUM('Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday');
CREATE TYPE class_type_enum AS ENUM('Lecture', 'Lab', 'Tutorial', 'Practice Session');
CREATE TYPE enrollment_status_enum AS ENUM('ENROLLED', 'DROPPED', 'COMPLETED');

-- Create tables
CREATE TABLE students (
    student_id INT PRIMARY KEY,
    name VARCHAR(50),
    degree VARCHAR(50),
    program VARCHAR(50),
    current_semester INT,
    year_of_graduation INT,
    CONSTRAINT fk_student_id
        FOREIGN KEY (student_id) REFERENCES auth.users_auth(user_id)
            ON DELETE CASCADE
);

CREATE TABLE instructors (
    instructor_id INT PRIMARY KEY,
    name VARCHAR(50),
    department VARCHAR(50),
    position VARCHAR(50),
    CONSTRAINT fk_instructor_id
        FOREIGN KEY (instructor_id) REFERENCES auth.users_auth(user_id)
            ON DELETE CASCADE
);

CREATE TABLE admins (
    admin_id INT PRIMARY KEY,
    name VARCHAR(50),
    office VARCHAR(30) NOT NULL,
    position VARCHAR(50) NOT NULL,
    CONSTRAINT fk_admin_id
        FOREIGN KEY (admin_id) REFERENCES auth.users_auth(user_id)
            ON DELETE CASCADE
);

CREATE TABLE programs (
    program_code VARCHAR(16) PRIMARY KEY,
    program_name VARCHAR(256) NOT NULL,
    department VARCHAR(64)
);

CREATE TABLE courses (
    course_code VARCHAR(16) PRIMARY KEY,
    title VARCHAR(80) NOT NULL,
    credits SMALLINT NOT NULL,
    semester semester_enum NOT NULL,
    department VARCHAR(64) NOT NULL,
    CHECK (credits IN (1, 2, 4))
);

CREATE TABLE sections (
    section_id SERIAL PRIMARY KEY,
    course_code VARCHAR(16) NOT NULL,
    instructor_id INT,
    section_letter VARCHAR(8) NOT NULL,
    semester semester_enum NOT NULL,
    year SMALLINT NOT NULL,
    room VARCHAR(32) NOT NULL,
    capacity INT NOT NULL,
    curr_enrollment_count INT NOT NULL DEFAULT 0,
    CONSTRAINT uq_section UNIQUE (course_code, section_letter, semester, year),
    CONSTRAINT fk_sections_course
        FOREIGN KEY (course_code) REFERENCES courses(course_code)
            ON DELETE CASCADE,
    CONSTRAINT fk_sections_instructor
        FOREIGN KEY (instructor_id) REFERENCES instructors(instructor_id)
            ON DELETE SET NULL
            ON UPDATE CASCADE,
    CHECK (capacity >= 0),
    CHECK (curr_enrollment_count <= capacity)
);

CREATE TABLE allowed_programs_section (
    section_id INT NOT NULL,
    program_code VARCHAR(16) NOT NULL,
    PRIMARY KEY (section_id, program_code),
    CONSTRAINT fk_ps_section
        FOREIGN KEY (section_id) REFERENCES sections(section_id)
            ON DELETE CASCADE,
    CONSTRAINT fk_ps_program
        FOREIGN KEY (program_code) REFERENCES programs(program_code)
            ON DELETE CASCADE
);

CREATE TABLE section_timings (
    class_id BIGSERIAL PRIMARY KEY,
    section_id INT NOT NULL,
    day day_enum NOT NULL,
    room VARCHAR(32),
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    class_type class_type_enum NOT NULL,
    CONSTRAINT uq_section_timing UNIQUE (section_id, day, start_time, end_time),
    CONSTRAINT fk_meeting_section
        FOREIGN KEY (section_id) REFERENCES sections(section_id)
            ON DELETE CASCADE,
    CHECK (end_time > start_time)
);

CREATE TABLE enrollments (
    enrollment_id BIGSERIAL PRIMARY KEY,
    student_id INT NOT NULL,
    section_id INT NOT NULL,
    status enrollment_status_enum NOT NULL DEFAULT 'ENROLLED',
    CONSTRAINT uq_enrollment UNIQUE (student_id, section_id),
    CONSTRAINT fk_enroll_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
            ON DELETE CASCADE,
    CONSTRAINT fk_enroll_section
        FOREIGN KEY (section_id) REFERENCES sections(section_id)
            ON DELETE CASCADE
);

CREATE TABLE assessment_components (
    component_id BIGSERIAL PRIMARY KEY,
    section_id INT NOT NULL,
    name VARCHAR(64) NOT NULL,
    component_weight DECIMAL(5, 2) NOT NULL,
    CONSTRAINT uq_section_component UNIQUE (section_id, name),
    CONSTRAINT fk_section_comp
        FOREIGN KEY (section_id) REFERENCES sections(section_id)
            ON DELETE CASCADE,
    CHECK (component_weight > 0 AND component_weight <= 100)
);

CREATE TABLE assessment_scores (
    score_id BIGSERIAL PRIMARY KEY,
    enrollment_id BIGINT NOT NULL,
    component_id BIGINT NOT NULL,
    score DECIMAL(7, 3) NOT NULL,
    CONSTRAINT uq_score_once UNIQUE (enrollment_id, component_id),
    CONSTRAINT fk_score_enrollment
        FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id)
            ON DELETE CASCADE,
    CONSTRAINT fk_score_component
        FOREIGN KEY (component_id) REFERENCES assessment_components(component_id)
            ON DELETE CASCADE
);

CREATE TABLE final_grades (
    enrollment_id BIGINT PRIMARY KEY,
    final_marks DECIMAL(6, 3) NOT NULL,
    final_grade CHAR(2),
    CONSTRAINT fk_final_enrollment
        FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id)
            ON DELETE CASCADE
);

CREATE TABLE section_grade_slabs (
    slab_id BIGSERIAL PRIMARY KEY,
    section_id INT NOT NULL,
    grade CHAR(2) NOT NULL,
    lower_percentage DECIMAL(5, 2) NOT NULL,
    upper_percentage DECIMAL(5, 2) NOT NULL,
    CONSTRAINT uq_slab_per_grade UNIQUE (section_id, grade),
    CONSTRAINT fk_section_slab
        FOREIGN KEY (section_id) REFERENCES sections(section_id)
            ON DELETE CASCADE,
    CHECK (lower_percentage > 0 AND upper_percentage <= 100),
    CHECK (lower_percentage <= upper_percentage)
);

CREATE TABLE settings (
    setting VARCHAR(64) PRIMARY KEY,
    value VARCHAR(256) NOT NULL
);

-- Create indexes for foreign keys and frequently queried columns
CREATE INDEX ON sections (instructor_id);
CREATE INDEX ON sections (course_code);
CREATE INDEX ON allowed_programs_section (program_code);
CREATE INDEX ON section_timings (section_id);
CREATE INDEX ON section_timings (day, start_time);
CREATE INDEX ON enrollments (section_id);
