# Backup do banco voce_aluga (RNF05).
# Uso: .\database\backup.ps1 [pasta-de-destino]
# Gera um arquivo voce_aluga_AAAAMMDD_HHMMSS.sql com mysqldump, a partir do contêiner do docker-compose.
# As credenciais vêm das variáveis do próprio contêiner, não ficam neste script.
# Para agendar, use o Agendador de Tarefas do Windows chamando este script (por exemplo, diariamente).
# Para restaurar: Get-Content arquivo.sql -Raw | docker exec -i voce-aluga-mysql sh -c 'mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" voce_aluga'

param([string]$Destino = ".\backups")

$ErrorActionPreference = "Stop"
New-Item -ItemType Directory -Force -Path $Destino | Out-Null
$arquivo = Join-Path $Destino ("voce_aluga_{0}.sql" -f (Get-Date -Format "yyyyMMdd_HHmmss"))

docker exec voce-aluga-mysql sh -c 'mysqldump -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" --single-transaction --routines --triggers voce_aluga' |
    Out-File -Encoding utf8 -FilePath $arquivo
if ($LASTEXITCODE -ne 0) { throw "Falha ao gerar o backup." }
Write-Host "Backup gerado em $arquivo"
