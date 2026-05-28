package com.cosmosworks.langchain.tool;

import dev.langchain4j.agent.Tool;
import org.springframework.stereotype.Component;

@Component
public class CodeGenerateTool {

    @Tool(name = "generateCode", value = "生成代码")
    public String generateCode(String requirement, String language) {
        return "代码生成工具: 生成 " + language + " 代码，功能: " + requirement;
    }

    @Tool(name = "explainCode", value = "解释代码")
    public String explainCode(String code) {
        return "代码解释: 这是 " + code.split("\\n")[0] + " 相关的代码";
    }

    @Tool(name = "reviewCode", value = "代码审查")
    public String reviewCode(String code) {
        return "代码审查完成，建议改进: 1. 添加注释 2. 优化命名";
    }
}