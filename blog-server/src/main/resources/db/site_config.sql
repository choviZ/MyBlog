CREATE TABLE site_config (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  site_name    VARCHAR(100) NOT NULL                   COMMENT '站点名称',
  slogan       VARCHAR(200) NOT NULL DEFAULT ''        COMMENT '首页标语',
  create_time  DATETIME     NOT NULL,
  update_time  DATETIME     NOT NULL,
  del_flag     TINYINT      NOT NULL DEFAULT 0         COMMENT '0未删 1已删',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站点配置(单行表)';

INSERT INTO site_config (id, site_name, slogan, create_time, update_time)
VALUES (1, 'vv9的小站', '行到水穷处，坐看云起时。', NOW(), NOW());
