# Spring AI Demo 项目

本项目是一个 Spring AI 实战教程示例，涵盖了 Spring AI 的核心功能，包括基础对话、RAG 向量检索、MCP 工具调用以及 Graph 工作流编排。

## 项目结构

```
springai-demo/
├── 01_springai-quickStart/     # Spring AI 快速入门
├── 02_springai-rag/             # RAG 向量检索实战
├── 03_springai-mcp-server/      # MCP 工具服务器
├── 04_springai-alibaba-graph/   # Graph 工作流编排
└── pom.xml                      # 父 POM
```

## 技术栈

- **Spring Boot**: 3.4.0
- **Spring AI**: 1.0.0
- **Spring AI Alibaba**: 1.0.0.4
- **Java**: 17
- **AI 模型**: 智谱 GLM-4.5

## 模块详解

### 01_springai-quickStart - 快速入门

基础对话模块，展示 Spring AI 的核心用法。

**功能列表：**

| 接口 | 路径 | 说明 |
|------|------|------|
| 简单对话 | `GET /zhipu/simple?query=xxx` | 最简单的字符串输入输出 |
| 消息对话 | `GET /zhipu/message?query=xxx` | 使用 SystemMessage 和 UserMessage |
| 选项配置 | `GET /zhipu/chatOptions?query=xxx` | 配置模型参数（temperature, maxTokens 等） |
| 流式响应 | `GET /zhipu/stream/chat?query=xxx` | SSE 流式输出 |

**ChatClient 用法：**

| 接口 | 路径 | 说明 |
|------|------|------|
| 简单调用 | `GET /chatclient/simple` | 使用 ChatClient 构建器 |
| 实体转换 | `GET /chatclient/entity` | AI 响应直接转换为 Java 对象 |
| 流式响应 | `GET /chatclient/stream` | 流式输出 |
| Advisor 拦截 | `GET /chatclient/advisor` | 请求/响应拦截器 |

**对话记忆：**

| 接口 | 路径 | 说明 |
|------|------|------|
| 简单记忆 | `GET /chatMemory/simpleMessageChatMemoryAdvisor` | 自定义记忆 advisor |
| 消息记忆 | `GET /chatMemory/messageChatMemoryAdvisor` | 基于 MessageWindowChatMemory |

---

### 02_springai-rag - RAG 向量检索

基于向量数据库的检索增强生成模块。

**功能列表：**

| 接口 | 路径 | 说明 |
|------|------|------|
| 导入文档 | `GET /rag/import?content=xxx` | 向量数据库添加文档 |
| 向量搜索 | `POST /rag/search?query=xxx` | 相似度搜索 |

**咖啡问答 RAG 系统：**

| 接口 | 路径 | 说明 |
|------|------|------|
| 导入 QA | `GET /coffee/import` | 从 CSV 导入问答数据到向量库 |
| RAG 问答 | `GET /coffee/rag-ask?question=xxx` | 基于 RAG 的问答 |
| 普通问答 | `GET /coffee/ask?question=xxx` | 不使用 RAG 的直接问答 |
| 网页抓取 | `GET /coffee/fetcher?question=xxx` | 使用工具抓取网页内容 |

**技术实现：**
- 使用 `VectorStore` 存储文档向量
- 使用 `RetrievalAugmentationAdvisor` 实现 RAG 流程
- 使用 `VectorStoreDocumentRetriever` 自定义检索参数

---

### 03_springai-mcp-server - MCP 工具服务器

展示如何将 Java 方法暴露为 AI 工具。

**核心配置：**

```java
@Configuration
public class McpConfig {
    @Bean
    public ToolCallbackProvider getToolCallbackProvider(TimeTools timeTools) {
        return MethodToolCallbackProvider.builder()
            .toolObjects(timeTools)
            .build();
    }
}
```

**工具示例 - TimeTools：**

```java
@Tool(description = "获取当前时间")
public String getCurrentTime() {
    return LocalDateTime.now().toString();
}
```

---

### 04_springai-alibaba-graph - Graph 工作流

基于 Spring AI Alibaba Graph 的工作流编排模块。

**工作流类型：**

| 名称 | 接口 | 说明 |
|------|------|------|
| 简单流程 | `GET /graph/simpleGraph?word=xxx` | 句子的构建与翻译 |
| 问候流程 | `GET /graph/helloGraph?word=xxx` | 简单的 Hello World 示例 |
| 条件流程 | - | 根据评估结果选择分支 |
| 循环流程 | - | 循环生成直到满足条件 |

**节点类型：**

- `GenerateJokeNode`: 生成笑话
- `EvaluateJokesNode`: 评估笑话质量
- `EnhancejokeQualityNode`: 优化笑话
- `TranslationNode`: 翻译
- `SentenceConstructionNode`: 句子构造
- `LoopEvaluateJokesNode`: 循环评估（支持最大迭代次数）

**工作流配置示例：**

```java
@Bean("simpleGraph")
public CompiledGraph simpleGraph(ChatClient.Builder clientBuilder) {
    StateGraph stateGraph = new StateGraph("simpleGraph", keyStrategyFactory);
    stateGraph.addNode("句子的构建", new SentenceConstructionNode(clientBuilder));
    stateGraph.addNode("翻译", new TranslationNode(clientBuilder));
    
    stateGraph.addEdge(StateGraph.START, "句子的构建");
    stateGraph.addEdge("句子的构建", "翻译");
    stateGraph.addEdge("翻译", StateGraph.END);
    
    return stateGraph.compile();
}
```

## 配置说明

### 环境变量

```bash
# 智谱 AI API Key
export ZHIPU_KEY=your-api-key
```

### 配置文件示例

```yaml
spring:
  ai:
    zhipuai:
      api-key: ${ZHIPU_KEY}
      base-url: "https://open.bigmodel.cn/api/paas"
      chat:
        options:
          model: glm-4.5
```

## 运行方式

1. **设置环境变量：**
   ```bash
   export ZHIPU_KEY=your-zhipu-api-key
   ```

2. **启动单个模块：**
   ```bash
   cd 01_springai-quickStart
   mvn spring-boot:run
   ```

3. **构建整个项目：**
   ```bash
   mvn clean package
   ```

## 依赖版本

| 依赖 | 版本 |
|------|------|
| Spring Boot | 3.4.0 |
| Spring AI | 1.0.0 |
| Spring AI Alibaba | 1.0.0.4 |
| Java | 17 |

## 学习路径推荐

1. **入门**: 从 `01_springai-quickStart` 开始，学习 Spring AI 的基本用法
2. **进阶**: 学习 `02_springai-rag`，掌握 RAG 检索增强技术
3. **工具**: 学习 `03_springai-mcp-server`，了解如何为 AI 扩展工具能力
4. **架构**: 学习 `04_springai-alibaba-graph`，掌握复杂 AI 工作流编排

## 许可证

本项目仅供学习交流使用。
