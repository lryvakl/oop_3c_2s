-- Лабораторна робота 1: Система тестування
-- 6 таблиць

DROP TABLE IF EXISTS attempts, answer_options, questions, tests, subjects, users CASCADE;

CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(64)  UNIQUE NOT NULL,
    password    VARCHAR(255) NOT NULL,           -- BCrypt hash
    role        VARCHAR(16)  NOT NULL CHECK (role IN ('TEACHER','STUDENT')),
    created_at  TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE subjects (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(128) UNIQUE NOT NULL,
    teacher_id  BIGINT REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE tests (
    id          BIGSERIAL PRIMARY KEY,
    subject_id  BIGINT NOT NULL REFERENCES subjects(id) ON DELETE CASCADE,
    title       VARCHAR(255) NOT NULL,
    description TEXT,
    created_at  TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE questions (
    id          BIGSERIAL PRIMARY KEY,
    test_id     BIGINT NOT NULL REFERENCES tests(id) ON DELETE CASCADE,
    text        TEXT NOT NULL,
    multi       BOOLEAN NOT NULL DEFAULT FALSE   -- TRUE = multi-choice
);

CREATE TABLE answer_options (
    id          BIGSERIAL PRIMARY KEY,
    question_id BIGINT NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    text        TEXT NOT NULL,
    correct     BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE attempts (
    id          BIGSERIAL PRIMARY KEY,
    student_id  BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    test_id     BIGINT NOT NULL REFERENCES tests(id) ON DELETE CASCADE,
    score       INT NOT NULL,
    max_score   INT NOT NULL,
    finished_at TIMESTAMP NOT NULL DEFAULT now()
);

-- seed
INSERT INTO users(username,password,role) VALUES
 ('teacher','$2a$10$3o5b4eXg9X9P5oR2C8/Yz.JkV0wQYJvN/0r4iN7Z2YnvKQ0iA1aFq','TEACHER'), -- pwd: pass
 ('student','$2a$10$3o5b4eXg9X9P5oR2C8/Yz.JkV0wQYJvN/0r4iN7Z2YnvKQ0iA1aFq','STUDENT');

INSERT INTO subjects(name,teacher_id) VALUES ('Java',1);
INSERT INTO tests(subject_id,title,description) VALUES (1,'Java Basics','Intro test');
INSERT INTO questions(test_id,text,multi) VALUES
 (1,'Which are JVM languages?',TRUE),
 (1,'What is the default value of int?',FALSE);
INSERT INTO answer_options(question_id,text,correct) VALUES
 (1,'Java',TRUE),(1,'Kotlin',TRUE),(1,'Python',FALSE),(1,'Scala',TRUE),
 (2,'0',TRUE),(2,'null',FALSE),(2,'undefined',FALSE);
