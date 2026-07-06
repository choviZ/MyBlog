CREATE TABLE comment (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  article_id    BIGINT       NOT NULL                   COMMENT '所属文章 id',
  parent_id     BIGINT       NOT NULL DEFAULT 0         COMMENT '0=顶级评论，否则=所属顶级评论 id',
  reply_to_id   BIGINT                    DEFAULT NULL  COMMENT '回复某条回复的 id（用于 @ 显示）',
  content       VARCHAR(2000) NOT NULL                  COMMENT '评论内容（纯文本）',
  author_name   VARCHAR(50)  NOT NULL                   COMMENT '评论者昵称',
  author_email  VARCHAR(100)            DEFAULT NULL    COMMENT '评论者邮箱（选填，不公开显示）',
  author_ip     VARCHAR(64)             DEFAULT NULL    COMMENT '评论者 IP（限流用）',
  user_id       BIGINT                   DEFAULT NULL   COMMENT '登录用户 id（管理员评论时记录）',
  create_time   DATETIME     NOT NULL,
  update_time   DATETIME     NOT NULL,
  del_flag      TINYINT      NOT NULL DEFAULT 0         COMMENT '0未删 1已删',
  PRIMARY KEY (id),
  KEY idx_article_create (article_id, create_time),
  KEY idx_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf2mb4 COMMENT='评论';
