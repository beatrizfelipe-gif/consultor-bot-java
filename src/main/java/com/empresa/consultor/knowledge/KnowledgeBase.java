package com.empresa.consultor.knowledge;

import org.springframework.stereotype.Repository;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Base de conhecimento mockada.
 *
 * COMO INTEGRAR SUA BASE REAL:
 *   Substitua o método searchDocs() por chamadas ao seu sistema:
 *   - Notion API      → buscar páginas por full-text
 *   - Confluence API  → buscar por CQL query
 *   - Banco vetorial  → embedding + cosine similarity
 *   - Simples SQL     → LIKE '%query%' em tabela de documentos
 *
 *   A assinatura do método não muda — o resto do agente continua igual.
 */
@Repository
public class KnowledgeBase {

    private static final int MAX_RESULTS = 3;

    private final Map<Department, List<KnowledgeDoc>> docs = new EnumMap<>(Department.class);

    public KnowledgeBase() {
        docs.put(Department.ITOPS, List.of(
            new KnowledgeDoc("Acesso VPN",
                "Para acessar a VPN, instale o GlobalProtect e use suas credenciais de rede. " +
                "Em caso de erro de autenticação, resetar a senha no portal self-service: vpn.empresa.com. " +
                "Suporte: #ti-suporte."),
            new KnowledgeDoc("Abertura de chamado",
                "Chamados de TI devem ser abertos via JIRA Service Desk em helpdesk.empresa.com. " +
                "SLA: P1 (produção parada) = 1h, P2 (impacto parcial) = 4h, P3 (dúvidas/ajustes) = 2 dias úteis."),
            new KnowledgeDoc("Senha expirada",
                "Senhas expiram a cada 90 dias. Para resetar: acesse portal.empresa.com/resetar-senha " +
                "ou ligue para o ramal 1234. Fora do horário comercial: plantão 0800-xxx-xxxx."),
            new KnowledgeDoc("Novo equipamento",
                "Solicitações de equipamento devem ser aprovadas pelo gestor e enviadas via formulário " +
                "em ti.empresa.com/equipamentos com 10 dias úteis de antecedência.")
        ));

        docs.put(Department.DP, List.of(
            new KnowledgeDoc("Férias",
                "Férias devem ser solicitadas com 30 dias de antecedência pelo sistema RH em rh.empresa.com. " +
                "Colaboradores adquirem direito após 12 meses. Período máximo: 30 dias corridos. " +
                "Férias fracionadas: até 3 períodos, sendo um mínimo de 14 dias."),
            new KnowledgeDoc("Vale Refeição e Transporte",
                "VR: R$ 35/dia útil trabalhado, crédito até o 5º dia útil. " +
                "VT: desconto de 6% sobre salário base, crédito automático. " +
                "Alterações: formulário RH até dia 20 do mês anterior."),
            new KnowledgeDoc("Ponto e banco de horas",
                "Registro de ponto via app Ponto Mais. Horas extras creditadas automaticamente. " +
                "Limite: 40h acumuladas. Acima disso, gestor deve aprovar pagamento em folha " +
                "ou compensação em até 30 dias."),
            new KnowledgeDoc("Plano de saúde",
                "Operadora: Bradesco Saúde, plano Executivo. Dependentes incluídos em até 30 dias " +
                "após contratação ou em eventos cobertos (casamento, nascimento). " +
                "Dúvidas: dp@empresa.com ou ramal 2000.")
        ));

        docs.put(Department.JURIDICO, List.of(
            new KnowledgeDoc("Assinatura de contratos",
                "Contratos acima de R$ 50.000 exigem aprovação jurídica antes da assinatura. " +
                "Envie o draft para juridico@empresa.com com 5 dias úteis de antecedência. " +
                "NDAs padrão: use o modelo em confluence/juridico/nda-padrao."),
            new KnowledgeDoc("LGPD — compartilhamento de dados",
                "Dados pessoais de clientes e colaboradores não podem ser compartilhados com terceiros " +
                "sem base legal documentada (consentimento, legítimo interesse ou obrigação legal). " +
                "Dúvidas: dpo@empresa.com."),
            new KnowledgeDoc("Compliance",
                "Toda proposta comercial com governo requer análise de compliance prévia — prazo: " +
                "10 dias úteis. Canal: compliance@empresa.com. Política: confluence/juridico/compliance."),
            new KnowledgeDoc("Rescisão contratual",
                "Pedidos de rescisão de fornecedores devem ser formalizados por escrito com 30 dias " +
                "de antecedência (salvo cláusula específica). Envie para juridico@empresa.com " +
                "com o contrato original e motivo.")
        ));
    }

    /**
     * Busca documentos relevantes para a query no departamento indicado.
     * Substitua o corpo deste método pela integração com seu sistema real.
     */
    public List<KnowledgeDoc> searchDocs(Department department, String query) {
        return docs.getOrDefault(department, List.of())
                   .stream()
                   .filter(doc -> doc.matches(query))
                   .limit(MAX_RESULTS)
                   .toList();
    }
}
