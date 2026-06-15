# 个性化资源生成与学习多智能体系统

## 项目概述

基于大模型的个性化资源生成与学习多智能体系统，用于第十五届中国软件杯大赛A组参赛项目。

## 技术栈

### 后端
- Python 3.10+
- FastAPI 0.104+
- SQLAlchemy (ORM)
- MongoDB (文档存储)
- Redis (缓存)
- JWT认证

### 前端
- Vue.js 3.x
- Element Plus 2.x
- ECharts 5.x
- Pinia (状态管理)
- Vue Router 4.x

### AI能力
- 讯飞星火大模型（对话/生成/问答）
- 多智能体协同架构

## 系统架构

### 六大智能体模块

1. **学生画像构建智能体 (Profile Agent)**
   - 对话式交互采集学生信息
   - 自动抽取学习特征
   - 动态更新学生画像

2. **多模态资源生成智能体 (Resource Agent)**
   - 文档生成（Markdown/PDF）
   - 思维导图生成
   - 练习题库生成
   - 代码示例生成
   - 学术材料生成

3. **学习路径规划智能体 (Path Planning Agent)**
   - 个性化路径规划
   - 前置依赖分析
   - 动态进度追踪

4. **资源推送智能体 (Recommendation Agent)**
   - 精准资源匹配
   - 学习时机预测
   - 多维度推送策略

5. **智能答疑辅导智能体 (Q&A Agent)**
   - 多模态即时答疑
   - 问题分类与分析
   - 个性化答案生成

6. **学习效果评估智能体 (Evaluation Agent)**
   - 五维度评估体系
   - 趋势分析与可视化
   - 智能改进建议

## 快速开始

### 环境要求

- Python 3.10+
- Node.js 16+
- MySQL 8.0+
- MongoDB 6.0+
- Redis 7.x

### 后端启动

```bash
cd backend

pip install -r requirements.txt

uvicorn app.main:app --reload --port 8000
```

### 前端启动

```bash
cd frontend

npm install

npm run dev
```

访问 http://localhost:3000 查看前端界面

## API接口说明

### 认证接口
- POST /api/v1/auth/register - 用户注册
- POST /api/v1/auth/login - 用户登录

### 画像接口
- POST /api/v1/profile/chat - 对话式画像采集
- GET /api/v1/profile/{user_id} - 获取学生画像

### 资源接口
- POST /api/v1/resources/generate - 生成学习资源
- GET /api/v1/resources/task/{task_id} - 查询生成状态

### 学习路径接口
- GET /api/v1/path/{user_id}/{course_id} - 获取学习路径
- POST /api/v1/path/{user_id}/{course_id}/update - 更新学习进度

### 答疑接口
- POST /api/v1/qa/ask - 提交问题
- GET /api/v1/qa/history/{user_id} - 获取问答历史

### 评估接口
- GET /api/v1/evaluation/report/{user_id} - 获取评估报告
- GET /api/v1/evaluation/dashboard/{user_id} - 获取仪表盘数据

## 数据库设计

### MySQL表结构
- users - 用户表
- courses - 课程表
- learning_records - 学习记录表

### MongoDB集合
- student_profiles - 学生画像
- learning_resources - 学习资源
- qa_history - 答疑历史
- evaluation_reports - 评估报告

## 核心功能特性

✅ 对话式学生画像自主构建  
✅ 多模态资源自动生成（6种类型）  
✅ 个性化学习路径规划  
✅ 智能辅导答疑系统  
✅ 多维度学习效果评估  
✅ 内容安全校验机制  
✅ 可视化数据展示  

## 开发团队

本项目为第十五届中国软件杯大赛A组参赛作品
