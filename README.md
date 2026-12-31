# 大学成绩管理系统

面向高校教学场景的成绩管理系统，覆盖教务管理员、教师、学生三类角色，提供基础数据维护、开课安排、成绩录入与提交、成绩查询、成绩统计分析等完整功能。前端采用 Vue 3 与 Element Plus 实现响应式布局，后端基于 Spring Boot 4 与 MyBatis 提供 RESTful 接口，数据库为 MySQL 8，整体可通过 Docker Compose 一键部署。

## 一、功能概览

| 角色 | 功能 |
| --- | --- |
| 教务管理员 | 院系、专业、班级维护，学生与教师档案管理，课程维护，开课安排，成绩审核，全校统计分析 |
| 教师 | 查看本人开课情况，按班级批量录入平时与期末成绩，提交锁定成绩，查看课程成绩分布与班级、专业排名 |
| 学生 | 查看个人成绩单，按学期筛选，查看平均绩点、已获学分与班级排名 |

核心业务规则

1. 总评成绩按平时成绩 30%、期末成绩 70% 加权计算，保留一位小数
2. 绩点按五级制折算，总评低于 60 分绩点为 0，最高 5.0
3. 成绩提交后锁定，教师端只读，避免提交后被随意修改
4. 有成绩记录的学生、教师、课程与开课记录不允许直接删除，保证数据一致性

## 二、技术栈

| 层次 | 技术 |
| --- | --- |
| 后端框架 | Spring Boot 4.1.4、Spring MVC |
| 持久层 | MyBatis 4.1.0、MySQL 8.0、HikariCP |
| 安全 | HttpSession 登录态、拦截器按路径校验角色、密码明文比对（教学演示） |
| 前端框架 | Vue 3.5、Vite 6、Vue Router 4、Pinia 2 |
| 前端组件 | Element Plus 2.9、ECharts 5 |
| 部署 | Docker、Docker Compose、Nginx |

## 三、目录结构

```
大学成绩管理系统/
├── backend/                     后端工程（Spring Boot 4）
│   ├── src/main/java/com/jxust/grade/
│   │   ├── common/              统一响应、异常处理、登录用户对象
│   │   ├── config/              Web 配置（拦截器注册与跨域）
│   │   ├── security/            鉴权拦截器（会话校验与角色判断）
│   │   ├── entity/              实体类
│   │   ├── dto/                 请求与响应对象
│   │   ├── mapper/              持久层 Mapper 接口
│   │   ├── service/             业务逻辑
│   │   └── controller/          RESTful 接口
│   ├── src/main/resources/application.yml
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                    前端工程（Vue 3）
│   ├── src/api/                 接口封装
│   ├── src/layout/              后台整体布局
│   ├── src/router/              路由与权限守卫
│   ├── src/store/               用户状态
│   ├── src/views/               页面组件
│   ├── Dockerfile
│   └── package.json
├── sql/
│   ├── schema.sql               建库建表脚本
│   └── data.sql                 测试数据脚本
├── docker-compose.yml           一键部署编排文件
└── README.md
```

## 四、本地运行

### 1. 准备数据库

```bash
mysql -uroot -p < sql/schema.sql
mysql -uroot -p < sql/data.sql
```

脚本会创建数据库 grade_management，并写入 3 个院系、1 个专业（软件开发）、3 个班级共 120 名学生（学号 0000001 至 0000120）、4 名教师（T2001 至 T2004）、5 门课程、15 条开课记录与 400 条成绩记录，其中 241、242 班已提交，243 班留作待录入演示，系统账号共 125 个。

### 2. 启动后端

修改 backend/src/main/resources/application.yml 中的数据库账号密码，或通过环境变量覆盖

```bash
cd backend
mvn spring-boot:run
```

后端默认端口 8080，接口统一前缀 /api。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器访问 http://localhost:5173，开发环境已配置 /api 代理到 8080。

## 五、Docker 部署

需要先安装 Docker Desktop，Windows 上同时要启用 WSL2 或 Hyper-V 后端。

```bash
docker compose up -d --build
```

三个容器分别是 grade-mysql、grade-backend、grade-frontend，后端等 MySQL 健康检查通过才启动，MySQL 首次启动会自动执行 sql 目录下的建表与测试数据脚本。

启动完成后访问 http://localhost，Nginx 托管前端静态资源并将 /api 请求转发到后端容器。首次构建要下载基础镜像和依赖，国内网络一般十到二十分钟，后端构建已配置阿里云 Maven 镜像，前端已配置 npmmirror，两个工程也都加了 .dockerignore，不会把 target 和 node_modules 打进构建上下文。

常用排查命令，看某个容器为什么没起来：

```bash
docker compose ps
docker compose logs -f backend
docker compose down
```

## 六、测试账号

| 角色 | 账号 | 密码 | 说明 |
| --- | --- | --- | --- |
| 教务管理员 | admin | 123456 | 全部管理功能 |
| 教师 | T2001 至 T2004 | 123456 | 查看本人开课与成绩录入 |
| 学生 | 0000001 | 123456 | 软件开发241班学生 |
| 学生 | 其他学生为本人学号 | 123456 | 可在学生列表中查看 |

## 七、接口约定

统一响应结构

```json
{ "code": 200, "message": "操作成功", "data": {} }
```

code 为 200 表示成功，400 表示参数或业务校验失败，401 表示未登录或登录过期，403 表示无权限，500 表示服务端异常。除登录接口外，其余接口都需要先登录，登录状态保存在服务端 Session 中，浏览器带着 JSESSIONID Cookie 即可，前端 Axios 已配置 withCredentials。

主要接口

| 模块 | 方法与路径 |
| --- | --- |
| 登录 | POST /api/auth/login，GET /api/auth/info，PUT /api/auth/password |
| 基础数据 | GET/POST/PUT/DELETE /api/basic/departments、/majors、/classes |
| 学生 | GET /api/students，POST/PUT/DELETE /api/students |
| 教师 | GET /api/teachers，GET /api/teachers/all，POST/PUT/DELETE /api/teachers |
| 课程 | GET /api/courses，GET /api/courses/all，POST/PUT/DELETE /api/courses |
| 开课 | GET /api/offerings，POST /api/offerings，DELETE /api/offerings/{id} |
| 成绩 | GET /api/scores/offering/{id}，POST /api/scores/batch，POST /api/scores/offering/{id}/submit，GET /api/scores/my |
| 统计 | GET /api/stat/overview，/api/stat/offering/{id}，/api/stat/class-rank，/api/stat/major-rank |

## 八、常见问题

1. 端口冲突，后端 8080 与前端 5173 被占用时，修改 application.yml 的 server.port 与 vite.config.js 的 server.port
2. 数据库连接失败，确认 MySQL 已启动且 grade_management 库存在，账号密码与配置一致
3. 登录提示账号或密码不正确，测试数据统一使用 123456，若曾修改密码，可在数据库中把该账号的 password 字段改回 123456
4. Docker 首次构建较慢，镜像需要下载 Maven、Node 与 MySQL 基础镜像，可先配置国内镜像加速
