package com.hongna.controller;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/graph")
public class GraphController {

    private static final Logger log = LoggerFactory.getLogger(GraphController.class);
    private final CompiledGraph simpleGraph;
    private final CompiledGraph helloGraph;


    public GraphController(
            @Qualifier("simpleGraph") CompiledGraph simpleGraph,
            @Qualifier("helloGraph") CompiledGraph helloGraph
    ) {
        this.helloGraph = helloGraph;
        this.simpleGraph = simpleGraph;
    }


    @GetMapping("/simpleGraph")
    public Map<String, Object> simpleGraph(@RequestParam("word") String word) {
        Optional<OverAllState> overAllStateOptional = simpleGraph.call(Map.of("word", word));
        Map<String, Object> data = overAllStateOptional.map(OverAllState::data).orElse(Map.of());
        return data;
    }


    @GetMapping("/helloGraph")
    public Map<String, Object> helloGraph(@RequestParam("word") String word) {
        Optional<OverAllState> overAllStateOptional = helloGraph.call(Map.of("word", word));
        Map<String, Object> data = overAllStateOptional.map(OverAllState::data).orElse(Map.of());
        return data;
    }
}
