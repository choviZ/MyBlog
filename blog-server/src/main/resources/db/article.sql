CREATE TABLE article (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  title        VARCHAR(200) NOT NULL                   COMMENT '标题',
  summary      VARCHAR(500)          DEFAULT NULL      COMMENT '摘要',
  content      MEDIUMTEXT   NOT NULL                   COMMENT '正文 Markdown',
  cover_url    VARCHAR(500)          DEFAULT NULL      COMMENT '封面图 URL',
  status       TINYINT      NOT NULL DEFAULT 1         COMMENT '0草稿 1已发布',
  view_count   INT          NOT NULL DEFAULT 0         COMMENT '浏览量',
  category_id  BIGINT       NOT NULL DEFAULT 0         COMMENT '分类 id，本轮恒为 0',
  create_time  DATETIME     NOT NULL,
  update_time  DATETIME     NOT NULL,
  del_flag     TINYINT      NOT NULL DEFAULT 0         COMMENT '0未删 1已删',
  PRIMARY KEY (id),
  KEY idx_status_create (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='博客文章';
