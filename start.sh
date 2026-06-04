#!/bin/bash
set -e

echo ""
echo "╔══════════════════════════════════════════╗"
echo "║       Consultor IA Bot — Setup           ║"
echo "╚══════════════════════════════════════════╝"
echo ""

# ── Verificar Java ────────────────────────────────────────────
if ! command -v java &> /dev/null; then
  echo "❌ Java não encontrado. Instale o Java 17+ em: https://adoptium.net"
  exit 1
fi

JAVA_VER=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VER" -lt 17 ]; then
  echo "❌ Java $JAVA_VER encontrado. Precisa de Java 17+. Baixe em: https://adoptium.net"
  exit 1
fi
echo "✅ Java $JAVA_VER detectado"

# ── Verificar Maven ───────────────────────────────────────────
if ! command -v mvn &> /dev/null; then
  echo "❌ Maven não encontrado. Instale em: https://maven.apache.org/download.cgi"
  echo "   Ou via Homebrew: brew install maven"
  exit 1
fi
echo "✅ Maven detectado"

# ── Verificar variáveis de ambiente ──────────────────────────
echo ""
echo "🔍 Verificando variáveis de ambiente..."

MISSING=0
check_var() {
  if [ -z "${!1}" ]; then
    echo "   ❌ $1 não definida"
    MISSING=1
  else
    echo "   ✅ $1 configurada"
  fi
}

check_var ANTHROPIC_API_KEY
check_var SLACK_BOT_TOKEN
check_var SLACK_SIGNING_SECRET
check_var SLACK_APP_TOKEN

if [ "$MISSING" -eq 1 ]; then
  echo ""
  echo "⚠️  Configure as variáveis faltando antes de continuar."
  echo ""
  echo "   Execute no terminal (substituindo pelos seus valores):"
  echo ""
  echo "   export ANTHROPIC_API_KEY=sk-ant-..."
  echo "   export SLACK_BOT_TOKEN=xoxb-..."
  echo "   export SLACK_SIGNING_SECRET=..."
  echo "   export SLACK_APP_TOKEN=xapp-..."
  echo ""
  echo "   Depois rode este script novamente: bash start.sh"
  exit 1
fi

# ── Clonar repositório se necessário ─────────────────────────
if [ ! -d "consultor-bot-java" ]; then
  echo ""
  echo "📥 Clonando repositório..."
  git clone https://github.com/beatrizfelipe-gif/consultor-bot-java.git
fi

cd consultor-bot-java

# ── Compilar ──────────────────────────────────────────────────
echo ""
echo "🔨 Compilando projeto (primeira vez pode demorar ~2 min)..."
mvn package -q -DskipTests

echo ""
echo "✅ Compilação concluída!"

# ── Iniciar o bot ─────────────────────────────────────────────
echo ""
echo "🚀 Iniciando o Consultor IA Bot..."
echo "   Aguarde a mensagem: 'Bolt app is running!'"
echo "   Para parar: Ctrl+C"
echo ""

mvn spring-boot:run
