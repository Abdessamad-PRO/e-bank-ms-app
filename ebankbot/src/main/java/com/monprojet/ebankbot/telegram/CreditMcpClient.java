package com.monprojet.ebankbot.telegram;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.http.HttpRequest;
import java.util.Map;

// Volontairement separe des outils du LLM : le chatId vient de Telegram, jamais de l'IA
@Component
public class CreditMcpClient {

    private final String url;
    private final String key;

    public CreditMcpClient(@Value("${credit.mcp.url}") String url, @Value("${credit.mcp.key}") String key) {
        this.url = url;
        this.key = key;
    }

    public String appeler(String outil, Map<String, Object> arguments) {
        var transport = HttpClientStreamableHttpTransport.builder(url)
                .requestBuilder(HttpRequest.newBuilder().header("X-MCP-KEY", key))
                .build();
        try (McpSyncClient client = McpClient.sync(transport).build()) {
            client.initialize();
            var resultat = client.callTool(McpSchema.CallToolRequest.builder(outil)
                    .arguments(arguments).build());
            if (Boolean.TRUE.equals(resultat.isError())) {
                throw new IllegalStateException("Echec de l'outil " + outil);
            }
            return ((McpSchema.TextContent) resultat.content().get(0)).text();
        }
    }
}
