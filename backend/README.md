# 课题组科研材料管理平台 - 后端项目

## 项目概述

这是一个基于Spring Boot 3.x的科研材料管理平台后端，采用领域驱动设计（DDD）和Clean Architecture。

## 技术栈

- **Java 17** + **Spring Boot 3.2.0**
- **PostgreSQL 15+**（JSONB支持，行级安全）
- **MinIO**（对象存储，S3兼容）
- **Redis**（缓存和会话管理）
- **Spring Security** + **JWT**（认证和授权）
- **Liquibase**（数据库迁移）
- **QueryDSL**（类型安全查询）
- **OpenAPI 3**（API文档）

## 项目结构

```
src/main/java/com/labmanagement/
├── LabManagementApplication.java      # 主应用程序类
├── common/                           # 公共组件
│   ├── AuditInfo.java                # 审计信息值对象
│   └── SecurityLevel.java            # 安全级别值对象
├── config/                           # 配置类
│   └── SecurityConfig.java           # 安全配置
├── domain/                           # 领域层
│   ├── enums/                        # 枚举类
│   │   ├── MaterialType.java
│   │   ├── MaterialStatus.java
│   │   ├── PaperStatus.java
│   │   ├── UserStatus.java
│   │   ├── LabStatus.java
│   │   └── AttachmentType.java
│   └── model/                        # 领域模型
│       ├── User.java                 # 用户实体
│       ├── Lab.java                  # 实验室实体
│       ├── Material.java             # 材料基类（抽象）
│       ├── Paper.java                # 文章材料（子类）
│       └── Attachment.java           # 附件实体
├── infrastructure/                   # 基础设施层
│   └── persistence/                  # 数据访问
│       ├── UserRepository.java       # 用户仓储接口
│       └── MaterialRepository.java   # 材料仓储接口
├── application/                      # 应用层（待实现）
├── interfaces/                       # 接口层（待实现）
└── common/                           # 公共模块（待实现）
```

## 核心设计理念

### 1. 领域驱动设计（DDD）
- **Material聚合根**：所有科研材料的统一入口
- **值对象**：AuditInfo、SecurityLevel等可复用组件
- **仓储模式**：通过Repository接口访问数据

### 2. 单表继承策略
所有材料类型（Paper、Project、Patent等）存储在`materials`表中，通过`material_type`字段区分，类型特定属性存储在JSONB字段中。

### 3. 四级安全架构
1. **应用层**：Spring Security + JWT
2. **数据层**：PostgreSQL行级安全 + 字段加密
3. **存储层**：MinIO存储桶策略 + 预签名URL
4. **审计层**：完整操作日志追踪

### 4. 附件独立设计
- 附件作为独立实体，支持多版本、多类型挂载
- 文件存储在MinIO，元数据存储在数据库
- 支持预览生成、缩略图、哈希校验

## 数据库设计

### 核心表
1. `labs` - 实验室/课题组
2. `users` - 用户
3. `materials` - 材料基表（单表继承）
4. `attachments` - 附件
5. `experiences` - 经验沉淀
6. `comments` - 评论/讨论
7. `material_status_history` - 状态历史

### 迁移脚本
数据库迁移使用Liquibase，初始脚本在：
```
src/main/resources/db/changelog/changes/01-initial-schema.sql
```

## 快速开始

### 1. 环境准备
```bash
# 安装Java 17
# 安装PostgreSQL 15+
# 安装MinIO
# 安装Redis
```

### 2. 数据库初始化
```sql
-- 创建数据库
CREATE DATABASE lab_management;
```

### 3. 配置修改
编辑 `src/main/resources/application.yml`：
- 更新数据库连接信息
- 配置MinIO访问密钥
- 设置JWT密钥

### 4. 构建和运行
```bash
# 使用Gradle构建
./gradlew build

# 运行应用
./gradlew bootRun
```

### 5. API文档
启动后访问：
- Swagger UI: http://localhost:8080/api/swagger-ui.html
- OpenAPI文档: http://localhost:8080/api/api-docs

## 待实现功能

### 第一阶段：基础框架（1-2周）
1. **认证授权**：JWT实现、用户注册登录
2. **材料CRUD**：基本增删改查接口
3. **附件上传**：MinIO集成、文件管理
4. **实验室管理**：实验室CRUD、成员管理

### 第二阶段：核心功能（2-3周）
1. **状态机引擎**：文章/项目状态流转
2. **权限系统**：RBAC权限控制
3. **搜索功能**：全文搜索、标签搜索
4. **经验沉淀**：模板系统、经验总结

### 第三阶段：高级功能（2-3周）
1. **审批流程**：多级审批、工作流
2. **统计报表**：数据看板、导出功能
3. **通知系统**：邮件、站内信
4. **审计日志**：操作记录查询

### 第四阶段：AI集成（后续）
1. **智能标签**：AI自动打标签
2. **相似性推荐**：向量搜索
3. **自动摘要**：AI生成摘要
4. **经验提取**：从材料中提取经验

## 开发指南

### 添加新的材料类型
1. 在 `domain/enums/MaterialType.java` 中添加枚举值
2. 创建子类继承 `Material`，如 `Project.java`
3. 在 `Material.java` 的 `@JsonSubTypes` 注解中添加映射
4. 在 `materials` 表中添加对应的JSONB字段

### 添加新的状态机
1. 创建状态枚举，如 `ProjectStatus.java`
2. 在子类中添加状态字段和逻辑
3. 实现状态流转规则和验证

### 添加新的附件类型
1. 在 `domain/enums/AttachmentType.java` 中添加枚举值
2. 更新 `attachments` 表的检查约束

## 配置文件说明

### application.yml 关键配置
```yaml
app:
  jwt:
    secret: JWT密钥（生产环境必须修改）
    expiration: JWT过期时间（毫秒）

  storage:
    type: minio  # 或 s3
    minio:
      endpoint: MinIO地址
      access-key: 访问密钥
      secret-key: 秘密密钥
      bucket-name: 存储桶名称

  security:
    password:
      strength: 密码强度策略
    mfa:
      enabled: 是否启用MFA
```

## 部署说明

### 开发环境
```bash
# 使用Docker Compose
docker-compose up -d

# 运行应用
./gradlew bootRun
```

### 生产环境
1. 使用Docker镜像部署
2. 配置HTTPS和域名
3. 启用数据库备份
4. 配置监控和告警

## 扩展性考虑

### 微服务拆分
1. **附件服务**：独立文件管理
2. **搜索服务**：Elasticsearch集成
3. **通知服务**：消息队列解耦
4. **AI服务**：异步处理长任务

### 多实验室支持
1. 数据库分库分表
2. 存储桶隔离
3. 跨实验室协作

## 联系和支持

如有问题或建议，请参考项目文档或联系开发团队。