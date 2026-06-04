package com.empresa.consultor.config;

import com.slack.api.bolt.App;
import com.slack.api.bolt.AppConfig;
import com.slack.api.bolt.socket_mode.SocketModeApp;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SlackConfig {

    @Value("${slack.bot-token}")
    private String botToken;

    @Value("${slack.signing-secret}")
    private String signingSecret;

    @Value("${slack.app-token}")
    private String appToken;

    @Bean
    public App slackApp() {
        AppConfig config = AppConfig.builder()
            .singleTeamBotToken(botToken)
            .signingSecret(signingSecret)
            .build();
        return new App(config);
    }

    /**
     * Inicia o Socket Mode (conexão WebSocket com o Slack).
     * Não é necessário expor nenhuma porta HTTP — ideal para ambientes internos.
     */
    @Bean
    public SocketModeApp socketModeApp(App app) throws Exception {
        SocketModeApp socketApp = new SocketModeApp(appToken, app);
        socketApp.startAsync();
        return socketApp;
    }
}
