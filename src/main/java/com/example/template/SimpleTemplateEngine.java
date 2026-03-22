package com.example.template;

import java.io.IOException;
import java.io.Writer;
import java.util.Map;

public class SimpleTemplateEngine {
    
    public void process(String templateName, Map<String, Object> data, Writer writer) throws IOException {
        if ("hello".equals(templateName)) {
            renderHelloTemplate(data, writer);
        }
    }
    
    private void renderHelloTemplate(Map<String, Object> data, Writer writer) throws IOException {
        writer.write("<!DOCTYPE html>\n");
        writer.write("<html>\n");
        writer.write("<head>\n");
        writer.write("<title>Hello Servlet</title>\n");
        writer.write("<meta charset=\"UTF-8\">\n");
        writer.write("</head>\n");
        writer.write("<body>\n");
        writer.write("<h3>Hello, World! - Servlet</h3>\n");
        writer.write("<p>这是一个简单的Servlet示例</p>\n");
        writer.write("<p>当前时间：" + data.get("currentTime") + "</p>\n");
        writer.write("</body>\n");
        writer.write("</html>\n");
    }
}