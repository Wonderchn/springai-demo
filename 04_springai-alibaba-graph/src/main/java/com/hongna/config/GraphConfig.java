package com.hongna.config;


import com.alibaba.cloud.ai.graph.*;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.hongna.node.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Configuration
public class GraphConfig {


    private static final Logger log = LoggerFactory.getLogger(GraphConfig.class);


    @Bean("loopGraph")
    public CompiledGraph loopGraph(ChatClient.Builder clientBuilder) throws GraphStateException{
        KeyStrategyFactory keyStrategyFactory = () -> Map.of("topic",new ReplaceStrategy());
        // 定义状态图 StateGraph
        StateGraph stateGraph = new StateGraph("loopGraph", keyStrategyFactory);
        stateGraph.addNode("生成笑话",AsyncNodeAction.node_async(new GenerateJokeNode(clientBuilder)));
        stateGraph.addNode("评估笑话",AsyncNodeAction.node_async(new LoopEvaluateJokesNode(clientBuilder,7,3)));

        // 定义边
        stateGraph.addEdge(StateGraph.START,"生成笑话");
        stateGraph.addEdge("生成笑话","评估笑话");

        stateGraph.addConditionalEdges("评估笑话",AsyncEdgeAction.edge_async(new EdgeAction() {
            @Override
            public String apply(OverAllState state) throws Exception {
                return state.value("result","loop");
            }
        }),Map.of("loop","生成笑话","break",StateGraph.END));
        return stateGraph.compile();
    }

    @Bean("simpleGraph")
    public CompiledGraph simpleGraph(ChatClient.Builder clientBuilder) throws GraphStateException {
        KeyStrategyFactory keyStrategyFactory = () -> Map.of("word", new ReplaceStrategy());
        // 创建状态图
        StateGraph stateGraph = new StateGraph("simpleGraph", keyStrategyFactory);
        // 添加节点
        stateGraph.addNode("SentenceConstructionNode",
                AsyncNodeAction.node_async(new SentenceConstructionNode(clientBuilder)));
        stateGraph.addNode("TranslationNode",
                AsyncNodeAction.node_async(new TranslationNode(clientBuilder)));
        // 定义边
        stateGraph.addEdge(StateGraph.START, "SentenceConstructionNode");
        stateGraph.addEdge("SentenceConstructionNode", "TranslationNode");
        stateGraph.addEdge("TranslationNode", StateGraph.END);

        // 编译状态图 放入容器
        return stateGraph.compile();
    }



    @Bean("helloGraph")
    public CompiledGraph helloGraph(ChatClient.Builder clientBuilder) throws GraphStateException {
        KeyStrategyFactory keyStrategyFactory = () -> Map.of("name", new ReplaceStrategy());
        StateGraph graph = new StateGraph(keyStrategyFactory);
        // 只有一个节点：打招呼
        graph.addNode("hello", AsyncNodeAction.node_async((NodeAction) state -> {
            log.info("hello state {}" , state);
            return Map.of("name", "hello world");
        }));
        graph.addEdge(StateGraph.START, "hello");
        graph.addEdge("hello", StateGraph.END);
        return graph.compile();
    }



    @Bean("conditionalGraph")
    public CompiledGraph conditionalGraph(ChatClient.Builder clientBuilder) throws GraphStateException{
        KeyStrategyFactory keyStrategyFactory = () -> Map.of("topic",new ReplaceStrategy());
        // 定义状态图 StateGraph
        StateGraph stateGraph = new StateGraph("conditionalGraph", keyStrategyFactory);

        stateGraph.addNode("生成笑话",AsyncNodeAction.node_async(new GenerateJokeNode(clientBuilder)));
        stateGraph.addNode("评估笑话",AsyncNodeAction.node_async(new EvaluateJokesNode(clientBuilder)));
        stateGraph.addNode("优化笑话",AsyncNodeAction.node_async(new EnhancejokeQualityNode(clientBuilder)));

        stateGraph.addEdge(StateGraph.START,"生成笑话");
        stateGraph.addEdge("生成笑话","评估笑话");
        stateGraph.addConditionalEdges("评估笑话",AsyncEdgeAction.edge_async(
                        state -> state.value("result","优秀")),
                Map.of("优秀",StateGraph.END,
                        "不够优秀","优化笑话"));
        stateGraph.addEdge("优化笑话",StateGraph.END);

        return stateGraph.compile();
    }
}
