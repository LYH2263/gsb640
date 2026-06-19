# AI 开发记录 - 高效教学管理平台

## 项目概述

基于用户需求，使用 AI 辅助开发了一个完整的教学管理平台，采用 Spring Boot + Vue 3 技术栈，支持 Docker 一键部署。

## 开发时间线

### 1. 环境检查

首先检查了本地开发环境：

```
- Java: OpenJDK 22.0.2（Docker 中使用 JDK 17）
- Node.js: v24.2.0
- Docker: 28.1.1
- npm: 11.3.0
- MySQL 密码: 12345678
```

### 2. 项目结构创建

创建了完整的项目目录结构：

```
teaching-platform/
├── backend/                 # Spring Boot 后端
├── frontend/                # Vue 3 前端
├── mysql/init/              # 数据库初始化脚本
├── nginx/                   # Nginx 配置
└── docker-compose.yml       # Docker 编排文件
```

### 3. 后端开发 (Spring Boot 3.x)

#### 3.1 依赖配置 (pom.xml)
- Spring Boot 3.2.0
- Spring Security
- MyBatis-Plus 3.5.5
- MySQL Connector
- JWT (jjwt 0.12.3)
- Lombok

#### 3.2 实体类设计
创建了 16 个实体类：
- `User` - 用户
- `Role` - 角色
- `UserRole` - 用户角色关联
- `Permission` - 权限
- `RolePermission` - 角色权限关联
- `Subject` - 科目
- `Question` - 题目
- `Exam` - 考试
- `ExamQuestion` - 考试题目关联
- `ExamRecord` - 考试记录
- `AnswerDetail` - 答题详情
- `PracticeRecord` - 练习记录
- `WrongQuestion` - 错题本
- `Discussion` - 讨论
- `DiscussionReply` - 讨论回复
- `Resource` - 学习资源

#### 3.3 核心功能实现
- JWT 认证过滤器
- Spring Security 配置（RBAC 权限模型）
- MyBatis-Plus 分页配置
- 全局异常处理
- 统一响应格式

#### 3.4 业务服务
- UserService - 用户登录、个人信息管理
- QuestionService - 题库管理
- ExamService - 考试管理、成绩统计
- PracticeService - 练习、错题本
- DiscussionService - 讨论互动
- ResourceService - 学习资源

#### 3.5 控制器层
- AuthController - 登录认证
- UserController - 用户管理
- RoleController - 角色管理
- SubjectController - 科目管理
- QuestionController - 题目管理
- ExamController - 考试管理
- PracticeController - 练习功能
- DiscussionController - 讨论功能
- ResourceController - 资源管理
- StatisticsController - 数据统计

### 4. 前端开发 (Vue 3 + Vite)

#### 4.1 依赖配置
- Vue 3.4.21
- Vue Router 4.3.0
- Pinia 2.1.7
- Axios 1.6.7
- Element Plus 2.5.6

#### 4.2 API 模块
- request.js - 请求拦截器、响应处理
- user.js - 用户相关 API
- system.js - 系统管理 API
- question.js - 题目 API
- exam.js - 考试 API
- practice.js - 练习 API
- discussion.js - 讨论 API
- resource.js - 资源 API
- statistics.js - 统计 API

#### 4.3 路由配置
- 公共路由：登录页、403 页面
- 学生路由：首页、练习、错题本、考试、讨论、资源
- 教师路由：首页、题库管理、考试管理、资源管理、讨论
- 管理员路由：首页、用户管理、科目管理

#### 4.4 页面组件

**公共组件：**
- Login.vue - 多角色登录页（Tab 切换）
- Forbidden.vue - 403 无权限页面
- Profile.vue - 个人中心
- DiscussionList.vue - 讨论列表
- DiscussionDetail.vue - 讨论详情
- ResourceList.vue - 资源列表

**学生端：**
- Layout.vue - 学生端布局
- Home.vue - 学生首页（统计概览）
- Practice.vue - 日常练习
- WrongQuestions.vue - 错题本
- ExamList.vue - 可参加的考试
- TakeExam.vue - 参加考试（倒计时）
- ExamResult.vue - 考试结果
- ExamRecords.vue - 考试记录

**教师端：**
- Layout.vue - 教师端布局
- Home.vue - 教师首页
- QuestionManage.vue - 题库管理
- ExamManage.vue - 考试管理
- ExamStatistics.vue - 考试统计
- ResourceManage.vue - 资源管理

**管理员端：**
- Layout.vue - 管理员端布局
- Home.vue - 管理员首页
- UserManage.vue - 用户管理
- SubjectManage.vue - 科目管理

### 5. 数据库设计 (MySQL 5.7)

#### 5.1 表结构
创建了 15 张数据表，兼容 MySQL 5.7 语法：
- sys_user, sys_role, sys_user_role
- sys_permission, sys_role_permission
- tb_subject, tb_question
- tb_exam, tb_exam_question
- tb_exam_record, tb_answer_detail
- tb_practice_record, tb_wrong_question
- tb_discussion, tb_discussion_reply
- tb_resource

#### 5.2 初始化数据
- 3 个角色：学生、教师、管理员
- 3 个测试用户
- 4 个科目
- 10 道示例题目

### 6. Docker 部署配置

#### 6.1 docker-compose.yml
```yaml
services:
  mysql:      # MySQL 5.7, 端口 13307
  backend:    # Spring Boot, 端口 18079
  frontend:   # Nginx, 端口 18080
```

#### 6.2 后端 Dockerfile
- 多阶段构建
- Maven 构建 + JRE 17 运行

#### 6.3 前端 Dockerfile
- Node 24 构建
- Nginx 静态服务

### 7. 问题解决

#### 7.1 密码加密问题
初始化脚本中的 BCrypt 密码无效，通过添加 `DataInitializer` 组件在应用启动时自动更新测试用户密码为正确的 BCrypt 编码。

```java
@Component
public class DataInitializer implements CommandLineRunner {
    @Override
    public void run(String... args) {
        String encodedPassword = passwordEncoder.encode("123456");
        // 更新测试用户密码
    }
}
```

### 8. 测试验证

#### 8.1 容器状态
```
teaching-frontend   Up   0.0.0.0:18080->80/tcp
teaching-backend    Up   0.0.0.0:18079->8079/tcp
teaching-mysql      Up   0.0.0.0:13307->3306/tcp
```

#### 8.2 登录测试
三个角色登录均成功：
- student/123456 -> 学生端
- teacher/123456 -> 教师端
- admin/123456 -> 管理员端

## 技术要点

### RBAC 权限模型
- 用户 -> 角色 -> 权限 三级关联
- 接口级权限控制 (@PreAuthorize)
- 页面级权限控制 (路由守卫)

### JWT 认证
- 无状态登录
- Token 包含 userId、username、roleCode
- 24 小时过期

### 多角色登录
- 登录时选择角色
- 验证用户是否拥有该角色
- 根据角色跳转对应首页

## 文件清单

共创建约 60+ 个文件：

| 类型 | 数量 | 说明 |
|------|------|------|
| Java 类 | 40+ | 实体、服务、控制器等 |
| Vue 组件 | 20+ | 页面和布局组件 |
| 配置文件 | 5+ | Docker、Nginx、应用配置 |
| SQL 脚本 | 1 | 数据库初始化 |

## 访问信息

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端 | http://localhost:18080 | Web 界面 |
| 后端 | http://localhost:18079 | API 服务 |
| MySQL | localhost:13307 | 数据库 |

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 学生 | student | 123456 |
| 教师 | teacher | 123456 |
| 管理员 | admin | 123456 |

## 启动命令

```bash
cd teaching-platform
docker compose up -d
```

## 总结

本次开发完整实现了一个教学管理平台，包含：
- 完整的前后端分离架构
- RBAC 权限控制
- Docker 一键部署
- 三种角色完全隔离
- 核心业务功能（考试、练习、讨论、资源）

整个开发过程约创建 60+ 个文件，涵盖后端 Java 代码、前端 Vue 组件、数据库脚本和 Docker 配置。
