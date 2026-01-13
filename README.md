# Elasticsearch Spring Boot 集成示例

基于 Spring Boot 3.5.9 和 Elasticsearch Java Client 8.14.3 的 Elasticsearch 集成示例项目。

## 📋 项目概述

本项目演示如何在 Spring Boot 应用中集成 Elasticsearch，涵盖索引管理、文档操作以及多种查询方式。

## 🛠️ 技术栈

| 组件 | 版本 |
|------|------|
| Java | 17 |
| Spring Boot | 3.5.9 |
| Elasticsearch Java Client | 8.14.3 |
| Jackson Databind | 2.17.0 |
| Lombok | - |

## 📁 项目结构

```
src/
├── main/
│   ├── java/com/example/elasticsearch/
│   │   ├── ElasticsearchApplication.java    # 应用入口
│   │   ├── config/
│   │   │   └── ElasticsearchConfig.java     # ES 客户端配置
│   │   ├── entity/
│   │   │   └── User.java                    # 实体类
│   │   └── utils/
│   │       └── EsUtils.java                 # 工具类
│   └── resources/
│       └── application.properties           # 配置文件
└── test/
    └── java/com/example/elasticsearch/
        └── ElasticsearchTest.java           # 测试用例
```

## ⚙️ 配置说明

在 `application.properties` 中配置 Elasticsearch 连接信息：

```properties
spring.application.name=elasticsearch
elasticsearch.host=localhost
elasticsearch.port=9200
elasticsearch.username=elastic
elasticsearch.password=your_password
```

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- Elasticsearch 8.x（运行在本地 9200 端口）

### 运行步骤

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd elasticsearch
   ```

2. **修改配置**
   
   编辑 `src/main/resources/application.properties`，填入正确的 Elasticsearch 连接信息。

3. **构建项目**
   ```bash
   mvn clean install
   ```

4. **运行应用**
   ```bash
   mvn spring-boot:run
   ```

5. **运行测试**
   ```bash
   mvn test
   ```

## 📚 功能示例

### 索引操作

| 方法 | 描述 |
|------|------|
| `contextLoads()` | 创建索引 |
| `exitEs()` | 检查索引是否存在 |
| `deleteIndex()` | 删除索引 |

### 文档 CRUD

| 方法 | 描述 |
|------|------|
| `addDocument()` | 添加单个文档 |
| `getDocument()` | 获取文档 |
| `updateDocument()` | 更新文档 |
| `deleteDocument()` | 删除文档 |
| `addBulkDocument()` | 批量添加文档 |

### 查询操作

| 方法 | 描述 |
|------|------|
| `searchByMatch()` | Match 全文查询 |
| `searchByTerm()` | Term 精确查询 |
| `searchByRange()` | Range 范围查询 |
| `searchByBool()` | Bool 组合查询 |
| `searchWithPaging()` | 分页 + 排序查询 |
| `searchWithHighlight()` | 高亮查询 |
| `searchAll()` | 查询全部文档 |


