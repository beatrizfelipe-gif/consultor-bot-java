package com.empresa.consultor.agent;

import com.empresa.consultor.knowledge.Department;
import com.empresa.consultor.knowledge.KnowledgeBase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultorAgentTest {

    @Mock
    AnthropicClient anthropic;

    @InjectMocks
    ConsultorAgent agent;

    KnowledgeBase knowledgeBase = new KnowledgeBase();

    @Test
    void deveClassificarPerguntaDeVpnComoItops() throws IOException {
        when(anthropic.chat(contains("itops"), anyString())).thenReturn("itops");
        when(anthropic.chat(contains("consultor virtual"), anyString()))
            .thenReturn("Para acessar a VPN, instale o GlobalProtect...");

        ConsultorAgent agentReal = new ConsultorAgent(anthropic, knowledgeBase);
        AgentResult result = agentReal.process("Como acesso a VPN?");

        assertEquals(Department.ITOPS, result.department());
        assertTrue(result.sourcesFound() > 0);
        assertFalse(result.answer().isBlank());
    }

    @Test
    void deveClassificarPerguntaDeFeriasComoDP() throws IOException {
        when(anthropic.chat(contains("itops"), anyString())).thenReturn("dp");
        when(anthropic.chat(contains("consultor virtual"), anyString()))
            .thenReturn("Férias devem ser solicitadas com 30 dias...");

        ConsultorAgent agentReal = new ConsultorAgent(anthropic, knowledgeBase);
        AgentResult result = agentReal.process("Quantos dias de férias tenho direito?");

        assertEquals(Department.DP, result.department());
    }

    @Test
    void deveClassificarPerguntaDeContratoComoJuridico() throws IOException {
        when(anthropic.chat(contains("itops"), anyString())).thenReturn("juridico");
        when(anthropic.chat(contains("consultor virtual"), anyString()))
            .thenReturn("Contratos acima de R$ 50.000 exigem aprovação...");

        ConsultorAgent agentReal = new ConsultorAgent(anthropic, knowledgeBase);
        AgentResult result = agentReal.process("Preciso de aprovação para assinar contrato?");

        assertEquals(Department.JURIDICO, result.department());
    }
}
