# PC DIY 攒机助手 — 设计文档

> 日期：2026-06-05
> 状态：待审核

## 概述

面向中国市场的 PC 攒机选配工具。用户自由选择 8 大品类的配件型号，系统汇总参考总价，最终跳转识货进行比价购买。

### 核心定位

- 纯选配工具，无登录，用完即走
- 不做精确价格，仅提供参考价区间
- 不做兼容性检查，用户自由搭配
- 不做自有价格库，比价跳转识货

---

## 一、技术栈

| 层 | 技术 |
|---|------|
| 前端 | Vue 3 + Vue Router + Pinia |
| 后端 | Spring Boot 3 + MySQL |
| 部署 | 前端 Nginx / 后端 Jar |

---

## 二、配件品类

8 个品类，一个不多一个不少：

1. CPU
2. 主板
3. 显卡
4. 内存
5. 硬盘
6. 机箱
7. 电源
8. 散热器

---

## 三、数据模型

### 品类表 `category`

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INT | 主键 |
| name | VARCHAR(32) | CPU / 主板 / 显卡 / ... |
| sort_order | INT | 排序，默认等于 id |

### 配件表 `component`

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| category_id | INT | 外键，所属品类 |
| name | VARCHAR(128) | 型号，如 "i5-14600KF 散片" |
| brand | VARCHAR(64) | 品牌，如 Intel / 华硕 / 七彩虹 |
| specs | TEXT | 规格简要，JSON 格式 |
| image_url | VARCHAR(512) | 配件图片 URL |
| price_min | DECIMAL(10,2) | 参考最低价 |
| price_max | DECIMAL(10,2) | 参考最高价 |
| search_keyword | VARCHAR(256) | 识货搜索关键词 |
| status | TINYINT | 1=上架 0=下架 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### 价格策略

- 初期：人工估计参考价区间，直接填入 `price_min` / `price_max`
- 后期：定时爬虫脚本抓取识货最低价，自动更新（独立于主服务运行）
- 爬虫失败时保留上次数据，不影响网站可用性

---

## 四、API 设计

所有接口返回 JSON，RESTful 风格。基础路径 `/api`。

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/categories | 获取所有品类，按 sort_order 排序 |
| GET | /api/components?categoryId={id}&status=1 | 按品类获取配件列表，不分页 |
| GET | /api/components/{id} | 获取单个配件详情 |
| GET | /api/components/search?keyword={kw}&categoryId={id} | 按型号模糊搜索 |
| POST | /api/price/links | 批量生成识货比价链接 |

### POST /api/price/links

请求体：
```json
{
  "componentIds": [1, 3, 5]
}
```

响应：
```json
{
  "links": [
    {"componentId": 1, "name": "i5-14600KF 散片", "url": "https://www.shihuo.cn/search?k=i5-14600KF+散片"},
    {"componentId": 3, "name": "华硕 TUF B760M", "url": "https://www.shihuo.cn/search?k=华硕+TUF+B760M"}
  ]
}
```

`url` 由后端拼接 `search_keyword` 字段生成，前端直接在新标签页打开。

---

## 五、前端设计

### 页面结构

两页面，极简：

#### 页面 1：选配主页 `/`

左右分栏布局（响应式，宽屏左右、窄屏上下）：

**左侧：选配清单**

- 8 个品类竖直排列，每个品类一个槽位
- 已选中：显示型号名 + 参考价区间颜色标签
- 未选中：灰色占位提示 "选择 CPU" 等
- 底部固定栏：参考总价区间（最低合计 ¥X ~ 最高合计 ¥X）
- "一键比价" 按钮

**右侧：配件浏览**

- 顶部品类 Tab 切换（8 个品类）
- 搜索框：按名称模糊搜索
- 卡片列表：图片 | 品牌 | 型号 | 参考价区间
- 点击卡片 = 选中该配件，左侧清单同步更新

#### 页面 2：比价跳转 `/compare`

- 表格列出已选配件：品牌 | 型号 | 参考价区间 | "去识货比价" 按钮
- 每行一个按钮，逐个点击跳转（避免浏览器拦截批量弹窗）
- 上方显示参考总价摘要

### 状态管理（Pinia）

单 Store `buildStore`：

```js
{
  selected: { 1: componentId, 2: null, 3: componentId, ... }, // key=categoryId
  totalPriceMin: computed,
  totalPriceMax: computed
}
```

刷新即丢失，不持久化。

---

## 六、非功能需求

### 错误处理

- 后端统一异常拦截，返回 `{ code, message }` JSON
- 前端 axios 拦截器，网络异常统一提示
- 后端不可用时前端展示降级提示

### 性能

- 品类和配件数据全量不大（百级），不分页，前端缓存
- 图片使用 CDN 或外链，后端不存图片文件

### 测试

- 后端：Controller 集成测试 + Service 单元测试
- 前端：组件渲染 + Store 逻辑测试（Vitest）

---

## 七、不做的事情

- 不做用户系统（注册/登录/收藏）
- 不做兼容性检查
- 不做精确价格和价格历史
- 不做购物车和下单功能
- 不做配置分享链接
- 不做管理后台界面（初期直接用数据库管理工具维护配件数据）

---

## 八、后续迭代方向

1. 爬虫脚本补上，自动更新参考价
2. 简易管理后台（配件录入/上下架）
3. 兼容性基础检查（CPU 插槽 + 主板）
4. 配置截图/导出功能
5. 移动端适配优化
