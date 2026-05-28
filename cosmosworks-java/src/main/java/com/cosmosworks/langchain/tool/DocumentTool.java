package com.cosmosworks.langchain.tool;

import dev.langchain4j.agent.Tool;
import org.springframework.stereotype.Component;

@Component
public class DocumentTool {

    @Tool(name = "readDocument", value = "读取文档内容")
    public String readDocument(String filePath) {
        return "文档内容: " + filePath;
    }

    @Tool(name = "searchDocument", value = "搜索文档")
    public String searchDocument(String keyword) {
        return "搜索结果: 找到包含 '" + keyword + "' 的文档";
    }

    @Tool(name = "writeDocument", value = "写入文档")
    public String writeDocument(String filePath, String content) {
        return "文档已写入: " + filePath;
    }
}