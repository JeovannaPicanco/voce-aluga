# Ajustes pendentes na documentação — Você Aluga

Lista de divergências e lacunas encontradas entre a documentação (`Documentacao AMS-1.pdf`),
o dicionário de dados (`voce_aluga_dicionario_dados.pdf`), o MER e os diagramas de atividades
(`diagrama-de-atividades/*.puml`), e das decisões tomadas durante a implementação.
Cada item deve ser refletido no documento final antes da entrega.

Legenda de status: `[ ]` pendente no doc · `[x]` já ajustado no doc

---

## 1. Ajustes ao modelo de dados (schema diferente do dicionário)

Colunas e tabelas adicionadas no `database/schema.sql` que **não existem** no dicionário/MER atuais
(marcadas com `[AJUSTE]` no próprio script). Atualizar: dicionário de dados, MER (5.1) e modelo lógico (5.2).

- [ ] **`grupo_carro.tarifa_diaria DECIMAL(10,2)` e `grupo_carro.tarifa_hora DECIMAL(10,2)`**
  Nenhuma tabela guarda tarifa; sem isso não há como calcular diária, multa por atraso
  (RN12/RF22), recálculo por devolução antecipada (RN37/RF47) nem valor total (RF33).
- [ ] **`funcionario.login VARCHAR(60) UNIQUE` e `funcionario.senha_hash VARCHAR(100)`**
  Necessário para autenticação (RNF01) e controle de permissões por perfil (RNF02).
- [ ] **`cliente.telefone VARCHAR(20)`**
  RN38/RF48 (extensão por telefone) e RN39/RF49 (contatar o cliente em atraso) pressupõem telefone.
- [ ] **Tabela `parametro_sistema (chave, valor, descricao)`**
  Guarda valores de regra que não têm lugar no modelo: taxa de retorno fora de ponto (RN28),
  alíquota de imposto, tolerância de não comparecimento (90 min, RF39), limite de atraso
  por hora (6 h, RN12), antecedência para locação gratuita (14 dias, RN22), validade de
  pontos (3 anos, RN24), valor de resgate do ponto, percentual de reserva para locação imediata
  (10%, RN03), idade mínima e tempo de habilitação (RN17), dias de atraso para acionamento (RN40),
  intervalo e tolerância de revisão (RN29/RN30), critérios de venda (RN32), margem de cota (RN33)
  e horas de preparo de carro de outra filial (RN08).
- [ ] **Tabela `seguro_motorista`** (apólice do motorista: seguradora, número, países cobertos, validade)
  RNF10 e o diagrama 05 exigem verificar apólice compatível; o dicionário não tem onde guardar.
- [ ] **Tabela `auditoria`** (funcionário, operação, tabela, linha, detalhe, data/hora)
  RNF04 exige registro de operações relevantes; também atende RNF13 (rastreabilidade da aprovação de reserva).
- [ ] **Enum `ocorrencia_cliente.tipo` ganha `NAO_COMPARECIMENTO`, `NOTIFICACAO_ATRASO` e `ACIONAMENTO_SEGURADORA_POLICIA`**
  RF19, RF49 e RF50 pedem registrar não comparecimento, contato com o cliente e acionamentos;
  o dicionário só tem `ACIDENTE`, `PAGAMENTO`, `OUTRA`.
- [ ] **Nome da tabela associativa de solicitação × transferência**: o dicionário a chama de
  "Solicitacao Transferencia" e o MER de `atendimento_solicitacao_carro`. O script usa o nome do MER.

## 2. Regras de negócio decididas na implementação (não explícitas no doc)

Acrescentar na seção 2.2.1 (Regras de Negócio) ou como observação nas RNs citadas.

### Cobrança
- [ ] **Filial de devolução (RN28, RN35):** o cliente escolhe onde devolver o carro somente na devolução; a reserva e a
  locação imediata não pedem filial de devolução. A filial real é registrada no recebimento
  (`locacao.filial_devolucao_real_id`). A coluna `filial_devolucao_prevista_id` recebe a filial de retirada, e a
  taxa de retorno fora de ponto é cobrada quando o carro volta a uma filial **diferente da de retirada**.
- [ ] **Diárias:** fração de dia conta como dia inteiro — `diarias = ceil(horas / 24)`, mínimo 1.
- [ ] **Tarifa em downgrade (RN06):** cobra-se a tarifa do **grupo inferior** efetivamente entregue.
  (Upgrade mantém a tarifa do grupo reservado — RN05.) Carro de concorrente é cobrado pelo grupo reservado.
- [ ] **Devolução antecipada (RN37):** recalcula pelos dias efetivamente usados com a mesma tarifa diária.
- [ ] **Atraso (RN12):** até 6 h cobra-se por hora iniciada; acima disso, um dia inteiro por dia iniciado de atraso.
- [ ] **Imposto:** alíquota única configurável, aplicada sobre diárias, atraso, taxa fora de ponto e
  combustível. O valor de **dano não entra na base do imposto** (é ressarcimento).
- [ ] **Dano (RN36):** a cobrança aprovada no cartão garantidor já é registrada como pagamento confirmado
  nesse cartão, para o cliente não pagar o dano duas vezes. É uma exceção à RN34, que vale para o pagamento final.
- [ ] **Encerramento (RF34):** a devolução gera a nota fiscal, mas a locação só fica ENCERRADA quando o saldo é
  quitado; nesse momento a pré-autorização do cartão garantidor é liberada.

### Reservas e alocação
- [ ] **Ciclo da reserva (RF12):** criada `PENDENTE` → aprovada `CONFIRMADA` ou rejeitada `CANCELADA`
  (motivo obrigatório, gravado na auditoria) → alocação diária `ALOCADA` → retirada `ATENDIDA` ou `NAO_COMPARECEU`.
  Aprovar/rejeitar pode ser feito pelo agente de locação.
- [ ] **Capacidade da filial (RF38):** cota do grupo na filial menos reservas e locações que ocupam o dia;
  sem cota cadastrada a capacidade é zero. Verificada no dia da retirada, como no diagrama 02.
- [ ] **Parcela de locação imediata (RN03):** `min(ceil(10% da cota), carros livres do grupo)`. A alocação
  normal, o upgrade e o downgrade não consomem essa parcela; usá-la é uma exceção (tipo `EXCECAO`).
- [ ] **Prioridade (RN04/RF29):** a rotina de alocação atende primeiro os clientes fidelizados, depois por horário.
- [ ] **Carro de outra filial (RN08):** exige antecedência mínima configurável para preparo; a propriedade e
  a presença passam à filial de retirada quando a rotina aloca (não há estado de "transferência acertada").
- [ ] **Carro perto da revisão (RN07/RN30):** a revisão agendada é adiada para depois da devolução prevista.
- [ ] **Adiamento da retirada (regra extrema):** altera `reserva.retirada_prevista`; o valor anterior fica na auditoria.

### Entrega e não comparecimento
- [ ] **Idade (RN17):** exige anos completos **maiores** que 25 (ou seja, 26 ou mais).
- [ ] **Seguro "quando aplicável" (RNF10):** tratado como sempre exigido: todo motorista autorizado precisa de
  apólice válida que cubra o país da filial de retirada.
- [ ] **Pré-autorização negada:** a tentativa é registrada como `NEGADA` e o agente pode informar outro cartão.
  Se a entrega for bloqueada depois da pré-autorização (motorista inapto ou vistoria reprovada), o crédito é liberado.
- [ ] **Não comparecimento com garantia (RF40):** a diária cobrada não gera nota fiscal, porque
  `nota_fiscal.locacao_id` é obrigatório e não há locação; a cobrança fica registrada na auditoria.

### Extensão e atraso
- [ ] **Extensão (RN38):** decidida no momento do pedido (aprovada ou recusada); é recusada se houver
  manutenção ou outra reserva alocada ao carro antes da nova data. A pré-autorização não é refeita com o novo valor.
- [ ] **Notificação de atraso (RN39):** no máximo uma por dia, após o fim do dia previsto.
  **Acionamento (RN40):** registrado uma única vez por locação.

### Manutenção e frota
- [ ] **Referência da revisão (RN29):** última revisão concluída; sem ela, a data de compra e km 0.
- [ ] **"Falta de carros" (RN30)** não está definida: adotado "nenhum carro livre do grupo na filial hoje,
  ou menos livres que a cota". A tolerância de 10% foi aplicada a tempo **e** quilometragem.
- [ ] **Revisão automática:** agendada para o próximo dia útil, das 8h às 17h, na primeira estação que atende a filial.
- [ ] **Transferência entre filiais (RN13):** registrada como imediata; o estado `EM_TRANSFERENCIA` não é usado.
- [ ] **Cota (RN33):** estoque = carros próprios não vendidos cuja proprietária é a filial.

### Fidelidade
- [ ] **Locação paga:** encerrada e com saldo quitado. Pontos ganhos = valor das diárias pago em dinheiro/cartão
  × `pontos_por_real`. Os pontos das 4 locações de qualificação são lançados na inscrição.
- [ ] **Saldo e validade (RN24):** consumo FIFO dos lotes; lotes vencidos são baixados pela rotina de expiração.

### Perfis
- [ ] **Exclusivo do gerente (RNF02):** lista negra, frota (transferência, compra, venda, disponibilidade, solicitação),
  cadastros de apoio, rotinas, adiamento de retirada, carro de concorrente e acionamento de seguradora/polícia.

## 3. Inconsistências entre documento, dicionário e diagramas

- [ ] **Diagramas de atividades faltando no PDF:** o PDF (seção 4.4) mostra 6 diagramas, mas existem 16 em
  `diagrama-de-atividades/`. Faltam: 06 Desistência/Não comparecimento, 08 Atraso e extensão,
  09 Agendamento de manutenção, 10 Manutenção periódica, 11 Transferência entre filiais,
  12 Compra, 13 Venda, 14 Cota de frota, 15 Fidelidade (entrada/acúmulo), 16 Fidelidade (uso).
- [ ] **Seção 5.2 "Modelo Lógico"** contém um diagrama em notação de Peter Chen, que é modelo
  **conceitual**. O modelo lógico é o de tabelas/colunas/FKs (o que está em 5.1). Revisar títulos:
  5.1 Conceitual (Chen) · 5.2 Lógico (tabelas e relacionamentos) · 5.3 Físico (`database/schema.sql`).
- [ ] **Estados da reserva:** RF12 fala em reserva "aprovada ou rejeitada", mas o enum de `reserva.status`
  é `PENDENTE, CONFIRMADA, ALOCADA, ATENDIDA, CANCELADA, NAO_COMPARECEU` (ver ciclo na seção 2).
- [ ] **RN28 fala em "filial combinada na locação"**, mas o cliente não combina a filial de devolução antecipadamente
  (ver seção 2): ajustar o texto da RN28, do RF45 e do caso de uso 3.6 para "filial diferente da retirada".
- [ ] **Estados da locação:** RF18 diz "a locação passa ao estado **ativa**"; o enum usa `EM_ANDAMENTO`.
- [ ] **Estados do carro:** RF02 diz "veículo passa para o estado **alugado**"; o enum usa `LOCADO`.
- [ ] **Ator da alocação diária:** RF03 diz "Agente de alocação", o caso de uso 3.3 diz "Atores: Nenhum"
  e o diagrama 03 usa "Sistema" + "Gerente da filial". No sistema, o gerente dispara a rotina pela tela Rotinas.
- [ ] **Rotinas periódicas:** os diagramas 03, 06, 08, 10 e 15 descrevem verificações automáticas; no sistema
  elas são disparadas pelo gerente na tela **Rotinas** (sem agendador).
- [ ] **Diagrama 11 – "transferência futura":** o schema não tem transferência agendada, então essa
  verificação não se aplica.
- [ ] **Lacunas sem regra definida:** cancelamento de locação imediata não retirada; estorno de pontos de
  reserva gratuita cancelada ou não comparecida; regras dos estados `SUSPENSO`/`ENCERRADO` do programa de fidelidade.
- [ ] **Diagramas de Classes, Sequência e Casos de Uso** (4.1–4.3) não refletem o modelo de dados nem a
  arquitetura MVC implementada; refazer a partir do código.

## 4. Seções novas a incluir no documento

- [ ] **Arquitetura MVC** (item 2b): `docs/arquitetura/mvc.puml`/`.png` e `mvc-sequencia.puml`/`.png`.
  Explicar que segue a variante de MVC para interfaces gráficas da aula: Model com regras e persistência
  (DAO, Factory, TransferObject), um Controller por View e notificação do Model às Views pelo padrão Observer.
- [ ] **Diagrama de pacotes** (item 2c): `docs/arquitetura/pacotes.puml`/`.png`.
  Pacotes em inglês (`model`, `view`, `controller`, `entity`, `dao`, `factory`, `observer`) e classes em
  português, alinhadas ao dicionário de dados.
- [ ] **Banco de dados** (itens 3a/3b): `database/schema.sql` (modelo físico) e `database/seed.sql` (dados de exemplo).
- [ ] **Plano de testes** (item 5a): `docs/testes/PLANO_DE_TESTES.md`.
- [ ] **Resultados dos testes** (item 5c): `docs/testes/RESULTADOS_DOS_TESTES.md`.
