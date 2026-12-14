-- 所属模块：演示初始化数据，涉及schema.sql中的全部九张表。
-- 执行顺序：选择专用空数据库，执行schema.sql，再执行本文件。
-- 在同一数据库会话中先设置@seed_password_hash为自行生成的BCrypt哈希。
-- 不提供固定密码；以下六个演示账号共用该输入哈希，仅供本地虚构数据演示。
-- 账号：demo_admin、demo_teacher_a、demo_teacher_b、demo_student_a/b/c。
-- 请在MySQL客户端会话中设置变量后SOURCE本文件；不要提交或记录实际密码。
-- 任一业务表已有数据时拒绝执行，不清空、覆盖或悄悄跳过现有记录。

SET NAMES utf8mb4;
SET SESSION time_zone = '+08:00';

DELIMITER $$
CREATE PROCEDURE qa_initialize_demo()
BEGIN
    DECLARE v_count BIGINT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    IF @seed_password_hash IS NULL OR NOT REGEXP_LIKE(
        @seed_password_hash, '^[$]2[aby][$](0[4-9]|[12][0-9]|3[01])[$][./A-Za-z0-9]{53}$', 'c'
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Set @seed_password_hash to a valid BCrypt hash first';
    END IF;

    SELECT (SELECT COUNT(*) FROM users) + (SELECT COUNT(*) FROM courses)
        + (SELECT COUNT(*) FROM questions) + (SELECT COUNT(*) FROM rooms)
        + (SELECT COUNT(*) FROM room_members) + (SELECT COUNT(*) FROM room_invitations)
        + (SELECT COUNT(*) FROM messages) + (SELECT COUNT(*) FROM final_answers)
        + (SELECT COUNT(*) FROM audit_logs) INTO v_count;
    IF v_count <> 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Demo initialization requires nine empty tables';
    END IF;

    START TRANSACTION;
    -- users：1名管理员、2名教师、3名学生；均为虚构账号。
    INSERT INTO users (id, username, display_name, password_hash, role) VALUES
        (1, 'demo_admin', '演示管理员', @seed_password_hash, 'ADMIN'),
        (2, 'demo_teacher_a', '演示教师甲', @seed_password_hash, 'TEACHER'),
        (3, 'demo_teacher_b', '演示教师乙', @seed_password_hash, 'TEACHER'),
        (4, 'demo_student_a', '演示同学甲', @seed_password_hash, 'STUDENT'),
        (5, 'demo_student_b', '演示同学乙', @seed_password_hash, 'STUDENT'),
        (6, 'demo_student_c', '演示同学丙', @seed_password_hash, 'STUDENT');

    -- courses：3门计算机课程。
    INSERT INTO courses (id, name) VALUES (1, 'Java程序设计'), (2, '数据库原理'), (3, '计算机网络');

    -- questions：四种问题状态各一条；初始时间固定，便于复现演示。
    INSERT INTO questions (id, student_id, teacher_id, course_id, title, content, status,
        created_at, resolved_at, closed_at, close_reason) VALUES
        (1, 4, NULL, 1, 'Java接口和抽象类的区别', '学习Java时不清楚接口与抽象类各自适合什么场景，希望结合例子说明。',
            'WAITING', '2026-12-14 09:00:00', NULL, NULL, NULL),
        (2, 4, 2, 2, '数据库左连接结果如何理解', '两张表使用LEFT JOIN后出现空值，想了解它与INNER JOIN的区别。',
            'ANSWERING', '2026-12-14 09:10:00', NULL, NULL, NULL),
        (3, 5, 2, 3, 'TCP和UDP协议的区别', '想了解TCP与UDP在连接、可靠性以及应用场景方面的区别。',
            'RESOLVED', '2026-12-14 09:20:00', '2026-12-14 10:00:00', NULL, NULL),
        (4, 6, 3, 1, '重复发布的循环语句问题', '这是一条用于演示管理员异常关闭流程的重复提问，历史需要保留。',
            'CLOSED', '2026-12-14 09:30:00', NULL, '2026-12-14 10:10:00', '演示：重复问题，保留历史后关闭');

    -- rooms：已接单的三个问题分别建立房间。
    INSERT INTO rooms (id, question_id, created_at) VALUES
        (1, 2, '2026-12-14 09:11:00'), (2, 3, '2026-12-14 09:21:00'), (3, 4, '2026-12-14 09:31:00');

    -- room_members：房间1有教师、提问者与受邀学生，满足三人协同演示。
    INSERT INTO room_members (room_id, user_id, member_type, joined_at) VALUES
        (1, 4, 'QUESTIONER', '2026-12-14 09:11:00'), (1, 2, 'TEACHER', '2026-12-14 09:11:00'),
        (1, 6, 'INVITED', '2026-12-14 09:12:00'),
        (2, 5, 'QUESTIONER', '2026-12-14 09:21:00'), (2, 2, 'TEACHER', '2026-12-14 09:21:00'),
        (3, 6, 'QUESTIONER', '2026-12-14 09:31:00'), (3, 3, 'TEACHER', '2026-12-14 09:31:00');

    -- room_invitations：只放一个已使用的演示邀请，不发布可直接加入的有效令牌。
    INSERT INTO room_invitations (room_id, created_by, token_hash, created_at, expires_at, used_by, used_at)
        VALUES (1, 2, SHA2('already-used-demo-invitation', 256), '2026-12-14 09:11:00',
            '2026-12-14 09:41:00', 6, '2026-12-14 09:12:00');

    -- messages：4条讨论，发送者均属于对应房间。
    INSERT INTO messages (room_id, sender_id, content, created_at) VALUES
        (1, 4, 'LEFT JOIN出现的NULL是不是说明左表也没有记录？', '2026-12-14 09:13:00'),
        (1, 2, '左连接保留左表记录，右表匹配不到时，右侧字段为NULL。', '2026-12-14 09:14:00'),
        (1, 6, '可以用学生表和选课表的例子一起讨论。', '2026-12-14 09:15:00'),
        (2, 2, 'TCP提供有序可靠字节流；UDP按数据报发送，不保证送达和顺序。', '2026-12-14 09:50:00');

    -- final_answers：已解决问题有教师整理的最终答案。
    INSERT INTO final_answers (question_id, teacher_id, content, created_at, updated_at)
        VALUES (3, 2, 'TCP适合需要可靠有序传输的场景，UDP适合允许应用自行处理丢包的报文场景。具体选择需结合业务要求。',
            '2026-12-14 09:55:00', '2026-12-14 09:55:00');

    -- audit_logs：状态变化、邀请、确认和管理员关闭的示例记录。
    INSERT INTO audit_logs (actor_id, action, target_type, target_id, reason, created_at) VALUES
        (2, 'QUESTION_ACCEPT', 'QUESTION', 2, NULL, '2026-12-14 09:11:00'),
        (6, 'INVITATION_USE', 'ROOM', 1, NULL, '2026-12-14 09:12:00'),
        (2, 'QUESTION_ACCEPT', 'QUESTION', 3, NULL, '2026-12-14 09:21:00'),
        (3, 'QUESTION_ACCEPT', 'QUESTION', 4, NULL, '2026-12-14 09:31:00'),
        (5, 'QUESTION_RESOLVE', 'QUESTION', 3, NULL, '2026-12-14 10:00:00'),
        (1, 'QUESTION_CLOSE', 'QUESTION', 4, '演示：重复问题，保留历史后关闭', '2026-12-14 10:10:00');
    COMMIT;
END$$
DELIMITER ;

CALL qa_initialize_demo();
DROP PROCEDURE qa_initialize_demo;
SET @seed_password_hash = NULL;
