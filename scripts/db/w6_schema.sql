-- W6 登录用户与 Workflow 历史表结构。
-- 本文件只包含结构，不含任何口令或真实密钥。
-- 初始化顺序：
--   1. 用 MySQL 管理员执行本文件；
--   2. 创建应用账号 ai_chat_app（口令自行生成，不提交）；
--   3. 授权 ai_chat.*；
--   4. 用 BCrypt 生成口令哈希后插入 admin 用户。

CREATE DATABASE IF NOT EXISTS ai_chat
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE ai_chat;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  display_name VARCHAR(64),
  role VARCHAR(32) NOT NULL DEFAULT 'USER',
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS workflow_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  run_id VARCHAR(64) NOT NULL UNIQUE,
  user_id BIGINT NOT NULL,
  title VARCHAR(200),
  task_content TEXT,
  status VARCHAR(32) NOT NULL,
  result_json LONGTEXT,
  citations_json LONGTEXT,
  trace_id VARCHAR(32),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_user_created (user_id, created_at),
  CONSTRAINT fk_task_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 应用账号示例（口令请替换为本机随机值，不要把真实口令提交到仓库）：
-- CREATE USER IF NOT EXISTS 'ai_chat_app'@'localhost' IDENTIFIED BY '<strong-password>';
-- ALTER USER 'ai_chat_app'@'localhost' IDENTIFIED BY '<strong-password>';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON ai_chat.* TO 'ai_chat_app'@'localhost';

-- 管理员示例（先替换 <bcrypt-hash>）：
-- INSERT INTO users (username, password_hash, display_name, role, enabled)
-- VALUES ('admin', '<bcrypt-hash>', '管理员', 'ADMIN', 1)
-- ON DUPLICATE KEY UPDATE password_hash = VALUES(password_hash), role = 'ADMIN', enabled = 1;
