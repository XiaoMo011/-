# 基于协同过滤的用户画像与推荐系统

## 项目简介

本项目是一个完整的离线推荐系统JavaWeb课程设计，使用Spring Boot + Vue + Element UI构建，纯Java实现协同过滤推荐算法。系统分为**管理员端**和**用户端**，用户端包含个性化智能推荐功能。

---

## 一、项目架构

把推荐系统想象成一个**智能导购**：

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           推荐系统经典五层架构                                │
├───────────────┬───────────────┬───────────────┬───────────────┬───────────┤
│    数据层     │    召回层     │    排序层     │   重排序层    │   展示层   │
├───────────────┼───────────────┼───────────────┼───────────────┼───────────┤
│ 用户行为日志  │  多路召回     │  精细排序     │  业务打散     │  Web前端  │
│ 物品元数据    │  协同过滤     │  CTR预估     │  多样性控制   │  移动端   │
│ 上下文信息    │  内容匹配     │  评分预测     │  新鲜度控制   │  API接口  │
│ 社交关系      │  热门召回     │  模型融合     │  商业规则     │  小程序   │
│ 实时特征      │  向量召回     │  特征交叉     │  流量调控     │           │
└───────────────┴───────────────┴───────────────┴───────────────┴───────────┘
```

- **数据层**：记住用户干了什么（看了啥、买了啥、评了几分）
- **召回层**：从海量商品中快速挑出几百个"可能感兴趣"的候选（粗筛）
- **排序层**：对这几百个精挑细选，排出先后顺序（精排）
- **重排序层**：检查一下别全是同一类东西，穿插点新鲜的（打散）
- **展示层**：把最终结果漂亮地展示给用户

---

## 二、功能模块

### 用户端（前台）
| 功能 | 描述 |
|------|------|
| 注册/登录 | 用户账户管理 |
| 首页推荐 | 基于协同过滤的个性化推荐列表，含推荐理由 |
| 物品详情 | 查看物品详细信息、评分、相似物品推荐 |
| 评分/收藏 | 对物品打分(1-5星)和收藏，产生行为数据 |
| 浏览历史 | 查看个人浏览、评分记录 |
| 个人画像 | 可视化展示用户偏好标签 |
| 搜索 | 关键词搜索物品 |

### 管理员端（后台）
| 功能 | 描述 |
|------|------|
| 仪表盘 | 用户数、物品数、评分数统计 |
| 用户管理 | 用户CRUD、查看用户画像 |
| 物品管理 | 物品CRUD、分类管理 |
| 推荐算法管理 | 手动触发离线训练、切换算法组合、查看评估指标 |
| 数据管理 | 导入/导出评分数据、数据清洗 |

---

## 三、技术栈

| 组件 | 选型 | 通俗解释 |
|------|------|---------|
| 后端框架 | Spring Boot 2.7.x | Java最主流的Web框架，约定优于配置 |
| ORM框架 | MyBatis-Plus 3.5.x | 不用手写SQL就能操作数据库 |
| 数据库 | MySQL 5.7+ | 最常用的关系型数据库 |
| 构建工具 | Maven 3.6+ | Java项目的"包管理器" |
| 前端框架 | Vue 2.x + Element UI | 数据驱动视图 + 漂亮的现成组件 |
| 推荐算法 | **纯Java实现** | 课程设计要求，不引入外部依赖 |

---

## 四、推荐算法详解

### 四种算法对比

| 算法 | 一句话原理 | 优点 | 缺点 |
|------|-----------|------|------|
| **User-CF** | "跟你口味相似的人也喜欢这个" | 推荐多样性好 | 用户多时计算慢 |
| **Item-CF** | "喜欢这个的人也喜欢那个" | 可解释性强，效果好 | 物品多了矩阵大 |
| **Content-Based** | "你以前喜欢科技书，给你推更多科技书" | 没有评分也能推 | 只能推相似类型 |
| **LFM/SVD** | "把用户和物品变成数学向量，向量越接近越匹配" | 精度最高 | 计算较复杂 |

### 算法流程

```
用户行为数据 → [数据预处理] → [多路召回] → [混合排序] → [重排序] → [推荐结果]
```

### 混合排序策略
```
最终分数 = 0.25×UserCF分 + 0.30×ItemCF分 + 0.20×Content分 + 0.25×LFM分
```

### 评估指标
| 指标 | 通俗解释 |
|------|---------|
| 准确率(Precision) | 推荐的10个里，几个真被喜欢了？ |
| 召回率(Recall) | 用户喜欢的东西，系统找出了几个？ |
| 覆盖率(Coverage) | 是不是总推那几样热门的？ |
| 多样性(Diversity) | 推荐结果是不是五花八门？ |

---

## 五、项目目录结构

```
recommendation-system/
├── CLAUDE.md                          # 【本文档】项目主控文档
├── backend/                           # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/recommend/
│       ├── RecommendApplication.java  # 启动类
│       ├── controller/
│       │   ├── admin/                 # 管理员端API
│       │   └── user/                  # 用户端API
│       ├── service/                   # 业务逻辑
│       │   └── impl/
│       ├── algorithm/                 # 【核心】推荐算法（纯Java）
│       │   ├── cf/       UserCF.java, ItemCF.java
│       │   ├── content/  ContentBased.java
│       │   ├── mf/       LFM.java
│       │   └── evaluate/ Evaluator.java
│       ├── model/
│       │   ├── entity/   数据库实体
│       │   ├── dto/      数据传输对象
│       │   └── vo/       视图对象
│       ├── mapper/       MyBatis-Plus Mapper
│       ├── config/       配置类
│       └── common/       通用工具
├── frontend/                          # Vue 2 前端
│   └── src/
│       ├── views/user/    用户端页面
│       ├── views/admin/   管理员端页面
│       ├── components/    可复用组件
│       ├── api/           后端API调用
│       ├── router/        路由
│       └── store/         状态管理
└── data/
    └── init.sql           # 建表+模拟数据
```

---

## 六、数据库表（6张）

| 表名 | 用途 | 核心字段 |
|------|------|---------|
| `user` | 用户信息 | id, username, password, email |
| `item` | 物品信息 | id, title, category, tags, price, cover_url |
| `rating` | 用户评分 | id, user_id, item_id, score(1-5) |
| `user_behavior` | 行为日志 | id, user_id, item_id, behavior_type |
| `user_profile` | 用户画像 | id, user_id, tag, weight |
| `recommend_result` | 推荐缓存 | id, user_id, item_ids_json, algorithm_type |

---

## 七、API接口

### 用户端
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/user/login | 登录 |
| POST | /api/user/register | 注册 |
| GET | /api/user/profile | 个人画像 |
| GET | /api/recommend/feed | 个性化推荐 |
| GET | /api/item/{id} | 物品详情 |
| GET | /api/item/{id}/similar | 相似物品 |
| POST | /api/rating | 提交评分 |
| GET | /api/rating/my | 评分历史 |
| GET | /api/search?keyword= | 搜索 |

### 管理员端
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/admin/dashboard | 仪表盘 |
| GET/POST/PUT/DELETE | /api/admin/users | 用户管理 |
| GET/POST/PUT/DELETE | /api/admin/items | 物品管理 |
| POST | /api/admin/algorithm/train | 触发训练 |
| GET | /api/admin/algorithm/evaluate | 评估指标 |
| GET | /api/admin/algorithm/config | 算法配置 |

---

## 八、如何运行

### 前提条件
- JDK 8+
- MySQL 5.7+
- Node.js 14+
- Maven 3.6+

### 后端启动
```bash
# 1. 创建数据库
mysql -u root -p < data/init.sql

# 2. 修改 backend/src/main/resources/application.yml 中的数据库密码

# 3. 启动后端
cd backend
mvn clean package -DskipTests
java -jar target/recommend-0.0.1-SNAPSHOT.jar
```

### 前端启动
```bash
cd frontend
npm install
npm run serve
```

### 访问地址
- 用户端：http://localhost:8081
- 管理员端：http://localhost:8081/#/admin/dashboard
- 后端API：http://localhost:8080

---

## 九、常见问题

**Q: 为什么协同过滤比简单推荐好？**
简单推荐=推最热门的给所有人（所有人看到的都一样）。协同过滤=找到和你相似的人，推他们喜欢的但你还没看过的（千人千面）。

**Q: 在线推荐 vs 离线推荐的区别？**
在线=用户请求了才实时计算（快但吃资源）。离线=提前算好存起来，用户请求时直接取。本项目做离线就够了。

**Q: 评分矩阵很稀疏怎么办？**
LFM/SVD发挥作用——即使矩阵大部分是空的，也能通过"降维"发现隐藏规律。

**Q: 冷启动问题怎么处理？**
新用户→热门推荐+兴趣标签选择；新物品→基于内容推荐。
