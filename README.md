# 攒机助手

面向中国市场的 PC 攒机选配工具。自由选择 8 大品类的配件型号，实时汇总参考总价，一键跳转京东比价。

## 技术栈

| 层 | 技术 |
|---|------|
| 前端 | Vue 3 + Vite + Vue Router + Pinia + Axios |
| 后端 | Spring Boot 3.3 + Spring Data JPA |
| 数据库 | MySQL 8 |
| 测试 | Vitest + JUnit 5 + MockMvc |

## 功能

- **8 大配件品类**：CPU、主板、显卡、内存、硬盘、机箱、电源、散热器
- **72 款热门型号**：覆盖入门到旗舰的主流 DIY 配件
- **参考价区间**：每款配件提供最低 ~ 最高参考价
- **品类搜索**：按型号关键词在当前品类内模糊搜索
- **实时总价**：选中配件即时汇总参考总价区间
- **一键比价**：批量生成京东搜索链接，逐个跳转查实价
- **暗色主题**：OLED 深色风格，长时使用不刺眼

### 不做的事情

- 不做用户系统（注册/登录）
- 不做兼容性检查
- 不做精确价格和价格历史
- 不做购物车和下单

## 项目结构

```
diy/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/pcdiy/
│       │   ├── PcDiyApplication.java
│       │   ├── config/           # CORS、全局异常处理
│       │   ├── entity/           # JPA 实体
│       │   ├── repository/       # Spring Data 仓库
│       │   ├── service/          # 业务逻辑
│       │   ├── controller/       # REST 接口
│       │   └── dto/              # 数据传输对象
│       ├── main/resources/
│       │   ├── application.yml
│       │   ├── schema.sql        # 建表 DDL
│       │   └── data.sql          # 种子数据
│       └── test/                 # 13 个单元测试
├── frontend/
│   ├── index.html
│   ├── vite.config.js
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── style.css             # 全局样式 / CSS 变量
│       ├── api/index.js          # Axios 封装
│       ├── router/index.js       # 路由配置
│       ├── stores/build.js       # Pinia 选配状态
│       ├── components/           # 5 个组件
│       ├── pages/                # 2 个页面
│       └── __tests__/            # 12 个单元测试
└── docs/superpowers/
    ├── specs/                    # 设计文档
    └── plans/                    # 实施计划
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.9+
- MySQL 8+
- Node.js 18+

### 1. 创建数据库

```sql
CREATE DATABASE IF NOT EXISTS pc_diy DEFAULT CHARACTER SET utf8mb4;
```

### 2. 修改数据库密码

编辑 `backend/src/main/resources/application.yml`，将 `password` 改为你的 MySQL root 密码。

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端启动在 http://localhost:8080

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端启动在 http://localhost:5173

### 5. 使用

打开浏览器访问 http://localhost:5173，左侧点击品类切换，右侧点击卡片选中配件，底部实时显示参考总价。选好后点击「去京东比价」跳转。

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/categories` | 获取所有品类 |
| GET | `/api/components?categoryId={id}` | 按品类获取配件列表 |
| GET | `/api/components/{id}` | 获取单个配件详情 |
| GET | `/api/components/search?keyword={kw}&categoryId={id}` | 按型号模糊搜索 |
| POST | `/api/price/links` | 批量生成京东比价链接 |

### POST /api/price/links

```json
// 请求
{ "componentIds": [1, 5, 8] }

// 响应
[
  {
    "componentId": 1,
    "name": "i5-14600KF 散片",
    "brand": "Intel",
    "priceMin": 1800.00,
    "priceMax": 2000.00,
    "url": "https://search.jd.com/Search?keyword=i5-14600KF+%E6%95%A3%E7%89%87"
  }
]
```

## 测试

```bash
# 后端测试 (13 tests)
cd backend && mvn test

# 前端测试 (12 tests)
cd frontend && npx vitest run
```

## 设计

详见 [设计文档](docs/superpowers/specs/2026-06-05-pc-diy-builder-design.md) 和 [实施计划](docs/superpowers/plans/2026-06-05-pc-diy-builder-plan.md)。
