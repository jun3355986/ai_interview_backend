# AI面试官 - Spring Cloud Alibaba 后端

基于 Spring Cloud Alibaba 的 AI 面试官核心业务后端服务。

## 项目架构

```
Flutter前端 → Spring Cloud Alibaba后端 → Python FastAPI后端(AI服务)
```

## 技术栈

- **Java 21** (LTS)
- **Spring Boot 3.3.x**
- **Spring Cloud Alibaba 2023.0.x**
  - Nacos (注册中心 & 配置中心)
  - Gateway (API网关)
  - Sentinel (流量控制)
  - RocketMQ (消息队列)
- **PostgreSQL 16** (数据库)
- **Redis 7** (缓存)
- **MinIO** (对象存储)
- **MyBatis Plus** (ORM)

## 模块说明

| 模块 | 端口 | 说明 |
|------|------|------|
| ai-interviewer-gateway | 9000 | API网关 |
| ai-interviewer-user | 9001 | 用户服务 |
| ai-interviewer-resume | 9002 | 简历服务 |
| ai-interviewer-interview | 9003 | 面试服务 |
| ai-interviewer-job | 9004 | 职位服务 |
| ai-interviewer-evaluation | 9005 | 评估服务 |
| ai-interviewer-notification | 9006 | 通知服务 |
| ai-interviewer-common | - | 公共模块 |
| ai-interviewer-api | - | API定义 |

## 快速开始

### 1. 启动基础设施

```bash
# 启动 Nacos、PostgreSQL、Redis、MinIO、RocketMQ
docker-compose up -d
```

### 2. 等待服务就绪

```bash
# 检查服务状态
docker-compose ps

# Nacos控制台: http://localhost:8848/nacos (nacos/nacos)
# MinIO控制台: http://localhost:9001 (minioadmin/minioadmin123)
```

### 3. 编译项目

```bash
mvn clean install -DskipTests
```

### 4. 启动服务

```bash
# 先启动Gateway
cd ai-interviewer-gateway
mvn spring-boot:run

# 再启动其他服务
cd ../ai-interviewer-user
mvn spring-boot:run
```

## API文档

启动服务后访问:
- Gateway: http://localhost:9000
- User服务: http://localhost:9001/swagger-ui.html

## 主要API

### 认证
- `POST /api/v1/auth/register` - 用户注册
- `POST /api/v1/auth/login` - 用户登录
- `POST /api/v1/auth/refresh` - 刷新Token

### 面试
- `POST /api/v1/interviews/chat` - 面试对话(SSE)
- `GET /api/v1/interviews` - 面试列表
- `POST /api/v1/interviews/{id}/resume` - 恢复面试

### 简历
- `POST /api/v1/resumes/upload` - 上传简历
- `GET /api/v1/resumes` - 简历列表

## 环境变量

```bash
# 数据库
DB_HOST=localhost
DB_PORT=5432
DB_NAME=ai_interviewer
DB_USERNAME=postgres
DB_PASSWORD=postgres

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379

# Nacos
NACOS_SERVER_ADDR=localhost:8848

# JWT
JWT_SECRET=your-256-bit-secret-key-for-jwt-signing-must-be-at-least-32-characters

# Python AI服务
PYTHON_AI_BASE_URL=http://localhost:8000
```

## 开发指南

### 代码规范
- 使用Lombok减少样板代码
- 遵循阿里巴巴Java开发手册
- 使用统一的Result返回格式

### 分层结构
```
controller/  - REST API
service/     - 业务逻辑
mapper/      - 数据访问
entity/      - 实体类
dto/         - 数据传输对象
config/      - 配置类
```

### 服务启动顺序

  1. 基础设施（必须先启动）

  docker-compose up -d

  启动顺序：Nacos → PostgreSQL → Redis → MinIO

  2. 微服务（按依赖关系）
  ┌──────┬──────────────┬──────┬──────────────────────────────────────┐
  │ 顺序 │     服务     │ 端口 │                 说明                 │
  ├──────┼──────────────┼──────┼──────────────────────────────────────┤
  │ 1    │ Gateway      │ 9000 │ 网关，所有请求入口                   │
  ├──────┼──────────────┼──────┼──────────────────────────────────────┤
  │ 2    │ User         │ 9001 │ 用户认证，被其他服务依赖             │
  ├──────┼──────────────┼──────┼──────────────────────────────────────┤
  │ 3    │ Job          │ 9004 │ 职位管理                             │
  ├──────┼──────────────┼──────┼──────────────────────────────────────┤
  │ 4    │ Resume       │ 9002 │ 简历管理（依赖 MinIO）               │
  ├──────┼──────────────┼──────┼──────────────────────────────────────┤
  │ 5    │ Interview    │ 9003 │ 面试服务（依赖 User、Resume、Job）   │
  ├──────┼──────────────┼──────┼──────────────────────────────────────┤
  │ 6    │ Evaluation   │ 9005 │ 评估服务（依赖 Interview）           │
  ├──────┼──────────────┼──────┼──────────────────────────────────────┤
  │ 7    │ Notification │ 9006 │ 通知服务（依赖 User，需要 RocketMQ） │
  └──────┴──────────────┴──────┴──────────────────────────────────────┘
  依赖关系图

             ┌─────────────┐
             │   Gateway   │  ← 入口
             └──────┬──────┘
                    │
      ┌─────────────┼─────────────┐
      │             │             │
  ┌───▼───┐    ┌────▼────┐   ┌────▼────┐
  │  User │    │   Job   │   │ Resume  │
  └───┬───┘    └────┬────┘   └────┬────┘
      │             │             │
      └─────────────┼─────────────┘
                    │
             ┌──────▼──────┐
             │  Interview  │
             └──────┬──────┘
                    │
             ┌──────▼──────┐
             │ Evaluation  │
             └──────┬──────┘
                    │
             ┌──────▼──────┐
             │Notification │
             └─────────────┘

  最小启动集（核心功能）

  只需要启动：
  1. Gateway (9000)
  2. User (9001)

  这样就可以测试用户注册/登录功能。

  启动服务的命令
  进入微服务目录下，mvn spring-boot:run 2>&1

## License

MIT
