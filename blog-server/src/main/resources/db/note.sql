CREATE TABLE note (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  content     TEXT         NOT NULL                   COMMENT '正文 Markdown',
  images      VARCHAR(2000)         DEFAULT NULL      COMMENT '图片 URL JSON 数组',
  create_time DATETIME     NOT NULL,
  update_time DATETIME     NOT NULL,
  del_flag    TINYINT      NOT NULL DEFAULT 0         COMMENT '0未删 1已删',
  PRIMARY KEY (id),
  KEY idx_create (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小计';
