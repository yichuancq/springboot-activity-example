# Spring Boot 流程引擎示例项目

本项目提供了两个主流 BPM 流程引擎的入门示例，基于 Java + Spring Boot 实现，可直接运行体验流程引擎的核心用法。

## 项目结构

```
springboot-activity-example/
├── flowable-example/          # Flowable 流程引擎示例
│   ├── src/main/java/
│   │   └── com/example/flowable/
│   │       ├── FlowableApplication.java      # 启动类
│   │       ├── controller/                   # REST API
│   │       ├── service/                      # 业务服务
│   │       └── listener/                     # 监听器
│   └── src/main/resources/
│       └── processes/                        # BPMN 流程定义
│           └── leave-request.bpmn20.xml
│
├── camunda-example/           # Camunda 流程引擎示例
│   ├── src/main/java/
│   │   └── com/example/camunda/
│   │       ├── CamundaApplication.java       # 启动类
│   │       ├── controller/                   # REST API
│   │       ├── service/                      # 业务服务
│   │       └── listener/                     # 监听器
│   └── src/main/resources/
│       └── processes/                        # BPMN 流程定义
│           └── leave-request.bpmn
│
└── pom.xml                   # 父 POM
```

## 技术栈

| 组件 | 版本 |
|------|------|
| Java | 17 |
| Spring Boot | 3.2.0 |
| Flowable | 7.0.1 |
| Camunda | 7.21.0 |
| H2 Database | Runtime |

## 功能说明

### 请假流程示例

两个示例都实现了相同的请假审批流程，展示流程引擎核心功能：

```
开始 → 员工提交请假申请 → 经理审批 → [网关判断]
                                        ↓
                        批准 → 发送批准通知 → 结束
                        拒绝 → 发送拒绝通知 → 结束
```

### 核心功能点

1. **流程定义** - BPMN 2.0 标准流程定义文件
2. **流程启动** - 通过 API 启动流程实例
3. **用户任务** - 经理审批任务，使用候选组分配
4. **网关分支** - 根据审批结果走不同分支
5. **服务任务** - 自动执行批准/拒绝后的业务逻辑
6. **任务监听器** - 任务创建时触发监听

## 运行方式

### 环境要求

- JDK 17+
- Maven 3.6+

### 启动 Flowable 示例

```bash
cd flowable-example
mvn spring-boot:run
```

服务地址：http://localhost:8081

### 启动 Camunda 示例

```bash
cd camunda-example
mvn spring-boot:run
```

服务地址：http://localhost:8082

## API 接口

### 1. 启动请假流程

```bash
POST /api/process/start
Content-Type: application/json

{
    "employeeName": "张三",
    "days": 3,
    "reason": "年假"
}
```

响应：
```json
{
    "success": true,
    "processInstanceId": "xxx-xxx-xxx",
    "message": "流程已启动"
}
```

### 2. 查询待办任务

```bash
GET /api/process/tasks/{assignee}
```

### 3. 完成审批任务

```bash
POST /api/process/complete/{taskId}
Content-Type: application/json

{
    "approved": true
}
```

### 4. 查询流程实例

```bash
GET /api/process/processes
```

### 5. 查询流程定义

```bash
GET /api/process/definitions
```

## 测试结果

### Flowable 测试

```
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Camunda 测试

```
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

运行测试：
```bash
# Flowable 测试
cd flowable-example
mvn test -Dtest=FlowableProcessTest

# Camunda 测试
cd camunda-example
mvn test -Dtest=CamundaProcessTest
```

## 打包发布

### 打包为 JAR

```bash
# Flowable
cd flowable-example
mvn clean package

# Camunda
cd camunda-example
mvn clean package
```

生成的 JAR 文件位于 `target/` 目录下。

### 运行 JAR

```bash
java -jar flowable-example-1.0-SNAPSHOT.jar
java -jar camunda-example-1.0-SNAPSHOT.jar
```

## 开发事项

### 添加新流程

1. 在 `src/main/resources/processes/` 目录下创建 BPMN 文件
2. Flowable 使用 `.bpmn20.xml` 后缀
3. Camunda 使用 `.bpmn` 后缀
4. 流程定义会自动部署

### 流程变量

流程中可用的变量：

| 变量名 | 类型 | 说明 |
|--------|------|------|
| employeeName | String | 员工姓名 |
| days | Long | 请假天数 |
| reason | String | 请假原因 |
| approved | Boolean | 审批结果 |

### 监听器开发

**Flowable 监听器：**
```java
public class MyTaskListener implements TaskListener {
    @Override
    public void notify(DelegateTask delegateTask) {
        // 处理逻辑
    }
}
```

**Camunda 监听器：**
```java
public class MyTaskListener implements TaskListener {
    @Override
    public void notify(DelegateTask delegateTask) {
        // 处理逻辑
    }
}
```

### 服务任务开发

**Flowable 服务任务：**
```java
public class MyServiceDelegate implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {
        // 处理逻辑
    }
}
```

**Camunda 服务任务：**
```java
public class MyServiceDelegate implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {
        // 处理逻辑
    }
}
```

### 数据库配置

默认使用 H2 内存数据库，生产环境建议切换到 MySQL/PostgreSQL：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/flowable?useSSL=false&serverTimezone=UTC
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: root
    password: your-password
```

## Flowable vs Camunda 对比

| 特性 | Flowable | Camunda |
|------|----------|---------|
| 开源协议 | Apache 2.0 | Apache 2.0 |
| 社区活跃度 | 高 | 高 |
| 文档完善度 | 良好 | 优秀 |
| 可视化工具 | Flowable UI | Camunda Modeler |
| Spring Boot 集成 | 官方支持 | 官方支持 |
| DMN 支持 | 支持 | 支持 |
| CMMN 支持 | 支持 | 支持 |

## 常见问题

### 1. 流程定义未自动部署

确保 BPMN 文件放在正确的目录：
- Flowable: `src/main/resources/processes/` (后缀 `.bpmn20.xml`)
- Camunda: `src/main/resources/processes/` (后缀 `.bpmn`)

### 2. 任务查询不到

任务使用候选组分配，查询时需使用 `taskCandidateGroup` 而非 `taskAssignee`。

### 3. History Time To Live 错误

Camunda 需要在流程定义中设置 `camunda:historyTimeToLive` 属性，或在配置中禁用检查：
```yaml
camunda:
  bpm:
    enforce-history-time-to-live: false
```

## 参考资料

- [Flowable 官方文档](https://www.flowable.com/open-source/docs/)
- [Camunda 官方文档](https://docs.camunda.org/)
- [BPMN 2.0 规范](https://www.omg.org/spec/BPMN/2.0/)
