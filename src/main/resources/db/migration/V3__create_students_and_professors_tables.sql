CREATE TABLE students(
    id BINARY(16) NOT NULL,
    education_level VARCHAR(20) NULL,
    school_year TINYINT NULL,
    institution_name VARCHAR(255) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NULL,
    PRIMARY KEY(id),
    CONSTRAINT fk_students_user FOREIGN KEY(id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE professors(
    id BINARY(16) NOT NULL,
    headline VARCHAR(100) NULL,
    bio TEXT NULL,
    hourly_rate DECIMAL(10,2) NULL,
    years_of_experience TINYINT NULL,
    teaches_online BOOLEAN NOT NULL DEFAULT FALSE,
    teaches_at_home BOOLEAN NOT NULL DEFAULT FALSE,
    travels_to_student BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NULL,
    PRIMARY KEY(id),
    CONSTRAINT fk_professors_user FOREIGN KEY(id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;