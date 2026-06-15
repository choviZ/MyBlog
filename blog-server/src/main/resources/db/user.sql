CREATE TABLE user (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  username      VARCHAR(64)  NOT NULL                COMMENT '登录用户名',
  password      VARCHAR(100) NOT NULL                COMMENT 'BCrypt 加密后的密码',
  nickname      VARCHAR(64)           DEFAULT NULL   COMMENT '昵称',
  avatar_url    VARCHAR(500)          DEFAULT NULL   COMMENT '头像 URL',
  create_time   DATETIME     NOT NULL,
  update_time   DATETIME     NOT NULL,
  del_flag      TINYINT      NOT NULL DEFAULT 0     COMMENT '0未删 1已删',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';
