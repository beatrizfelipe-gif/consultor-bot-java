# Consultor IA Bot — Java / Spring Boot

Agente de IA para Slack que responde perguntas de colaboradores sobre **ITOps**, **DP** e **Jurídico**, consultando automaticamente a base de conhecimento correta.

## Estrutura do projeto

```
src/main/java/com/empresa/consultor/
├── ConsultorBotApplication.java   ← Main Spring Boot
├── agent/
│   ├── AnthropicClient.java       ← HTTP client para a API do Claude
│   ├── ConsultorAgent.java        ← Lógica principal: classifica → busca → responde
│   └── AgentResult.java           ← DTO de resultado
├── knowledge/
│   ├── Department.java            ← Enum dos departamentos
│   ├── KnowledgeDoc.java          ← Modelo de documento
│   └── KnowledgeBase.java         ← Base mockada (substitua pelo seu sistema)
├── slack/
│   ├── SlackEventHandler.java     ← Handlers de menção e DM
│   └── SlackMessageFormatter.java ← Formatação de blocos do Slack
└── config/
    └── SlackConfig.java           ← Configuração do Bolt + Socket Mode
```

## Pré-requisitos

- Java 17+
- Maven 3.8+
- Conta Anthropic com API Key
- App criado em api.slack.com/apps

## Configuração do app no Slack

1. Acesse **api.slack.com/apps** → Create New App → From scratch
2. Em **Socket Mode**: ative e gere um App-Level Token com escopo `connections:write`
3. Em **Event Subscriptions** → Subscribe to bot events: `app_mention`, `message.im`
4. Em **OAuth & Permissions** → Bot Token Scopes: `app_mentions:read`, `chat:write`, `im:history`, `im:read`
5. Instale o app no workspace e copie o Bot Token

## Rodando localmente

```bash
# 1. Clone e entre no diretório
cd consultor-bot-java

# 2. Configure as variáveis de ambiente
cp .env.example .env
# edite o .env com suas chaves

# 3. Exporte as variáveis (Linux/Mac)
export $(cat .env | grep -v '#' | xargs)

# 4. Compile e rode
mvn spring-boot:run
```

## Integrando sua base de dados real

Edite apenas o método `searchDocs()` em `KnowledgeBase.java`:

```java
// Exemplo com Notion API
public List<KnowledgeDoc> searchDocs(Department department, String query) {
    String databaseId = notionDatabases.get(department);
    return notionClient.search(databaseId, query)
                       .stream()
                       .map(page -> new KnowledgeDoc(page.getTitle(), page.getContent()))
                       .limit(3)
                       .toList();
}

// Exemplo com banco vetorial (ex: Pinecone, Weaviate)
public List<KnowledgeDoc> searchDocs(Department department, String query) {
    float[] embedding = embeddingClient.embed(query);
    return vectorStore.query(embedding, department.name(), 3)
                      .stream()
                      .map(r -> new KnowledgeDoc(r.getTitle(), r.getContent()))
                      .toList();
}
```

O restante do agente (`ConsultorAgent`, `SlackEventHandler`, etc.) **não muda**.

## Permissões necessárias no Slack

| Escopo             | Para quê                        |
|--------------------|---------------------------------|
| `app_mentions:read`| Detectar menções ao bot         |
| `chat:write`       | Enviar mensagens nos canais     |
| `im:history`       | Ler mensagens diretas (DM)      |
| `im:read`          | Listar DMs                      |
| `connections:write`| Socket Mode (App-Level Token)   |
