package com.monprojet.ebankbot.security;

import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import org.springframework.ai.mcp.customizer.McpClientCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.http.HttpRequest;

@Configuration
public class McpKeyConfig {

    // Ajoute la cle aux connexions MCP vers customerservice et ebankservice
    @Bean
    McpClientCustomizer<HttpClientStreamableHttpTransport.Builder> mcpKey(
            @Value("${credit.mcp.key}") String key) {
        return (name, builder) -> builder.requestBuilder(HttpRequest.newBuilder().header("X-MCP-KEY", key));
    }
}
