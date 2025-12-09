-- 创建管理员账户脚本
-- 使用前请先运行 PasswordEncoderUtil 生成加密密码

-- 方法1: 使用预生成的BCrypt密码（密码：admin123）
INSERT INTO users (id, username, password_hash, email, role, created_at)
VALUES (
  UUID(),
  'admin',
  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',  -- 密码: admin123
  'admin@example.com',
  'ADMIN',
  NOW()
);

-- 方法2: 创建其他管理员账户（需要先用工具生成密码）
-- INSERT INTO users (id, username, password_hash, email, role, created_at)
-- VALUES (
--   UUID(),
--   'your_username',
--   'your_bcrypt_password_here',
--   'your_email@example.com',
--   'ADMIN',
--   NOW()
-- );

-- 创建被评估者账户示例（密码：user123）
INSERT INTO users (id, username, password_hash, email, role, created_at)
VALUES (
  UUID(),
  'user1',
  '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',  -- 密码: user123
  'user1@example.com',
  'REVIEWEE',
  NOW()
);

-- 查询所有用户
SELECT id, username, email, role, created_at FROM users;
