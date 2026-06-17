CREATE TABLE category (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  name         VARCHAR(50)  NOT NULL                   COMMENT '分类名称',
  parent_id    BIGINT       NOT NULL DEFAULT 0         COMMENT '父分类 id，0 表示顶级分类',
  sort_order   INT          NOT NULL DEFAULT 0         COMMENT '排序值，越小越靠前',
  create_time  DATETIME     NOT NULL,
  update_time  DATETIME     NOT NULL,
  del_flag     TINYINT      NOT NULL DEFAULT 0         COMMENT '0未删 1已删',
  PRIMARY KEY (id),
  KEY idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章分类';
