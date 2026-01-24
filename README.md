# 百度促销平台

## 项目概述
一个基于Spring Boot的企业级促销管理平台，提供完整的促销活动管理、优惠券管理和规则引擎功能。

## 功能特性

### 核心功能
- 促销活动管理（创建、编辑、发布、取消）
- 多种优惠规则支持（满减、折扣、买赠等）
- 优惠券生成、分配和使用
- 用户优惠券领取和核销
- 多活动优惠叠加计算

### 规则引擎
- 基于Spring EL表达式的灵活规则配置
- 支持优先级管理和冲突解决
- 实时优惠计算

## 技术栈
- **后端框架**: Spring Boot 4.0.2
- **数据库**: MySQL 8.0
- **缓存**: Redis
- **构建工具**: Maven
- **API设计**: RESTful

## 快速开始

### 环境要求
- JDK 17+
- MySQL 8.0+
- Maven 3.8+

### 安装步骤
1. 克隆仓库：
   ```bash
   git clone https://github.com/your-repo/baidu-promotion.git
   ```
2. 配置数据库：
   ```bash
   mysql -u root -p < src/main/resources/schema.sql
   ```
3. 修改配置文件：
   编辑`src/main/resources/application.properties`中的数据库连接信息

4. 构建项目：
   ```bash
   mvn clean package
   ```

5. 运行应用：
   ```bash
   java -jar target/baidu-0.0.1-SNAPSHOT.jar
   ```

## API文档
启动应用后访问：
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI文档: `http://localhost:8080/v3/api-docs`

## 项目结构
```
src/
├── main/
│   ├── java/com/example/baidu/promotion/
│   │   ├── controller/     # API接口
│   │   ├── service/        # 业务逻辑
│   │   ├── repository/     # 数据访问
│   │   ├── entity/         # 数据实体
│   │   ├── dto/           # 数据传输对象
│   │   ├── engine/        # 规则引擎
│   │   └── config/        # 配置类
│   └── resources/         # 资源配置
└── test/                  # 单元测试
```

## 贡献指南
欢迎提交Issue和Pull Request。请确保：
1. 遵循现有代码风格
2. 添加适当的单元测试
3. 更新相关文档

## 许可证
MIT License