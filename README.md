# 高效教学管理平台

基于 Spring Boot + Vue 3 的教学管理系统，支持学生、教师、管理员三种角色，实现在线考试、日常练习、互动讨论等功能。

## 技术栈

### 后端
- Spring Boot 3.2.0 (JDK 17)
- Spring Security + JWT 身份认证
- MyBatis-Plus 3.5.5
- MySQL 5.7

### 前端
- Vue 3.4 + Vite 5
- Element Plus 2.5
- Vue Router 4 + Pinia
- Axios

## 功能模块

### 学生端
- 个人中心：查看/修改个人信息、修改密码
- 日常练习：随机刷题、查看答案解析
- 错题本：自动记录错题、支持移除
- 在线考试：参加考试、倒计时、自动提交
- 考试记录：查看历史成绩和答题详情
- 互动讨论：发帖、回复、查看讨论
- 学习资源：浏览/下载学习资料

### 教师端
- 个人中心：查看/修改个人信息
- 题库管理：添加/编辑/删除题目（单选/多选/判断/填空）
- 考试管理：创建考试、选择题目、发布考试、查看统计
- 互动答疑：回复学生问题
- 资源管理：上传/管理学习资源

### 管理员端
- 用户管理：添加/编辑/删除用户、分配角色
- 科目管理：添加/编辑/删除科目
- 数据统计：用户数、题目数、考试数概览

## 快速开始

### 环境要求
- Docker 20.10+
- Docker Compose v2

### 一键启动

```bash
# 克隆项目
cd teaching-platform

# 启动所有服务
docker compose up -d

# 查看运行状态
docker compose ps
```

### 访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端 | http://localhost:18080 | Web 界面 |
| 后端 | http://localhost:18079 | API 服务 |
| MySQL | localhost:13307 | 数据库 |

## 测试账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 学生 | student | 123456 | 可使用练习、考试、讨论等功能 |
| 教师 | teacher | 123456 | 可管理题库、创建考试、上传资源 |
| 管理员 | admin | 123456 | 可管理用户、科目等系统配置 |

## 项目结构

```
teaching-platform/
├── backend/                 # 后端项目
│   ├── src/main/java/com/teaching/
│   │   ├── config/         # 配置类
│   │   ├── controller/     # 控制器
│   │   ├── dto/            # 数据传输对象
│   │   ├── entity/         # 实体类
│   │   ├── exception/      # 异常处理
│   │   ├── mapper/         # MyBatis Mapper
│   │   ├── security/       # 安全相关
│   │   ├── service/        # 服务层
│   │   └── utils/          # 工具类
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                # 前端项目
│   ├── src/
│   │   ├── api/            # API 请求
│   │   ├── router/         # 路由配置
│   │   ├── store/          # 状态管理
│   │   └── views/          # 页面组件
│   │       ├── admin/      # 管理员页面
│   │       ├── teacher/    # 教师页面
│   │       ├── student/    # 学生页面
│   │       └── common/     # 公共页面
│   ├── Dockerfile
│   └── package.json
├── mysql/
│   └── init/
│       └── init.sql        # 数据库初始化脚本
├── docker-compose.yml
└── README.md
```

## 端口说明

| 端口 | 服务 | 说明 |
|------|------|------|
| 18080 | Nginx | 前端服务 |
| 18079 | Spring Boot | 后端 API |
| 13307 | MySQL | 数据库服务 |

## 常用命令

```bash
# 启动所有服务
docker compose up -d

# 停止所有服务
docker compose down

# 查看日志
docker compose logs -f backend

# 重新构建并启动
docker compose up -d --build

# 清理数据重新开始
docker compose down -v
docker compose up -d
```

## 数据库配置

- 数据库名：teaching_platform
- 用户名：root
- 密码：12345678
- 字符集：utf8mb4

## 权限说明

系统采用 RBAC 权限模型：

- **学生角色**：只能访问学生端功能（练习、考试、讨论、资源查看）
- **教师角色**：只能访问教师端功能（题库管理、考试管理、资源管理、答疑）
- **管理员角色**：只能访问管理端功能（用户管理、科目管理、数据统计）

登录时需选择对应角色，系统会验证用户是否拥有该角色权限。

## 注意事项

1. 首次启动需要等待数据库初始化完成（约 30 秒）
2. 后端服务依赖数据库健康检查，会自动等待数据库就绪
3. 所有数据持久化在 Docker volume 中，删除容器不会丢失数据
4. 如需重置数据，使用 `docker compose down -v` 清除数据卷

## License

MIT License
