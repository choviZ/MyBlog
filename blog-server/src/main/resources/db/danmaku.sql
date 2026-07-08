CREATE TABLE danmaku (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  content      VARCHAR(100) NOT NULL             COMMENT '弹幕内容',
  author_name  VARCHAR(50)  NOT NULL             COMMENT '访客昵称（IP 哈希生成 或 博主）',
  author_ip    VARCHAR(64)            DEFAULT NULL COMMENT '访客 IP（限流用）',
  user_id      BIGINT                 DEFAULT NULL COMMENT '登录用户 id',
  create_time  DATETIME     NOT NULL,
  update_time  DATETIME     NOT NULL,
  del_flag     TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='首页弹幕';
