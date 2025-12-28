-- 初始数据库schema
-- 课题组科研材料管理平台

-- 创建扩展
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
CREATE EXTENSION IF NOT EXISTS "pg_trgm"; -- 用于模糊搜索

-- 实验室表
CREATE TABLE labs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(200) NOT NULL UNIQUE,
    code VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    contact_person VARCHAR(100),
    contact_email VARCHAR(255),
    contact_phone VARCHAR(20),
    settings JSONB DEFAULT '{
        "allow_external_collaboration": false,
        "default_material_security_level": "INTERNAL",
        "retention_policy": {"paper": 10, "project": 15},
        "ai_features_enabled": true
    }',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'ARCHIVED')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_at TIMESTAMP,
    updated_by UUID
);

-- 用户表
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20),
    full_name VARCHAR(100) NOT NULL,
    lab_id UUID NOT NULL REFERENCES labs(id) ON DELETE CASCADE,
    department VARCHAR(100),
    position VARCHAR(50),
    password_hash VARCHAR(255) NOT NULL,
    password_salt VARCHAR(50) NOT NULL,
    mfa_enabled BOOLEAN DEFAULT FALSE,
    mfa_secret VARCHAR(100),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED')),
    last_login_at TIMESTAMP,
    failed_login_attempts INTEGER DEFAULT 0,
    locked_until TIMESTAMP,
    profile JSONB DEFAULT '{}',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID REFERENCES users(id),
    updated_at TIMESTAMP,
    updated_by UUID REFERENCES users(id)
);

-- 角色表
CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(50) UNIQUE NOT NULL,
    description TEXT,
    lab_id UUID REFERENCES labs(id) ON DELETE CASCADE,
    is_system_role BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 权限表
CREATE TABLE permissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(100) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    category VARCHAR(50),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 角色权限关联表
CREATE TABLE role_permissions (
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

-- 用户角色关联表
CREATE TABLE user_roles (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    assigned_by UUID REFERENCES users(id),
    PRIMARY KEY (user_id, role_id)
);

-- 材料基表（单表继承）
CREATE TABLE materials (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(500) NOT NULL,
    description TEXT,
    material_type VARCHAR(20) NOT NULL CHECK (material_type IN ('PAPER', 'PATENT', 'PROJECT', 'EQUIPMENT', 'IDENTITY')),
    owner_id UUID NOT NULL REFERENCES users(id),
    lab_id UUID NOT NULL REFERENCES labs(id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ACTIVE', 'ARCHIVED', 'DELETED')),
    security_level VARCHAR(20) NOT NULL DEFAULT 'INTERNAL' CHECK (security_level IN ('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SECRET')),
    encrypted BOOLEAN NOT NULL DEFAULT FALSE,
    security_expiry_date TIMESTAMP,
    access_rule JSONB,
    tags TEXT[] DEFAULT '{}',

    -- 类型特定的扩展属性（JSONB）
    paper_attributes JSONB,
    patent_attributes JSONB,
    project_attributes JSONB,
    equipment_attributes JSONB,
    identity_attributes JSONB,

    -- AI相关字段
    ai_summary TEXT,
    ai_tags TEXT[] DEFAULT '{}',

    -- 审计字段
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID NOT NULL REFERENCES users(id),
    updated_at TIMESTAMP,
    updated_by UUID REFERENCES users(id),
    deleted_at TIMESTAMP,
    deleted_by UUID REFERENCES users(id),

    -- 版本乐观锁
    version INTEGER NOT NULL DEFAULT 1,

    -- 唯一约束（标题在实验室内唯一）
    CONSTRAINT unique_material_title_lab UNIQUE (title, lab_id, deleted_at) WHERE deleted_at IS NULL
);

-- 附件表
CREATE TABLE attachments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    material_id UUID NOT NULL REFERENCES materials(id) ON DELETE CASCADE,
    name VARCHAR(500) NOT NULL,
    original_name VARCHAR(500) NOT NULL,
    storage_key VARCHAR(1000) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL CHECK (file_size >= 0),
    version INTEGER NOT NULL DEFAULT 1,
    version_note TEXT,
    is_latest_version BOOLEAN NOT NULL DEFAULT TRUE,
    attachment_type VARCHAR(30) NOT NULL DEFAULT 'OTHER' CHECK (attachment_type IN ('MAIN_DOCUMENT', 'SUPPLEMENTARY', 'REVIEW_COMMENT', 'REVISION', 'PROOF', 'SCAN', 'PHOTO', 'OTHER')),
    metadata JSONB DEFAULT '{}',
    security_level VARCHAR(20) CHECK (security_level IN ('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SECRET')),
    encrypted BOOLEAN DEFAULT FALSE,
    thumbnail_key VARCHAR(1000),
    preview_key VARCHAR(1000),
    preview_generated BOOLEAN DEFAULT FALSE,
    file_hash VARCHAR(64) NOT NULL,
    hash_algorithm VARCHAR(20) NOT NULL DEFAULT 'SHA256',
    uploaded_by UUID NOT NULL REFERENCES users(id),
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,
    deleted_by UUID REFERENCES users(id),

    -- 确保每个material每个类型只有一个latest_version
    UNIQUE (material_id, attachment_type) WHERE is_latest_version = TRUE AND deleted_at IS NULL
);

-- 经验沉淀表
CREATE TABLE experiences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    material_id UUID NOT NULL REFERENCES materials(id) ON DELETE CASCADE,
    author_id UUID NOT NULL REFERENCES users(id),
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    experience_type VARCHAR(30) NOT NULL CHECK (experience_type IN ('SUCCESS_STORY', 'FAILURE_ANALYSIS', 'TIP', 'TEMPLATE')),
    structured_content JSONB NOT NULL DEFAULT '{}',
    template_id UUID REFERENCES experiences(id),
    helpful_count INTEGER NOT NULL DEFAULT 0,
    reuse_count INTEGER NOT NULL DEFAULT 0,
    tags TEXT[] DEFAULT '{}',
    ai_analysis JSONB,
    quality_score DECIMAL(3,2) CHECK (quality_score >= 0 AND quality_score <= 5),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    version INTEGER NOT NULL DEFAULT 1
);

-- 评论表
CREATE TABLE comments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    material_id UUID NOT NULL REFERENCES materials(id) ON DELETE CASCADE,
    parent_comment_id UUID REFERENCES comments(id) ON DELETE CASCADE,
    author_id UUID NOT NULL REFERENCES users(id),
    content TEXT NOT NULL,
    comment_type VARCHAR(20) NOT NULL DEFAULT 'GENERAL' CHECK (comment_type IN ('GENERAL', 'REVIEW', 'FEEDBACK', 'QUESTION', 'ANSWER')),
    attachment_ids UUID[] DEFAULT '{}',
    is_resolved BOOLEAN DEFAULT FALSE,
    resolved_by UUID REFERENCES users(id),
    resolved_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

-- 状态历史表
CREATE TABLE material_status_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    material_id UUID NOT NULL REFERENCES materials(id) ON DELETE CASCADE,
    from_status VARCHAR(50),
    to_status VARCHAR(50) NOT NULL,
    transition_action VARCHAR(100) NOT NULL,
    performed_by UUID NOT NULL REFERENCES users(id),
    performed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    comment TEXT,
    context_data JSONB DEFAULT '{}',
    attachment_ids UUID[]
);

-- 材料协作者表
CREATE TABLE material_collaborators (
    material_id UUID NOT NULL REFERENCES materials(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    permission_level VARCHAR(20) NOT NULL DEFAULT 'VIEW' CHECK (permission_level IN ('VIEW', 'EDIT', 'MANAGE')),
    invitation_status VARCHAR(20) DEFAULT 'ACCEPTED' CHECK (invitation_status IN ('PENDING', 'ACCEPTED', 'REJECTED', 'REVOKED')),
    invited_by UUID REFERENCES users(id),
    invited_at TIMESTAMP,
    responded_at TIMESTAMP,
    valid_from TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    valid_to TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (material_id, user_id)
);

-- 审计日志表
CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    action VARCHAR(50) NOT NULL,
    resource_type VARCHAR(50) NOT NULL,
    resource_id UUID NOT NULL,
    user_id UUID REFERENCES users(id),
    user_ip INET,
    user_agent TEXT,
    before_state JSONB,
    after_state JSONB,
    changed_fields TEXT[],
    request_id VARCHAR(100),
    session_id VARCHAR(100),
    success BOOLEAN NOT NULL,
    error_message TEXT,
    performed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 创建基本索引
CREATE INDEX idx_users_lab_id ON users(lab_id);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_status ON users(status);

CREATE INDEX idx_materials_lab_id ON materials(lab_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_materials_owner_id ON materials(owner_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_materials_type ON materials(material_type) WHERE deleted_at IS NULL;
CREATE INDEX idx_materials_status ON materials(status) WHERE deleted_at IS NULL;
CREATE INDEX idx_materials_created_at ON materials(created_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_materials_tags ON materials USING GIN(tags) WHERE deleted_at IS NULL;
CREATE INDEX idx_materials_security_level ON materials(security_level) WHERE deleted_at IS NULL;

CREATE INDEX idx_attachments_material_id ON attachments(material_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_attachments_type ON attachments(attachment_type) WHERE deleted_at IS NULL;
CREATE INDEX idx_attachments_storage_key ON attachments(storage_key);

CREATE INDEX idx_experiences_material_id ON experiences(material_id);
CREATE INDEX idx_experiences_author_id ON experiences(author_id);
CREATE INDEX idx_experiences_type ON experiences(experience_type);

CREATE INDEX idx_comments_material_id ON comments(material_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_comments_parent_id ON comments(parent_comment_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_comments_author_id ON comments(author_id) WHERE deleted_at IS NULL;

CREATE INDEX idx_status_history_material_id ON material_status_history(material_id);
CREATE INDEX idx_status_history_performed_at ON material_status_history(performed_at DESC);

CREATE INDEX idx_audit_logs_resource ON audit_logs(resource_type, resource_id);
CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_performed_at ON audit_logs(performed_at DESC);