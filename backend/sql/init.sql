-- =============================================================================
-- 哈军工红色基因库 · 哈尔滨工程大学红色资源数据检索系统
-- PostgreSQL 18 + pgvector + pg_trgm 初始化建表脚本
-- 执行前提：已创建并连接至数据库 red_resources
-- =============================================================================

-- 1. 启用必要扩展
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- =============================================================================
-- 表 1：sys_user（统一用户与管理员表）
-- =============================================================================
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT       PRIMARY KEY,
    name        VARCHAR(64)  NOT NULL,
    number      VARCHAR(64)  NOT NULL,
    password    VARCHAR(128),
    dept        VARCHAR(128),
    role        VARCHAR(32)  NOT NULL DEFAULT 'USER',
    status      SMALLINT     NOT NULL DEFAULT 1,
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_user_number UNIQUE (number),
    CONSTRAINT chk_sys_user_role CHECK (role IN ('USER', 'ADMIN', 'SUPER_ADMIN')),
    CONSTRAINT chk_sys_user_status CHECK (status IN (0, 1))
);

COMMENT ON TABLE  sys_user             IS '统一用户表（师生与管理员合并，通过 role 区分权限，适配学校 SSO）';
COMMENT ON COLUMN sys_user.id          IS '主键（雪花ID）';
COMMENT ON COLUMN sys_user.name        IS '用户姓名（同时用于前台防截屏与下载水印）';
COMMENT ON COLUMN sys_user.number      IS '学工号/登录账号（全局唯一）';
COMMENT ON COLUMN sys_user.password    IS 'BCrypt 密码哈希（SSO 首次映射用户可为空）';
COMMENT ON COLUMN sys_user.dept        IS '所属院系/部门（可选，SSO 同步）';
COMMENT ON COLUMN sys_user.role        IS '角色：USER-普通师生, ADMIN-管理员, SUPER_ADMIN-超级管理员';
COMMENT ON COLUMN sys_user.status      IS '账号状态：1-正常, 0-禁用';
COMMENT ON COLUMN sys_user.create_time IS '创建时间';
COMMENT ON COLUMN sys_user.update_time IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_sys_user_role_status ON sys_user (role, status);

-- =============================================================================
-- 表 2：resource（馆藏红色资源主表）
-- =============================================================================
CREATE TABLE IF NOT EXISTS resource (
    id             BIGINT       PRIMARY KEY,
    resource_code  VARCHAR(64)  NOT NULL,
    name           VARCHAR(512) NOT NULL,
    description    TEXT,
    resource_time  VARCHAR(64),
    year_start     SMALLINT,
    year_end       SMALLINT,
    resource_type  VARCHAR(32)  NOT NULL,
    cover_url      VARCHAR(512),
    view_count     BIGINT       NOT NULL DEFAULT 0,
    download_count BIGINT       NOT NULL DEFAULT 0,
    is_recommended BOOLEAN      NOT NULL DEFAULT FALSE,
    ext_info       JSONB        NOT NULL DEFAULT '{}'::jsonb,
    vector_status  VARCHAR(20)  NOT NULL DEFAULT 'NONE',
    status         SMALLINT     NOT NULL DEFAULT 0,
    is_deleted     SMALLINT     NOT NULL DEFAULT 0,
    create_by      BIGINT,
    update_by      BIGINT,
    create_time    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_resource_type CHECK (
        resource_type IN (
            'PAPER', 'NEWSPAPER', 'BOOK', 'VIDEO', 'RELIC',
            'FILM', 'STORY', 'ARCHIVE', 'VENUE', 'MEDIA_REPORT'
        )
    ),
    CONSTRAINT chk_resource_status CHECK (status IN (0, 1, 2)),
    CONSTRAINT chk_resource_vector_status CHECK (vector_status IN ('NONE', 'PENDING', 'COMPLETED', 'FAILED')),
    CONSTRAINT chk_resource_deleted CHECK (is_deleted IN (0, 1))
);

COMMENT ON TABLE  resource                IS '馆藏红色资源主表（单主表 + JSONB 扩展兼容十类馆藏）';
COMMENT ON COLUMN resource.id             IS '主键（雪花ID）';
COMMENT ON COLUMN resource.resource_code  IS '馆藏资源编号（如 HJG-WW-1954-001，未删除记录唯一）';
COMMENT ON COLUMN resource.name           IS '资源名称/标题';
COMMENT ON COLUMN resource.description    IS '资源简介/内容摘要';
COMMENT ON COLUMN resource.resource_time  IS '原始年代/时间文本（兼容 1992/6/29、50-60年代、1957-1959年 等）';
COMMENT ON COLUMN resource.year_start     IS '规范化起始年份（整型，用于年份区间筛选与排序）';
COMMENT ON COLUMN resource.year_end       IS '规范化结束年份（整型，用于年份区间筛选与排序）';
COMMENT ON COLUMN resource.resource_type  IS '资源类型：PAPER/NEWSPAPER/BOOK/VIDEO/RELIC/FILM/STORY/ARCHIVE/VENUE/MEDIA_REPORT';
COMMENT ON COLUMN resource.cover_url      IS '封面图 MinIO 相对对象路径（ObjectKey）';
COMMENT ON COLUMN resource.view_count     IS '累计浏览量';
COMMENT ON COLUMN resource.download_count IS '累计下载量';
COMMENT ON COLUMN resource.is_recommended IS '是否前台精选推荐';
COMMENT ON COLUMN resource.ext_info       IS '各资源类型特有扩展属性 JSONB（按接口文档第三节约定 Key）';
COMMENT ON COLUMN resource.vector_status  IS '向量化状态：NONE-未开始, PENDING-解析中, COMPLETED-已完成, FAILED-失败';
COMMENT ON COLUMN resource.status         IS '发布状态：0-草稿, 1-已发布, 2-已下架';
COMMENT ON COLUMN resource.is_deleted     IS '逻辑删除标记：0-正常, 1-已删除';
COMMENT ON COLUMN resource.create_by      IS '创建人 sys_user.id';
COMMENT ON COLUMN resource.update_by      IS '最后更新人 sys_user.id';
COMMENT ON COLUMN resource.create_time    IS '入库时间';
COMMENT ON COLUMN resource.update_time    IS '更新时间';

-- 逻辑删除兼容的部分唯一索引：同一编号逻辑删除后可重新录入
CREATE UNIQUE INDEX IF NOT EXISTS uk_resource_code_active
    ON resource (resource_code) WHERE is_deleted = 0;

-- 常规筛选与排序索引
CREATE INDEX IF NOT EXISTS idx_resource_type_status
    ON resource (resource_type, status) WHERE is_deleted = 0;
CREATE INDEX IF NOT EXISTS idx_resource_recommended
    ON resource (is_recommended, update_time DESC) WHERE is_deleted = 0 AND status = 1;
CREATE INDEX IF NOT EXISTS idx_resource_years
    ON resource (year_start, year_end) WHERE is_deleted = 0;
CREATE INDEX IF NOT EXISTS idx_resource_view_count
    ON resource (view_count DESC) WHERE is_deleted = 0 AND status = 1;
CREATE INDEX IF NOT EXISTS idx_resource_download_count
    ON resource (download_count DESC) WHERE is_deleted = 0 AND status = 1;
CREATE INDEX IF NOT EXISTS idx_resource_create_time
    ON resource (create_time DESC) WHERE is_deleted = 0;

-- JSONB 扩展字段与中文模糊检索 GIN 索引
CREATE INDEX IF NOT EXISTS idx_resource_ext_info_gin
    ON resource USING GIN (ext_info jsonb_path_ops);
CREATE INDEX IF NOT EXISTS idx_resource_name_trgm
    ON resource USING GIN (name gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_resource_desc_trgm
    ON resource USING GIN (description gin_trgm_ops);

-- =============================================================================
-- 表 3：resource_file（资源附件与外链表，与 resource 为 1:N 关系）
-- =============================================================================
CREATE TABLE IF NOT EXISTS resource_file (
    id              BIGINT        PRIMARY KEY,
    resource_id     BIGINT        NOT NULL,
    title           VARCHAR(255)  NOT NULL,
    original_name   VARCHAR(255),
    file_type       VARCHAR(32)   NOT NULL,
    file_size       BIGINT,
    file_path       VARCHAR(512),
    preview_path    VARCHAR(512),
    preview_status  VARCHAR(20)   NOT NULL DEFAULT 'READY',
    sort_order      INT           NOT NULL DEFAULT 0,
    is_downloadable BOOLEAN       NOT NULL DEFAULT TRUE,
    link_type       VARCHAR(16)   NOT NULL DEFAULT 'LOCAL',
    external_url    VARCHAR(1024),
    create_time     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rf_resource FOREIGN KEY (resource_id) REFERENCES resource (id) ON DELETE CASCADE,
    CONSTRAINT chk_rf_file_type CHECK (file_type IN ('PDF', 'WORD', 'VIDEO', 'AUDIO', 'IMAGE', 'OTHER')),
    CONSTRAINT chk_rf_link_type CHECK (link_type IN ('LOCAL', 'EXTERNAL')),
    CONSTRAINT chk_rf_preview_status CHECK (preview_status IN ('NOT_NEEDED', 'CONVERTING', 'READY', 'FAILED'))
);

COMMENT ON TABLE  resource_file                 IS '资源附件与外链表（支持多集视频、多图文物及站外跳转链接）';
COMMENT ON COLUMN resource_file.id              IS '主键（雪花ID）';
COMMENT ON COLUMN resource_file.resource_id     IS '关联 resource.id';
COMMENT ON COLUMN resource_file.title           IS '展示标题（文件名/分集名/外链名称）';
COMMENT ON COLUMN resource_file.original_name   IS '原始上传文件名（下载时还原文件名用）';
COMMENT ON COLUMN resource_file.file_type       IS '文件格式：PDF/WORD/VIDEO/AUDIO/IMAGE/OTHER';
COMMENT ON COLUMN resource_file.file_size       IS '文件大小（字节，EXTERNAL 外链可为空）';
COMMENT ON COLUMN resource_file.file_path       IS 'MinIO 源文件相对对象路径（ObjectKey，EXTERNAL 可为空）';
COMMENT ON COLUMN resource_file.preview_path    IS 'MinIO 预览文件相对路径（如 Office 异步转 PDF 后的路径）';
COMMENT ON COLUMN resource_file.preview_status  IS '预览转码状态：NOT_NEEDED/CONVERTING/READY/FAILED';
COMMENT ON COLUMN resource_file.sort_order      IS '排序序号（升序，用于分集/多图顺序）';
COMMENT ON COLUMN resource_file.is_downloadable IS '是否允许带水印下载';
COMMENT ON COLUMN resource_file.link_type       IS '附件来源：LOCAL-站内MinIO文件, EXTERNAL-外部链接';
COMMENT ON COLUMN resource_file.external_url    IS '外部链接地址（link_type=EXTERNAL 时必填）';
COMMENT ON COLUMN resource_file.create_time     IS '创建时间';
COMMENT ON COLUMN resource_file.update_time     IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_rf_resource_sort ON resource_file (resource_id, sort_order, id);
CREATE INDEX IF NOT EXISTS idx_rf_file_type     ON resource_file (file_type, resource_id);

-- =============================================================================
-- 表 4：tag（内容标签表）
-- =============================================================================
CREATE TABLE IF NOT EXISTS tag (
    id          BIGINT       PRIMARY KEY,
    name        VARCHAR(64)  NOT NULL,
    description VARCHAR(255),
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_tag_name UNIQUE (name)
);

COMMENT ON TABLE  tag             IS '内容标签表（与结构化分类 resource_type 解耦）';
COMMENT ON COLUMN tag.id          IS '主键（雪花ID）';
COMMENT ON COLUMN tag.name        IS '标签名称（全局唯一）';
COMMENT ON COLUMN tag.description IS '标签描述';
COMMENT ON COLUMN tag.create_time IS '创建时间';
COMMENT ON COLUMN tag.update_time IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_tag_name_trgm ON tag USING GIN (name gin_trgm_ops);

-- =============================================================================
-- 表 5：resource_tag（资源-标签关联表）
-- =============================================================================
CREATE TABLE IF NOT EXISTS resource_tag (
    id          BIGINT    PRIMARY KEY,
    resource_id BIGINT    NOT NULL,
    tag_id      BIGINT    NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rt_resource FOREIGN KEY (resource_id) REFERENCES resource (id) ON DELETE CASCADE,
    CONSTRAINT fk_rt_tag      FOREIGN KEY (tag_id)      REFERENCES tag (id)      ON DELETE CASCADE,
    CONSTRAINT uk_resource_tag UNIQUE (resource_id, tag_id)
);

COMMENT ON TABLE  resource_tag             IS '资源与标签多对多关联表';
COMMENT ON COLUMN resource_tag.id          IS '主键（雪花ID）';
COMMENT ON COLUMN resource_tag.resource_id IS '关联 resource.id';
COMMENT ON COLUMN resource_tag.tag_id      IS '关联 tag.id';
COMMENT ON COLUMN resource_tag.create_time IS '关联时间';

CREATE INDEX IF NOT EXISTS idx_rt_tag_id ON resource_tag (tag_id);

-- =============================================================================
-- 表 6：ai_model_config（AI 模型配置表）
-- =============================================================================
CREATE TABLE IF NOT EXISTS ai_model_config (
    id          BIGINT       PRIMARY KEY,
    name        VARCHAR(128) NOT NULL,
    provider    VARCHAR(64)  NOT NULL,
    model_type  VARCHAR(32)  NOT NULL,
    model_name  VARCHAR(128) NOT NULL,
    base_url    VARCHAR(512) NOT NULL,
    api_key     VARCHAR(512),
    dimension   INT,
    is_active   BOOLEAN      NOT NULL DEFAULT FALSE,
    remark      VARCHAR(255),
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_ai_model_type CHECK (model_type IN ('EMBEDDING', 'CHAT'))
);

COMMENT ON TABLE  ai_model_config             IS 'AI 模型配置表（支持管理员动态切换向量/对话模型，api_key 加密存储）';
COMMENT ON COLUMN ai_model_config.id          IS '主键（雪花ID）';
COMMENT ON COLUMN ai_model_config.name        IS '配置展示名称';
COMMENT ON COLUMN ai_model_config.provider    IS '模型供应商（如 OPENAI/DASHSCOPE/ZHIPU/OLLAMA/DEEPSEEK）';
COMMENT ON COLUMN ai_model_config.model_type  IS '模型类型：EMBEDDING-向量模型, CHAT-对话/多模态理解模型';
COMMENT ON COLUMN ai_model_config.model_name  IS '具体模型名称（如 text-embedding-v3）';
COMMENT ON COLUMN ai_model_config.base_url    IS '模型接口 Base URL';
COMMENT ON COLUMN ai_model_config.api_key     IS '加密存储的 API Key（本地模型如 Ollama 可为空）';
COMMENT ON COLUMN ai_model_config.dimension   IS '向量输出维度（仅 EMBEDDING 类型配置使用）';
COMMENT ON COLUMN ai_model_config.is_active   IS '是否当前启用（同 model_type 下至多一条为 TRUE）';
COMMENT ON COLUMN ai_model_config.remark      IS '备注说明';
COMMENT ON COLUMN ai_model_config.create_time IS '创建时间';
COMMENT ON COLUMN ai_model_config.update_time IS '更新时间';

-- 同一 model_type 下仅允许存在一条启用配置
CREATE UNIQUE INDEX IF NOT EXISTS uk_ai_config_active_type
    ON ai_model_config (model_type) WHERE is_active = TRUE;

-- =============================================================================
-- 表 7：sys_log（前后台审计与行为日志表）
-- =============================================================================
CREATE TABLE IF NOT EXISTS sys_log (
    id          BIGINT       PRIMARY KEY,
    user_id     BIGINT,
    action_type VARCHAR(32)  NOT NULL,
    resource_id BIGINT,
    keyword     VARCHAR(255),
    detail      JSONB,
    ip          VARCHAR(64),
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_sys_log_action CHECK (
        action_type IN (
            'LOGIN', 'SEARCH', 'VIEW', 'DOWNLOAD', 'EXTERNAL_JUMP',
            'CREATE', 'UPDATE', 'DELETE', 'IMPORT'
        )
    )
);

COMMENT ON TABLE  sys_log             IS '前后台行为与安全审计日志表（兼用于热搜榜/下载榜/浏览榜统计）';
COMMENT ON COLUMN sys_log.id          IS '主键（雪花ID）';
COMMENT ON COLUMN sys_log.user_id     IS '操作人 sys_user.id（未登录场景可为空）';
COMMENT ON COLUMN sys_log.action_type IS '动作类型：LOGIN/SEARCH/VIEW/DOWNLOAD/EXTERNAL_JUMP/CREATE/UPDATE/DELETE/IMPORT';
COMMENT ON COLUMN sys_log.resource_id IS '关联资源 ID（可选）';
COMMENT ON COLUMN sys_log.keyword     IS '搜索关键词（action_type=SEARCH 时记录，用于热搜排行）';
COMMENT ON COLUMN sys_log.detail      IS '扩展审计详情 JSONB（如变更内容、下载文件ID、导入统计等）';
COMMENT ON COLUMN sys_log.ip          IS '客户端 IP 地址';
COMMENT ON COLUMN sys_log.create_time IS '发生时间';

CREATE INDEX IF NOT EXISTS idx_sys_log_action_time
    ON sys_log (action_type, create_time DESC);
CREATE INDEX IF NOT EXISTS idx_sys_log_user_time
    ON sys_log (user_id, create_time DESC);
CREATE INDEX IF NOT EXISTS idx_sys_log_resource_time
    ON sys_log (resource_id, action_type, create_time DESC) WHERE resource_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_sys_log_search_keyword
    ON sys_log (create_time DESC, keyword) WHERE action_type = 'SEARCH' AND keyword IS NOT NULL;

-- =============================================================================
-- 表 8：resource_content（文档切片与向量检索表，pgvector）
-- =============================================================================
CREATE TABLE IF NOT EXISTS resource_content (
    id               BIGINT       PRIMARY KEY,
    resource_id      BIGINT       NOT NULL,
    file_id          BIGINT,
    content          TEXT         NOT NULL,
    chunk_index      INT          NOT NULL DEFAULT 0,
    embedding_vector vector,
    model_name       VARCHAR(128) NOT NULL,
    create_time      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rc_resource FOREIGN KEY (resource_id) REFERENCES resource (id)      ON DELETE CASCADE,
    CONSTRAINT fk_rc_file     FOREIGN KEY (file_id)     REFERENCES resource_file (id) ON DELETE CASCADE
);

COMMENT ON TABLE  resource_content                  IS '资源文本切片与向量存储表（支撑 pgvector Top-K 语义与混合检索）';
COMMENT ON COLUMN resource_content.id               IS '主键（雪花ID）';
COMMENT ON COLUMN resource_content.resource_id      IS '关联 resource.id';
COMMENT ON COLUMN resource_content.file_id          IS '关联 resource_file.id（纯编目元数据向量化时可为空）';
COMMENT ON COLUMN resource_content.content          IS '切片文本内容';
COMMENT ON COLUMN resource_content.chunk_index      IS '切片顺序号（从 0 开始）';
COMMENT ON COLUMN resource_content.embedding_vector IS '向量列（不锁死维度以兼容不同 Embedding 模型，检索时按 model_name 隔离）';
COMMENT ON COLUMN resource_content.model_name       IS '生成该向量所用的 Embedding 模型名';
COMMENT ON COLUMN resource_content.create_time      IS '切片入库时间';

CREATE INDEX IF NOT EXISTS idx_rc_resource_file ON resource_content (resource_id, file_id, chunk_index);
CREATE INDEX IF NOT EXISTS idx_rc_model_name    ON resource_content (model_name);

-- 提示：当线上确定主用 Embedding 模型及维度（例如 1024 维的 text-embedding-v3）且数据量增大后，
-- 可按如下示例为指定模型创建部分 HNSW 余弦相似度索引：
-- CREATE INDEX idx_rc_vec_hnsw_1024 ON resource_content
--     USING hnsw ((embedding_vector::vector(1024)) vector_cosine_ops)
--     WHERE model_name = 'text-embedding-v3';
