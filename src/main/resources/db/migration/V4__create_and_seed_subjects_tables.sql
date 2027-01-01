CREATE TABLE subjects(
id INT AUTO_INCREMENT,
name VARCHAR(100) NOT NULL,
created_at DATETIME(6) NOT NULL,
PRIMARY KEY(id),
CONSTRAINT uk_subjects_name UNIQUE(name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE professor_subjects(
id BIGINT AUTO_INCREMENT,
professor_id BINARY(16) NOT NULL,
subject_id INT NOT NULL,
teaches_primary BOOLEAN NOT NULL DEFAULT FALSE,
teaches_secondary BOOLEAN NOT NULL DEFAULT FALSE,
teaches_university BOOLEAN NOT NULL DEFAULT FALSE,
created_at DATETIME(6) NOT NULL,
PRIMARY KEY(id),
CONSTRAINT uk_professor_subjects_professor_subject UNIQUE(professor_id, subject_id),
CONSTRAINT fk_professor_subjects_professor FOREIGN KEY(professor_id) REFERENCES professors(id) ON DELETE CASCADE,
CONSTRAINT fk_professor_subjects_subject FOREIGN KEY(subject_id) REFERENCES subjects(id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO subjects(name,created_at) VALUES ('Matematika', NOW(6)),
                                             ('Fizika', NOW(6)),
                                             ('Hemija', NOW(6)),
                                             ('Biologija', NOW(6)),
                                             ('Crnogorski jezik i književnost', NOW(6)),
                                             ('Engleski jezik', NOW(6)),
                                             ('Njemački jezik', NOW(6)),
                                             ('Italijanski jezik', NOW(6)),
                                             ('Francuski jezik', NOW(6)),
                                             ('Ruski jezik', NOW(6)),
                                             ('Istorija', NOW(6)),
                                             ('Geografija', NOW(6)),
                                             ('Informatika', NOW(6)),
                                             ('Priroda i društvo', NOW(6)),
                                             ('Likovna kultura', NOW(6)),
                                             ('Muzička kultura', NOW(6)),
                                             ('Filozofija', NOW(6)),
                                             ('Sociologija', NOW(6)),
                                             ('Psihologija', NOW(6)),
                                             ('Latinski jezik', NOW(6)),
                                             ('Programiranje', NOW(6)),
                                             ('Statistika', NOW(6)),
                                             ('Ekonomija', NOW(6)),
                                             ('Računovodstvo', NOW(6));