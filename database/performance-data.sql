-- 所属模块：正常负载测试数据，仅在独立、可丢弃的性能测试库执行。
-- 新增表数据：users、questions、rooms、room_members、messages；不创建任何表结构。
-- 前置：该测试库已依次执行schema.sql、seed.sql，且没有其他业务写入。
-- 同一会话设置@allow_performance_seed=1，并设置@load_password_hash为自行生成的BCrypt哈希。
-- 结果：总计10000条问题、100000条消息；新增100名学生、20个答疑室。
-- load_student_001至load_student_100每5人分一室，各室另含demo_teacher_a，总人数6。
-- 仅准备数据，不代表已通过100连接或延迟测试；没有ACK、去重或补取逻辑。
-- 检查不通过会拒绝执行，禁止对真实教学库或开发库执行。

SET NAMES utf8mb4;
SET SESSION time_zone = '+08:00';

DELIMITER $$
CREATE PROCEDURE qa_initialize_performance()
BEGIN
    DECLARE v_user_base BIGINT UNSIGNED;
    DECLARE v_question_base BIGINT UNSIGNED;
    DECLARE v_room_base BIGINT UNSIGNED;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        DROP TEMPORARY TABLE IF EXISTS qa_numbers;
        RESIGNAL;
    END;

    IF COALESCE(@allow_performance_seed, 0) <> 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Independent test database confirmation required';
    END IF;
    IF @load_password_hash IS NULL OR NOT REGEXP_LIKE(
        @load_password_hash, '^[$]2[aby][$](0[4-9]|[12][0-9]|3[01])[$][./A-Za-z0-9]{53}$', 'c'
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Set @load_password_hash to a valid BCrypt hash first';
    END IF;
    IF (SELECT COUNT(*) FROM users) <> 6 OR (SELECT COUNT(*) FROM courses) <> 3
        OR (SELECT COUNT(*) FROM questions) <> 4 OR (SELECT COUNT(*) FROM rooms) <> 3
        OR (SELECT COUNT(*) FROM room_members) <> 7 OR (SELECT COUNT(*) FROM messages) <> 4
        OR (SELECT COUNT(*) FROM room_invitations) <> 1 OR (SELECT COUNT(*) FROM final_answers) <> 1
        OR (SELECT COUNT(*) FROM audit_logs) <> 6
        OR NOT EXISTS (SELECT 1 FROM users WHERE id = 2 AND username = 'demo_teacher_a' AND role = 'TEACHER')
        OR NOT EXISTS (SELECT 1 FROM users WHERE id = 4 AND username = 'demo_student_a' AND role = 'STUDENT')
    THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Requires an untouched seed.sql test dataset';
    END IF;

    SELECT MAX(id) INTO v_user_base FROM users;
    SELECT MAX(id) INTO v_question_base FROM questions;
    SELECT MAX(id) INTO v_room_base FROM rooms;

    -- 会话临时辅助表：生成1至100000，避免递归深度限制；执行完即删除。
    CREATE TEMPORARY TABLE qa_numbers (n INT UNSIGNED NOT NULL PRIMARY KEY) ENGINE=InnoDB;
    INSERT INTO qa_numbers (n)
    SELECT 1 + a.n + 10*b.n + 100*c.n + 1000*d.n + 10000*e.n
    FROM (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
        UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) a
    CROSS JOIN (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
        UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) b
    CROSS JOIN (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
        UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) c
    CROSS JOIN (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
        UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) d
    CROSS JOIN (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
        UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) e;

    START TRANSACTION;
    -- users：100名虚构学生，共用外部输入的测试密码哈希。
    INSERT INTO users (id, username, display_name, password_hash, role)
    SELECT v_user_base+n, CONCAT('load_student_', LPAD(n, 3, '0')),
        CONCAT('压测同学', n), @load_password_hash, 'STUDENT'
    FROM qa_numbers WHERE n <= 100 ORDER BY n;

    -- questions：补足10000条；前20条为已接单，其余为待接单。
    INSERT INTO questions (id, student_id, teacher_id, course_id, title, content, status, created_at)
    SELECT v_question_base+n,
        v_user_base + IF(n <= 20, (n-1)*5+1, MOD(n-1, 100)+1),
        IF(n <= 20, 2, NULL), MOD(n-1, 3)+1,
        CONCAT('性能测试问题第', LPAD(n, 5, '0'), '条'),
        '用于独立测试库的虚构问题，供列表分页与房间消息测试使用，不代表真实师生数据。',
        IF(n <= 20, 'ANSWERING', 'WAITING'), '2026-12-14 11:00:00'
    FROM qa_numbers WHERE n <= 9996 ORDER BY n;

    -- rooms：20个可供授权用户正常进入的答疑室。
    INSERT INTO rooms (id, question_id, created_at)
    SELECT v_room_base+n, v_question_base+n, '2026-12-14 11:01:00'
    FROM qa_numbers WHERE n <= 20 ORDER BY n;

    -- room_members：每室1名教师+5名学生，首名学生为问题提出者。
    INSERT INTO room_members (room_id, user_id, member_type, joined_at)
    SELECT v_room_base+n, 2, 'TEACHER', '2026-12-14 11:01:00'
    FROM qa_numbers WHERE n <= 20;
    INSERT INTO room_members (room_id, user_id, member_type, joined_at)
    SELECT v_room_base+FLOOR((n-1)/5)+1, v_user_base+n,
        IF(MOD(n-1, 5)=0, 'QUESTIONER', 'INVITED'), '2026-12-14 11:01:00'
    FROM qa_numbers WHERE n <= 100;

    -- messages：补足100000条；每条发送者均为对应房间学生成员。
    INSERT INTO messages (room_id, sender_id, content, created_at)
    SELECT v_room_base+FLOOR(MOD(n-1, 100)/5)+1,
        v_user_base+MOD(n-1, 100)+1, CONCAT('虚构性能历史消息，第', n, '条。'),
        TIMESTAMPADD(MICROSECOND, n*1000, CAST('2026-12-14 11:02:00' AS DATETIME(3)))
    FROM qa_numbers WHERE n <= 99996 ORDER BY n;
    COMMIT;
    DROP TEMPORARY TABLE qa_numbers;
END$$
DELIMITER ;

CALL qa_initialize_performance();
DROP PROCEDURE qa_initialize_performance;
SET @allow_performance_seed = NULL;
SET @load_password_hash = NULL;

-- 执行后自查数量。连接及延迟仍需后续真实压测。
SELECT (SELECT COUNT(*) FROM questions) AS question_count,
       (SELECT COUNT(*) FROM messages) AS message_count,
       (SELECT COUNT(*) FROM users WHERE username LIKE 'load_student_%') AS load_student_count;
