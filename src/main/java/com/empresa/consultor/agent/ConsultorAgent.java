package com.empresa.consultor.agent;

import com.empresa.consultor.knowledge.Department;
import com.empresa.consultor.knowledge.KnowledgeBase;
import com.empresa.consultor.knowledge.KnowledgeDoc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ConsultorAgent {

    private static final Logger log = LoggerFactory.getLogger(ConsultorAgent.class);

    private final AnthropicClient anthropic;
    private final KnowledgeBase knowledgeBase;

    public ConsultorAgent(AnthropicClient anthropic, KnowledgeBase knowledgeBase) {
        this.anthropic     = anthropic;
        this.knowledgeBase = knowledgeBase;
    }

    /**
     * Processa a pergunta do colaborador em 3 etapas:
     *   1. Classifica o departamento
     *   2. Busca documentos relevantes na base
     *   3. Gera a resposta contextualizada
     */
    public AgentResult process(String userQuestion) throws IOException {
        // ── Etapa 1: Classificar departamento ─────────────────────────────
        String classifySystem = """
            Classifique a pergunta em um dos departamentos: itops, dp, juridico.
            Responda APENAS com uma das três palavras, sem explicação, sem pontuação.
            
            itops    → TI, tecnologia, equipamentos, acesso, sistemas, suporte técnico, senha, VPN, computador
            dp       → RH, férias, salário, benefícios, ponto, horas, plano de saúde, vale, contratação, demissão
            juridico → contrato, LGPD, dados pessoais, compliance, rescisão, assinatura, lei, parceria, governo
            """;

        String deptRaw = anthropic.chat(classifySystem, userQuestion);
        Department department = Department.fromString(deptRaw);
        log.info("Pergunta classificada como: {} (raw='{}')", department, deptRaw.trim());

        // ── Etapa 2: Buscar contexto na base de conhecimento ─────────────
        List<KnowledgeDoc> relevantDocs = knowledgeBase.searchDocs(department, userQuestion);
        log.info("Documentos encontrados: {}", relevantDocs.size());

        String context = relevantDocs.isEmpty()
            ? "Nenhum documento específico encontrado para esta consulta."
            : relevantDocs.stream()
                          .map(KnowledgeDoc::toContext)
                          .collect(Collectors.joining("\n\n"));

        // ── Etapa 3: Gerar resposta com contexto ──────────────────────────
        String answerSystem = buildAnswerSystem(department);
        String userContent  = buildUserContent(department, context, userQuestion);
        String answer       = anthropic.chat(answerSystem, userContent);

        return new AgentResult(department, answer, relevantDocs.size());
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private String buildAnswerSystem(Department dept) {
        return """
            Você é o consultor virtual de %s da empresa.
            
            Regras:
            - Responda sempre em português, de forma clara e direta
            - Use apenas as informações da base de dados fornecida no contexto
            - Se a informação não estiver na base, diga claramente: "Não tenho essa informação na minha base. Recomendo entrar em contato com a equipe de %s diretamente."
            - Nunca invente informações ou políticas
            - Seja objetivo: no máximo 3-4 parágrafos
            - No final, indique o canal de suporte do departamento quando disponível
            - Formate para Slack: use *negrito* e listas com • quando ajudar
            """.formatted(dept.getDisplayName(), dept.getDisplayName());
    }

    private String buildUserContent(Department dept, String context, String question) {
        return """
            Contexto da base de dados %s:
            
            %s
            
            ---
            Pergunta do colaborador: %s
            """.formatted(dept.getDisplayName(), context, question);
    }
}
