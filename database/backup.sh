#!/bin/sh
# Backup do banco voce_aluga (RNF05).
# Uso: ./database/backup.sh [pasta-de-destino]
# Gera voce_aluga_AAAAMMDD_HHMMSS.sql com mysqldump, a partir do contêiner do docker-compose.
# As credenciais vêm das variáveis do próprio contêiner, não ficam neste script.
# Para agendar, use o cron (por exemplo, diariamente às 2h: 0 2 * * * /caminho/database/backup.sh).
# Para restaurar: docker exec -i voce-aluga-mysql sh -c 'mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" voce_aluga' < arquivo.sql

set -e
DESTINO="${1:-./backups}"
mkdir -p "$DESTINO"
ARQUIVO="$DESTINO/voce_aluga_$(date +%Y%m%d_%H%M%S).sql"
docker exec voce-aluga-mysql sh -c 'mysqldump -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" --single-transaction --routines --triggers voce_aluga' > "$ARQUIVO"
echo "Backup gerado em $ARQUIVO"
