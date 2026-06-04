# Consultor IA Bot — Setup para Windows
# Execute no PowerShell como administrador

Write-Host ""
Write-Host "╔══════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║       Consultor IA Bot — Setup           ║" -ForegroundColor Cyan
Write-Host "╚══════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""

# ── Verificar Java ────────────────────────────────────────────
try {
    $javaVer = (java -version 2>&1)[0] -replace '.*version "(\d+).*', '$1'
    if ([int]$javaVer -lt 17) {
        Write-Host "❌ Java $javaVer encontrado. Precisa de Java 17+." -ForegroundColor Red
        Write-Host "   Baixe em: https://adoptium.net" -ForegroundColor Yellow
        exit 1
    }
    Write-Host "✅ Java $javaVer detectado" -ForegroundColor Green
} catch {
    Write-Host "❌ Java não encontrado. Instale em: https://adoptium.net" -ForegroundColor Red
    exit 1
}

# ── Verificar Maven ───────────────────────────────────────────
try {
    mvn -version | Out-Null
    Write-Host "✅ Maven detectado" -ForegroundColor Green
} catch {
    Write-Host "❌ Maven não encontrado." -ForegroundColor Red
    Write-Host "   Baixe em: https://maven.apache.org/download.cgi" -ForegroundColor Yellow
    exit 1
}

# ── Verificar variáveis de ambiente ──────────────────────────
Write-Host ""
Write-Host "🔍 Verificando variáveis de ambiente..."

$vars = @("ANTHROPIC_API_KEY", "SLACK_BOT_TOKEN", "SLACK_SIGNING_SECRET", "SLACK_APP_TOKEN")
$missing = $false

foreach ($var in $vars) {
    if ([string]::IsNullOrEmpty([System.Environment]::GetEnvironmentVariable($var))) {
        Write-Host "   ❌ $var não definida" -ForegroundColor Red
        $missing = $true
    } else {
        Write-Host "   ✅ $var configurada" -ForegroundColor Green
    }
}

if ($missing) {
    Write-Host ""
    Write-Host "⚠️  Configure as variáveis faltando:" -ForegroundColor Yellow
    Write-Host ""
    Write-Host '   $env:ANTHROPIC_API_KEY    = "sk-ant-..."'
    Write-Host '   $env:SLACK_BOT_TOKEN      = "xoxb-..."'
    Write-Host '   $env:SLACK_SIGNING_SECRET = "..."'
    Write-Host '   $env:SLACK_APP_TOKEN      = "xapp-..."'
    Write-Host ""
    Write-Host "   Depois rode: .\start.ps1" -ForegroundColor Yellow
    exit 1
}

# ── Clonar repositório se necessário ─────────────────────────
if (-not (Test-Path "consultor-bot-java")) {
    Write-Host ""
    Write-Host "📥 Clonando repositório..."
    git clone https://github.com/beatrizfelipe-gif/consultor-bot-java.git
}

Set-Location consultor-bot-java

# ── Compilar ──────────────────────────────────────────────────
Write-Host ""
Write-Host "🔨 Compilando projeto (primeira vez pode demorar ~2 min)..."
mvn package -q -DskipTests

Write-Host ""
Write-Host "✅ Compilação concluída!" -ForegroundColor Green

# ── Iniciar o bot ─────────────────────────────────────────────
Write-Host ""
Write-Host "🚀 Iniciando o Consultor IA Bot..." -ForegroundColor Cyan
Write-Host "   Aguarde: 'Bolt app is running!'"
Write-Host "   Para parar: Ctrl+C"
Write-Host ""

mvn spring-boot:run
