package com.empresa.consultor.slack;

import com.empresa.consultor.agent.AgentResult;
import com.empresa.consultor.agent.ConsultorAgent;
import com.slack.api.bolt.App;
import com.slack.api.bolt.context.builtin.EventContext;
import com.slack.api.model.block.LayoutBlock;
import com.slack.api.model.event.AppMentionEvent;
import com.slack.api.model.event.MessageEvent;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SlackEventHandler {

    private static final Logger log = LoggerFactory.getLogger(SlackEventHandler.class);

    private final App                  slackApp;
    private final ConsultorAgent       agent;
    private final SlackMessageFormatter formatter;

    public SlackEventHandler(App slackApp, ConsultorAgent agent, SlackMessageFormatter formatter) {
        this.slackApp  = slackApp;
        this.agent     = agent;
        this.formatter = formatter;
    }

    @PostConstruct
    public void registerHandlers() {
        // ── Menção no canal (@consultor-ia sua pergunta) ───────────────────
        slackApp.event(AppMentionEvent.class, (payload, ctx) -> {
            String text = removeMention(payload.getEvent().getText());
            if (text.isBlank()) {
                ctx.say("Olá! Me faça uma pergunta sobre ITOps, DP ou Jurídico. :wave:");
                return ctx.ack();
            }
            processAndReply(text, ctx);
            return ctx.ack();
        });

        // ── Mensagem direta (DM) ──────────────────────────────────────────
        slackApp.event(MessageEvent.class, (payload, ctx) -> {
            MessageEvent event = payload.getEvent();
            boolean isDM    = "im".equals(event.getChannelType());
            boolean isHuman = event.getBotId() == null;
            if (isDM && isHuman && event.getText() != null) {
                processAndReply(event.getText(), ctx);
            }
            return ctx.ack();
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private void processAndReply(String question, EventContext ctx) {
        try {
            ctx.say(r -> r.blocks(formatter.formatTyping()));

            AgentResult result = agent.process(question);
            List<LayoutBlock> blocks = formatter.format(result);

            ctx.say(r -> r.blocks(blocks));

        } catch (Exception e) {
            log.error("Erro ao processar pergunta: {}", e.getMessage(), e);
            try {
                ctx.say(r -> r.blocks(formatter.formatError()));
            } catch (Exception ignored) {}
        }
    }

    private String removeMention(String text) {
        return text.replaceAll("<@[^>]+>", "").trim();
    }
}
