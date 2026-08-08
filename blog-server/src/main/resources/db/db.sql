-- ============================================================
-- 表结构汇总(建表顺序按依赖关系排列;无外键约束,顺序仅用于可读性)
-- ============================================================

-- 用户(被 article / comment / visitor_log / danmaku 引用)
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

-- 文章分类(被 article 引用)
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

-- 博客文章(被 comment / visitor_log 引用)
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

-- 小记(独立表)
CREATE TABLE note (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  content     TEXT         NOT NULL                   COMMENT '正文 Markdown',
  images      VARCHAR(2000)         DEFAULT NULL      COMMENT '图片 URL JSON 数组',
  create_time DATETIME     NOT NULL,
  update_time DATETIME     NOT NULL,
  del_flag    TINYINT      NOT NULL DEFAULT 0         COMMENT '0未删 1已删',
  PRIMARY KEY (id),
  KEY idx_create (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小记';

-- 评论(引用 article / user)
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论';

-- 访客日志(引用 article / user)
CREATE TABLE visitor_log (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  ip           VARCHAR(64)  NOT NULL             COMMENT '访客 IP（与 comment.author_ip 一致，存全量）',
  ip_hash      INT          NOT NULL             COMMENT 'IP 哈希（聚合统计用，避免运行时对 IP 做 hash）',
  path         VARCHAR(500) NOT NULL             COMMENT 'SPA 路由路径，如 /article/123',
  route_name   VARCHAR(50)            DEFAULT NULL COMMENT '命名路由，如 article-detail',
  article_id   BIGINT                 DEFAULT NULL COMMENT '若为文章详情，记录文章 id（前端解析后传入）',
  referer      VARCHAR(500)           DEFAULT NULL COMMENT 'Referer',
  user_agent   VARCHAR(500)           DEFAULT NULL COMMENT 'UA（截断至 500）',
  user_id      BIGINT                 DEFAULT NULL COMMENT '若登录则记录',
  session_id   VARCHAR(64)            DEFAULT NULL COMMENT '前端 localStorage 生成的会话指纹',
  create_time  DATETIME     NOT NULL,
  update_time  DATETIME     NOT NULL,
  del_flag     TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_create_time (create_time),
  KEY idx_ip_time (ip, create_time),
  KEY idx_article (article_id),
  KEY idx_ip_hash (ip_hash)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='访客日志';

-- 首页弹幕(引用 user)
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

-- 站点配置(单行表,固定 id=1)
CREATE TABLE site_config (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  site_name    VARCHAR(100) NOT NULL                   COMMENT '站点名称',
  slogan       VARCHAR(200) NOT NULL DEFAULT ''        COMMENT '首页标语',
  create_time  DATETIME     NOT NULL,
  update_time  DATETIME     NOT NULL,
  del_flag     TINYINT      NOT NULL DEFAULT 0         COMMENT '0未删 1已删',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站点配置(单行表)';
