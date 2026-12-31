-- ============================================================
-- 大学成绩管理系统 数据库建表脚本
-- 数据库：MySQL 8.0
-- 说明：脚本会重建全部表，请勿在生产环境直接执行
-- ============================================================

DROP DATABASE IF EXISTS grade_management;
CREATE DATABASE grade_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE grade_management;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ------------------------------------------------------------
-- 1. 院系表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS department;
CREATE TABLE department (
    id   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name VARCHAR(50)  NOT NULL COMMENT '院系名称',
    code VARCHAR(20)  NOT NULL COMMENT '院系编码',
    PRIMARY KEY (id),
    UNIQUE KEY uk_department_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '院系信息';

-- ------------------------------------------------------------
-- 2. 专业表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS major;
CREATE TABLE major (
    id            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    name          VARCHAR(50) NOT NULL COMMENT '专业名称',
    code          VARCHAR(20) NOT NULL COMMENT '专业编码',
    department_id BIGINT      NOT NULL COMMENT '所属院系',
    PRIMARY KEY (id),
    UNIQUE KEY uk_major_code (code),
    KEY idx_major_department (department_id),
    CONSTRAINT fk_major_department FOREIGN KEY (department_id) REFERENCES department (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '专业信息';

-- ------------------------------------------------------------
-- 3. 班级表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS clazz;
CREATE TABLE clazz (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    name       VARCHAR(50) NOT NULL COMMENT '班级名称',
    grade_year INT         NOT NULL COMMENT '年级，例如 2024',
    major_id   BIGINT      NOT NULL COMMENT '所属专业',
    PRIMARY KEY (id),
    UNIQUE KEY uk_clazz_name (name),
    KEY idx_clazz_major (major_id),
    CONSTRAINT fk_clazz_major FOREIGN KEY (major_id) REFERENCES major (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '班级信息';

-- ------------------------------------------------------------
-- 4. 学生表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS student;
CREATE TABLE student (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    student_no  VARCHAR(20) NOT NULL COMMENT '学号',
    name        VARCHAR(30) NOT NULL COMMENT '姓名',
    gender      VARCHAR(4)  NOT NULL DEFAULT '男' COMMENT '性别',
    clazz_id    BIGINT      NOT NULL COMMENT '所属班级',
    phone       VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    enroll_year INT         DEFAULT NULL COMMENT '入学年份',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态，1 在读 0 离校',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_student_clazz (clazz_id),
    CONSTRAINT fk_student_clazz FOREIGN KEY (clazz_id) REFERENCES clazz (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学生信息';

-- ------------------------------------------------------------
-- 5. 教师表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS teacher;
CREATE TABLE teacher (
    id            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    teacher_no    VARCHAR(20) NOT NULL COMMENT '工号',
    name          VARCHAR(30) NOT NULL COMMENT '姓名',
    title         VARCHAR(20) DEFAULT NULL COMMENT '职称',
    department_id BIGINT      DEFAULT NULL COMMENT '所属院系',
    phone         VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    PRIMARY KEY (id),
    UNIQUE KEY uk_teacher_no (teacher_no),
    KEY idx_teacher_department (department_id),
    CONSTRAINT fk_teacher_department FOREIGN KEY (department_id) REFERENCES department (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '教师信息';

-- ------------------------------------------------------------
-- 6. 课程表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS course;
CREATE TABLE course (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_no     VARCHAR(20)  NOT NULL COMMENT '课程编号',
    name          VARCHAR(50)  NOT NULL COMMENT '课程名称',
    credit        DECIMAL(3,1) NOT NULL COMMENT '学分',
    hours         INT          NOT NULL DEFAULT 0 COMMENT '学时',
    course_type   VARCHAR(20)  NOT NULL DEFAULT '必修' COMMENT '课程性质，必修、选修、实践',
    department_id BIGINT       DEFAULT NULL COMMENT '开课院系',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_no (course_no),
    KEY idx_course_department (department_id),
    CONSTRAINT fk_course_department FOREIGN KEY (department_id) REFERENCES department (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '课程信息';

-- ------------------------------------------------------------
-- 7. 开课表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS course_offering;
CREATE TABLE course_offering (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_id  BIGINT      NOT NULL COMMENT '课程',
    teacher_id BIGINT      NOT NULL COMMENT '授课教师',
    clazz_id   BIGINT      NOT NULL COMMENT '授课班级',
    semester   VARCHAR(20) NOT NULL COMMENT '学期，例如 2026-2027-1',
    exam_type  VARCHAR(10) NOT NULL DEFAULT '考试' COMMENT '考核方式，考试或考查',
    status     TINYINT     NOT NULL DEFAULT 0 COMMENT '成绩状态，0 未提交 1 已提交',
    PRIMARY KEY (id),
    UNIQUE KEY uk_offering (course_id, clazz_id, semester),
    KEY idx_offering_teacher (teacher_id),
    KEY idx_offering_clazz (clazz_id),
    CONSTRAINT fk_offering_course FOREIGN KEY (course_id) REFERENCES course (id),
    CONSTRAINT fk_offering_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id),
    CONSTRAINT fk_offering_clazz FOREIGN KEY (clazz_id) REFERENCES clazz (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '开课信息';

-- ------------------------------------------------------------
-- 8. 成绩表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS score;
CREATE TABLE score (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    offering_id BIGINT       NOT NULL COMMENT '开课记录',
    student_id  BIGINT       NOT NULL COMMENT '学生',
    usual_score DECIMAL(5,2) DEFAULT NULL COMMENT '平时成绩',
    exam_score  DECIMAL(5,2) DEFAULT NULL COMMENT '期末成绩',
    total_score DECIMAL(5,2) DEFAULT NULL COMMENT '总评成绩',
    grade_point DECIMAL(3,1) DEFAULT NULL COMMENT '绩点',
    remark      VARCHAR(100) DEFAULT NULL COMMENT '备注',
    update_time DATETIME     DEFAULT NULL COMMENT '录入时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_score (offering_id, student_id),
    KEY idx_score_student (student_id),
    CONSTRAINT fk_score_offering FOREIGN KEY (offering_id) REFERENCES course_offering (id),
    CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES student (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学生成绩';

-- ------------------------------------------------------------
-- 9. 系统账号表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(30)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT '登录密码，教学演示阶段存明文',
    real_name   VARCHAR(30)  NOT NULL COMMENT '姓名',
    role        VARCHAR(20)  NOT NULL COMMENT '角色，ADMIN、TEACHER、STUDENT',
    ref_id      BIGINT       DEFAULT NULL COMMENT '关联学生或教师主键',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态，1 启用 0 停用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统账号';

SET FOREIGN_KEY_CHECKS = 1;
