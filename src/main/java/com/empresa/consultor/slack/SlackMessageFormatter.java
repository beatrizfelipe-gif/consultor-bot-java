package com.empresa.consultor.slack;

import com.empresa.consultor.agent.AgentResult;
import com.slack.api.model.block.Blocks;
import com.slack.api.model.block.LayoutBlock;
import com.slack.api.model.block.composition.BlockCompositions;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.slack.api.model.block.Blocks.*;
import static com.slack.api.model.block.composition.BlockCompositions.markdownText;

@Component
public class SlackMessageFormatter {

    /**
     * Monta os blocos do Slack com a resposta formatada.
     * Retorna uma lista de LayoutBlock pronta para usar no say().
     */
    public List<LayoutBlock> format(AgentResult result) {
        String dept   = result.department().getDisplayName();
        String emoji  = result.department().getEmoji();
        int    srcs   = result.sourcesFound();

        String headerText = String.format("%s *Consultor %s*  •  %d fonte(s) consultada(s)",
            emoji, dept, srcs);

        String disclaimerText =
            "_Esta resposta é gerada por IA com base nas políticas internas. " +
            "Para casos complexos, consulte o departamento diretamente._";

        return List.of(
            context(ctx -> ctx.elements(List.of(markdownText(headerText)))),
            divider(),
            section(s -> s.text(markdownText(result.answer()))),
            divider(),
            context(ctx -> ctx.elements(List.of(markdownText(disclaimerText))))
        );
    }

    /** Mensagem simples de erro. */
    public List<LayoutBlock> formatError() {
        return List.of(
            section(s -> s.text(markdownText(
                ":warning: Ocorreu um erro ao processar sua pergunta. Tente novamente ou contate o suporte."
            )))
        );
    }

    /** Mensagem de "digitando…" enquanto processa. */
    public List<LayoutBlock> formatTyping() {
        return List.of(
            section(s -> s.text(markdownText("_Consultando base de dados..._")))
        );
    }
}
