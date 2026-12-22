-- 所属模块：数据库结构；MySQL 8.0.16及以上，建议MySQL 8.4。
-- 涉及表：users用户、courses课程、questions问题、rooms答疑室、
-- room_members成员、room_invitations邀请、messages消息、final_answers答案、audit_logs审计。
-- 执行前选择专用数据库，例如USE qa_demo；本文件不会创建、切换或删除数据库。
-- 所有时间字段按北京时间写入与读取；应用连接需使用相同时间约定。
-- 本脚本仅用于空库初始化，不是升级迁移；重复执行会报表已存在，不覆盖已有数据。
-- 保留普通唯一约束和外键；不包含ACK、发送去重、连续序号和专项并发锁方案。

SET NAMES utf8mb4;
SET SESSION time_zone = '+08:00';

-- users：用户表。角色由服务端控制，公开注册只能创建STUDENT。
CREATE TABLE users (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '唯一登录名',
    display_name VARCHAR(50) NOT NULL COMMENT '页面显示名，不使用真实敏感信息',
    password_hash VARCHAR(100) NOT NULL COMMENT '登录密码；本演示系统直接明文存储（仅限毕设演示，真实系统必须哈希加密）',
    role VARCHAR(16) NOT NULL COMMENT 'STUDENT学生、TEACHER教师、ADMIN管理员',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '账号是否启用',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username),
    CONSTRAINT ck_users_role CHECK (role IN ('STUDENT', 'TEACHER', 'ADMIN')),
    CONSTRAINT ck_users_enabled CHECK (enabled IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户账号';

-- courses：课程表。停用课程不再接受新问题，已有问题关联保留。
CREATE TABLE courses (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '课程名称',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    UNIQUE KEY uk_courses_name (name),
    CONSTRAINT ck_courses_enabled CHECK (enabled IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程分类';

-- questions：问题表。四种状态及归属、确认解决等规则由业务层共同校验。
CREATE TABLE questions (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    student_id BIGINT UNSIGNED NOT NULL,
    teacher_id BIGINT UNSIGNED NULL,
    course_id BIGINT UNSIGNED NOT NULL,
    title VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'WAITING',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    resolved_at DATETIME(3) NULL,
    closed_at DATETIME(3) NULL,
    close_reason VARCHAR(500) NULL,
    PRIMARY KEY (id),
    KEY idx_questions_course_status_time (course_id, status, created_at, id),
    KEY idx_questions_status_time (status, created_at, id),
    KEY idx_questions_student_time (student_id, created_at, id),
    KEY idx_questions_teacher_time (teacher_id, created_at, id),
    CONSTRAINT fk_questions_student FOREIGN KEY (student_id) REFERENCES users(id),
    CONSTRAINT fk_questions_teacher FOREIGN KEY (teacher_id) REFERENCES users(id),
    CONSTRAINT fk_questions_course FOREIGN KEY (course_id) REFERENCES courses(id),
    CONSTRAINT ck_questions_status CHECK (status IN ('WAITING', 'ANSWERING', 'RESOLVED', 'CLOSED')),
    CONSTRAINT ck_questions_title CHECK (CHAR_LENGTH(title) BETWEEN 5 AND 100),
    CONSTRAINT ck_questions_content CHECK (CHAR_LENGTH(content) BETWEEN 10 AND 5000)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='学习问题';

-- rooms：答疑室表。一个接单问题对应一个房间，不维护房间连续消息序号。
CREATE TABLE rooms (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    question_id BIGINT UNSIGNED NOT NULL,
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    UNIQUE KEY uk_rooms_question (question_id),
    CONSTRAINT fk_rooms_question FOREIGN KEY (question_id) REFERENCES questions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='问题答疑室';

-- room_members：成员表。移除使用active=0，历史不删除；角色与10人上限由服务端校验。
CREATE TABLE room_members (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    room_id BIGINT UNSIGNED NOT NULL,
    user_id BIGINT UNSIGNED NOT NULL,
    member_type VARCHAR(16) NOT NULL COMMENT 'QUESTIONER提问者、TEACHER负责教师、INVITED受邀学生',
    joined_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    UNIQUE KEY uk_room_members_room_user (room_id, user_id),
    KEY idx_room_members_user_active (user_id, active, room_id),
    CONSTRAINT fk_room_members_room FOREIGN KEY (room_id) REFERENCES rooms(id),
    CONSTRAINT fk_room_members_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT ck_room_members_type CHECK (member_type IN ('QUESTIONER', 'TEACHER', 'INVITED')),
    CONSTRAINT ck_room_members_active CHECK (active IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='答疑室成员';

-- room_invitations：邀请表。仅存SHA-256十六进制哈希，原始令牌生成后返回给教师。
CREATE TABLE room_invitations (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    room_id BIGINT UNSIGNED NOT NULL,
    created_by BIGINT UNSIGNED NOT NULL,
    token_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    expires_at DATETIME(3) NOT NULL,
    used_by BIGINT UNSIGNED NULL,
    used_at DATETIME(3) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_room_invitations_token (token_hash),
    KEY idx_room_invitations_room_expiry (room_id, expires_at),
    CONSTRAINT fk_room_invitations_room FOREIGN KEY (room_id) REFERENCES rooms(id),
    CONSTRAINT fk_room_invitations_creator FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT fk_room_invitations_user FOREIGN KEY (used_by) REFERENCES users(id),
    CONSTRAINT ck_room_invitations_expiry CHECK (expires_at > created_at),
    CONSTRAINT ck_room_invitations_used CHECK (
        (used_by IS NULL AND used_at IS NULL) OR (used_by IS NOT NULL AND used_at IS NOT NULL)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='一次性成员邀请';

-- messages：消息表。有效文字先保存再推送；不包含clientMessageId、seq或重试去重索引。
CREATE TABLE messages (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    room_id BIGINT UNSIGNED NOT NULL,
    sender_id BIGINT UNSIGNED NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    hidden BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    KEY idx_messages_room_time (room_id, created_at, id),
    KEY idx_messages_sender (sender_id),
    CONSTRAINT fk_messages_room FOREIGN KEY (room_id) REFERENCES rooms(id),
    CONSTRAINT fk_messages_sender FOREIGN KEY (sender_id) REFERENCES users(id),
    CONSTRAINT ck_messages_content CHECK (CHAR_LENGTH(content) BETWEEN 1 AND 2000),
    CONSTRAINT ck_messages_hidden CHECK (hidden IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='纯文字讨论记录';

-- final_answers：最终答案表。一个问题一份当前答案，负责教师在答疑中维护。
CREATE TABLE final_answers (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    question_id BIGINT UNSIGNED NOT NULL,
    teacher_id BIGINT UNSIGNED NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    UNIQUE KEY uk_final_answers_question (question_id),
    CONSTRAINT fk_final_answers_question FOREIGN KEY (question_id) REFERENCES questions(id),
    CONSTRAINT fk_final_answers_teacher FOREIGN KEY (teacher_id) REFERENCES users(id),
    CONSTRAINT ck_final_answers_content CHECK (CHAR_LENGTH(content) BETWEEN 1 AND 5000)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='教师整理的最终答案';

-- audit_logs：审计表。记录管理读取、成员与状态变化；对象用类型和ID标识，不级联删除。
CREATE TABLE audit_logs (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    actor_id BIGINT UNSIGNED NOT NULL,
    action VARCHAR(64) NOT NULL,
    target_type VARCHAR(32) NOT NULL,
    target_id BIGINT UNSIGNED NOT NULL,
    reason VARCHAR(500) NULL,
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    KEY idx_audit_logs_time (created_at, id),
    KEY idx_audit_logs_actor_time (actor_id, created_at, id),
    KEY idx_audit_logs_target (target_type, target_id),
    CONSTRAINT fk_audit_logs_actor FOREIGN KEY (actor_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='管理与业务操作审计';
