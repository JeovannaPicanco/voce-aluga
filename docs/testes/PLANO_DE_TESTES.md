# Plano de Testes — Você Aluga

## 1. Objetivo
Verificar se as regras de negócio do sistema Você Aluga se comportam como especificado nas
regras de negócio (RN), requisitos funcionais (RF) e não funcionais (RNF) da documentação e nos
16 diagramas de atividades (`diagrama-de-atividades/`).

## 2. Escopo
**Incluído**
- Testes unitários de todas as classes `*Model` do pacote `br.cefet.vocealuga.model`, onde ficam
  as regras de negócio da arquitetura MVC adotada.
- Um teste de integração de ponta a ponta (roteiro da seção 7), executado contra o MySQL real,
  que percorre os fluxos principais e carrega todas as visões JavaFX.

**Não incluído**
- Testes automatizados de controladores e visões (são cobertos pelo roteiro de integração).
- Testes de desempenho, carga e segurança.
- Integrações reais com operadora de cartão, seguradora e polícia (fora do escopo — RI03 e RI04);
  a operadora é substituída por uma implementação simulada.

## 3. Estratégia
- **Nível:** unitário, no Model. Cada caso exercita um método público de um `*Model`.
- **Isolamento:** os DAOs são substituídos por *mocks* (Mockito) por meio de uma `DAOFactory`
  simulada (`Cenario.java`). Assim as regras são verificadas sem banco de dados e sem interface.
- **Tempo controlado:** o relógio é fixo em 10/03/2025 10:00 (`Clock.fixed`), o que torna
  determinísticas as regras que dependem de data e hora (tolerância de 90 minutos, atraso de até
  6 horas, 3 dias de atraso, 14 dias de antecedência, validade de 3 anos, revisão a cada 3 meses).
- **Parâmetros:** os valores de regra (taxas, limites, percentuais) são os mesmos do `seed.sql`.
- **Técnicas de projeto dos casos:**
  - *Caminhos dos diagramas de atividades:* um caso para o fluxo principal e um para cada
    losango (decisão) que leva a um fluxo alternativo.
  - *Particionamento de equivalência e valores-limite:* por exemplo, idade 25 × 26 anos,
    atraso de 6 h × 7 h, 89 × 91 minutos, km de retorno menor que a de saída.
  - *Regras de perfil:* operações de gerente executadas por agente devem ser recusadas (RNF02).
- **Critério de aprovação de um caso:** o resultado e os efeitos verificados (gravações nos DAOs,
  estados, exceções e mensagens) correspondem ao esperado.

## 4. Ambiente
| Item | Versão |
|---|---|
| JDK | 21 |
| Maven | 3.8+ |
| JUnit | 5.11 |
| Mockito | 5.14 |
| JaCoCo | 0.8.12 |
| MySQL (integração) | 8.0 em Docker (`docker compose up -d`) |

## 5. Critérios
- **Entrada:** código compilando; banco com `schema.sql` e `seed.sql` carregados (apenas para a integração).
- **Saída:** 100% dos casos unitários aprovados; roteiro de integração sem falhas; cobertura de
  linhas do pacote `model` igual ou superior a 80%.
- **Suspensão:** falha de compilação ou indisponibilidade do banco na etapa de integração.

## 6. Rastreabilidade por módulo
| Classe de teste | Model | Diagrama(s) | Requisitos | Casos |
|---|---|---|---|---|
| `ClienteModelTest` | `ClienteModel` | 01 | RF09, RF11, RF24, RF25, RF26, RF27; RN11, RN15; RNF12 | 15 |
| `AutenticacaoModelTest` | `AutenticacaoModel` | — | RNF01, RNF02 | 6 |
| `ReservaModelTest` | `ReservaModel` | 02 | RF01, RF10, RF12, RF38; RN01, RN15, RN16; RNF13 | 23 |
| `AlocacaoModelTest` | `AlocacaoModel` | 03 | RF03, RF13–RF17, RF29; RN02–RN09, RN13, RN30 | 20 |
| `LocacaoModelTest` | `LocacaoModel` | 04 | RF02, RF30, RF31; RN02, RN15–RN17 | 14 |
| `EntregaModelTest` | `EntregaModel` | 05 | RF18, RF31, RF43, RF44; RN16, RN17, RN25–RN27; RNF09–RNF11 | 17 |
| `NaoComparecimentoModelTest` | `NaoComparecimentoModel` | 06 | RF19, RF39, RF40 | 12 |
| `DevolucaoModelTest` | `DevolucaoModel` | 07 | RF05, RF06, RF20–RF22, RF25, RF32–RF36, RF45–RF47; RN12–RN14, RN28, RN35–RN37 | 19 |
| `CalculoTarifaModelTest` | `CalculoTarifaModel` | 07 | RF22, RF33, RF47; RN05, RN06, RN12, RN28, RN37 | 9 |
| `PagamentoModelTest` | `PagamentoModel` | 07 | RF23, RF24, RF34; RN20, RN34; RI03 | 14 |
| `AtrasoExtensaoModelTest` | `AtrasoExtensaoModel` | 08 | RF48–RF50; RN38–RN40; RI04 | 14 |
| `ManutencaoModelTest` | `ManutencaoModel` | 09, 10 | RF07, RF08, RF36, RF51; RN18, RN29, RN30; RI01 | 22 |
| `FrotaModelTest` | `FrotaModel` | 11–14 | RF04, RF16, RF37, RF52–RF54; RN13, RN31–RN33 | 20 |
| `FidelidadeModelTest` | `FidelidadeModel` | 15, 16 | RF28, RF29, RF41, RF42; RN19–RN24; RNF14 | 20 |
| `CadastrosModelTest` | `CadastrosModel` | — | RNF02, RNF04; RN31 (lista autorizada) | 15 |
| **Total** | | | | **240** |

## 7. Roteiro de integração (ponta a ponta)
Executado contra o MySQL do `docker compose` com os dados de exemplo, autenticado como `gerente.centro`.

| # | Passo | Resultado esperado |
|---|---|---|
| 1 | Login com `gerente.centro` / `123456` | Sessão de gerente aberta |
| 2 | Consultar histórico do cliente 1 | 4 locações anteriores |
| 3 | Cadastrar cliente novo com CPF válido | Cliente gravado |
| 4 | Consultar capacidade da filial Rio Centro, grupo A, amanhã | Cota, ocupação e vagas exibidas |
| 5 | Registrar reserva para amanhã e aprová-la | Reserva PENDENTE → CONFIRMADA |
| 6 | Executar a alocação de carros das retiradas de amanhã | Todas as reservas alocadas, com upgrade/downgrade/exceção conforme disponibilidade |
| 7 | Entregar o carro da reserva 1 (cliente presente, vistoria ok) | Locação EM_ANDAMENTO, carro LOCADO, reserva ATENDIDA |
| 8 | Locação imediata do grupo B e entrega | Carro de menor km escolhido e liberado |
| 9 | Solicitar extensão por telefone da locação imediata | Extensão APROVADA |
| 10 | Devolver a locação 5 em outra filial, antes do prazo | Diárias recalculadas, taxa fora de ponto, transferência de propriedade, nota emitida |
| 11 | Pagar o saldo em dinheiro | Locação ENCERRADA |
| 12 | Rotina de atrasos | Locação 6 notificada e seguradora/polícia acionadas |
| 13 | Rotina de não comparecimento | Reserva 2 marcada NAO_COMPARECEU e carro liberado |
| 14 | Rotina de manutenção periódica | Revisões vencidas agendadas |
| 15 | Fidelidade: saldo da cliente 1, análise de entrada do cliente 2, expiração | Saldo exibido; cliente 2 não qualifica |
| 16 | Frota: cotas, elegíveis para venda, transferíveis | Análises exibidas |
| 17 | Abrir todas as 15 visões FXML | Todas carregam sem erro |

## 8. Casos de teste unitários

### ClienteModel — `ClienteModelTest`

| ID | Descrição |
|---|---|
| CT-CLI-01 | cadastra cliente com dados válidos e normaliza o CPF |
| CT-CLI-02 | recusa cadastro com CPF já existente (duplicidade) |
| CT-CLI-03 | recusa CPF com dígito verificador inválido |
| CT-CLI-04 | recusa cadastro sem nome |
| CT-CLI-05 | valida dígitos verificadores de CPF |
| CT-CLI-06 | agente não pode incluir cliente na lista negra |
| CT-CLI-07 | inclusão na lista negra exige histórico negativo |
| CT-CLI-08 | gerente inclui cliente com histórico negativo na lista negra |
| CT-CLI-09 | atualização recusa CPF que pertence a outro cliente |
| CT-CLI-10 | habilitação válida é registrada; duplicada ou com data futura é recusada |
| CT-CLI-11 | cartão guarda só token e final; final inválido ou vencido é recusado (RNF12) |
| CT-CLI-12 | ocorrência é registrada no histórico com data e auditoria (RF11, RF24, RF25) |
| CT-CLI-13 | histórico reúne reservas, locações, ocorrências e lista negra (RF27) |
| CT-CLI-14 | cliente já restrito não é incluído de novo na lista negra |
| CT-CLI-15 | gerente remove a restrição mantendo o registro com data de remoção |

### AutenticacaoModel — `AutenticacaoModelTest`

| ID | Descrição |
|---|---|
| CT-AUT-01 | login e senha corretos autenticam e registram o gerente na sessão |
| CT-AUT-02 | senha incorreta é recusada sem revelar qual dado está errado |
| CT-AUT-03 | login inexistente é recusado com a mesma mensagem |
| CT-AUT-04 | funcionário inativo não acessa o sistema |
| CT-AUT-05 | sair encerra a sessão |
| CT-AUT-06 | o hash usa salt aleatório e não guarda a senha em texto |

### ReservaModel — `ReservaModelTest`

| ID | Descrição |
|---|---|
| CT-RES-01 | registra reserva válida como pendente, com data de criação e auditoria |
| CT-RES-02 | rejeita pedido de cliente não cadastrado, pedindo cadastro prévio |
| CT-RES-03 | rejeita pedido de cliente na lista negra (RN15) |
| CT-RES-04 | rejeita pedido de cliente que já tem carro alugado no período (RN16) |
| CT-RES-05 | rejeita período com devolução não posterior à retirada |
| CT-RES-06 | rejeita período com retirada no passado |
| CT-RES-07 | sem grupo nem modelo informado, a reserva fica no grupo A (RN01) |
| CT-RES-08 | com modelo informado, o grupo da reserva é o do modelo |
| CT-RES-09 | rejeita modelo que não pertence ao grupo informado |
| CT-RES-10 | rejeita reserva quando a capacidade da filial no dia está esgotada (RF38) |
| CT-RES-11 | capacidade = cota menos reservas e locações que ocupam o dia (RF38) |
| CT-RES-12 | grupo sem cota cadastrada na filial tem capacidade zero |
| CT-RES-13 | cliente com outra reserva futura pode reservar outro período (RF10) |
| CT-RES-14 | aprova reserva pendente, que passa a confirmada (RF12) |
| CT-RES-15 | não aprova reserva de cliente incluído na lista negra após o pedido (RN15) |
| CT-RES-16 | não aprova reserva que não está pendente |
| CT-RES-17 | rejeição exige motivo |
| CT-RES-18 | rejeita reserva pendente e grava o motivo na auditoria (RF12, RNF13) |
| CT-RES-19 | cancelar reserva alocada cancela a alocação e devolve o carro a disponível |
| CT-RES-20 | carro alocado também a outra reserva continua reservado após o cancelamento |
| CT-RES-21 | não cancela reserva já atendida |
| CT-RES-22 | a reserva guarda a filial de retirada como referência de devolução |
| CT-RES-23 | cancelar reserva com entrega preparada cancela locação, contrato e pré-autorização |

### AlocacaoModel — `AlocacaoModelTest`

| ID | Descrição |
|---|---|
| CT-ALO-01 | aloca carro do modelo solicitado, marca reserva alocada e carro reservado |
| CT-ALO-02 | sem o modelo solicitado, aloca carro do grupo com menor quilometragem (RN02) |
| CT-ALO-03 | preserva a parcela para locação imediata e faz upgrade gratuito (RN03, RN05) |
| CT-ALO-04 | sem upgrade possível, usa carro da parcela de locação imediata como exceção |
| CT-ALO-05 | upgrade em cascata realoca outra reserva para grupo mais alto e usa o carro liberado (RF14) |
| CT-ALO-06 | sem carro do grupo nem superior, faz downgrade para grupo inferior (RN06) |
| CT-ALO-07 | usa carro de outra filial com tempo de preparo e transfere a propriedade (RN08, RN13) |
| CT-ALO-08 | não usa carro de outra filial sem o tempo mínimo de preparo (RN08) |
| CT-ALO-09 | usa carro com revisão agendada dentro da tolerância e adia a revisão (RN07, RN30) |
| CT-ALO-10 | não usa carro cuja quilometragem passaria da tolerância de revisão (RN30) |
| CT-ALO-11 | sem nenhuma opção, mantém a reserva confirmada e pede decisão do gerente |
| CT-ALO-12 | cliente fidelizado é atendido antes, mesmo com retirada mais tarde (RF29, RN04) |
| CT-ALO-13 | lista sem carro apenas as reservas confirmadas com retirada na data |
| CT-ALO-14 | gerente adia a retirada e o horário anterior fica na auditoria |
| CT-ALO-15 | agente não pode adiar retirada (RNF02) |
| CT-ALO-16 | recusa adiamento para depois da devolução ou antes da retirada atual |
| CT-ALO-17 | regras extremas só se aplicam a reserva confirmada sem carro |
| CT-ALO-18 | gerente atende reserva com carro de concorrente (RN09, RF17) |
| CT-ALO-19 | recusa carro de concorrente de grupo inferior ao reservado |
| CT-ALO-20 | recusa carro de concorrente com placa já cadastrada |

### LocacaoModel — `LocacaoModelTest`

| ID | Descrição |
|---|---|
| CT-LOC-01 | registra locação imediata programada com o carro de menor quilometragem e contrato pendente |
| CT-LOC-02 | havendo um único carro livre, seleciona esse carro |
| CT-LOC-03 | sem carro livre do grupo, informa indisponibilidade para aluguel imediato |
| CT-LOC-04 | recusa cliente não cadastrado |
| CT-LOC-05 | recusa cliente na lista negra (RN15) |
| CT-LOC-06 | recusa cliente que já está de posse de outro carro (RN16) |
| CT-LOC-07 | recusa cliente com locação programada no mesmo período (RN16) |
| CT-LOC-08 | recusa devolução prevista anterior ao momento da retirada |
| CT-LOC-09 | recusa motorista com 25 anos ou menos (RN17) |
| CT-LOC-10 | recusa motorista com habilitação vencida na data da retirada (RN17) |
| CT-LOC-11 | recusa motorista habilitado há menos de um ano (RN17) |
| CT-LOC-12 | recusa cartão garantidor que não pertence ao cliente |
| CT-LOC-13 | simulação de disponibilidade lista carros da filial do agente por quilometragem |
| CT-LOC-14 | usa a filial de devolução informada quando diferente da retirada |

### EntregaModel — `EntregaModelTest`

| ID | Descrição |
|---|---|
| CT-ENT-01 | entrega a partir de reserva alocada libera o carro e registra contrato, assinaturas e vistoria |
| CT-ENT-02 | reserva sem carro alocado informa ausência de carro alocado |
| CT-ENT-03 | bloqueia quando o motorista responsável não está autorizado na locação |
| CT-ENT-04 | bloqueia quando o responsável tem habilitação vencida (RNF09) |
| CT-ENT-05 | bloqueia quando o responsável é habilitado há menos de um ano (RN17) |
| CT-ENT-06 | bloqueia quando motorista adicional tem 25 anos ou menos (RN17) |
| CT-ENT-07 | bloqueia quando a apólice do motorista não cobre o país da filial (RNF10) |
| CT-ENT-08 | bloqueia quando o responsável já possui outro carro alugado (RN16) |
| CT-ENT-09 | rejeita cartão garantidor que não pertence a um motorista autorizado |
| CT-ENT-10 | pré-autorização negada registra a tentativa e não libera o carro (RN25) |
| CT-ENT-11 | após cartão negado, entrega com outro cartão e atualiza o garantidor do contrato |
| CT-ENT-12 | motorista inapto bloqueia a entrega e libera o crédito pré-autorizado (RN26) |
| CT-ENT-13 | vistoria pré-entrega com pendência bloqueia a entrega e registra a vistoria reprovada (RN27) |
| CT-ENT-14 | entrega de locação imediata programada usa o contrato já existente |
| CT-ENT-15 | recusa entrega de reserva cuja retirada está prevista para outro dia |
| CT-ENT-16 | recusa entrega de locação que não está programada |
| CT-ENT-17 | lista reservas alocadas até hoje sem locação e locações programadas da filial |

### NaoComparecimentoModel — `NaoComparecimentoModelTest`

| ID | Descrição |
|---|---|
| CT-NC-01 | reserva não garantida após a tolerância libera o carro e registra não comparecimento (RF19) |
| CT-NC-02 | dentro da tolerância de 90 minutos a reserva continua aguardando a retirada |
| CT-NC-03 | reserva garantida mantém o carro reservado até o fim do dia (RF40) |
| CT-NC-04 | reserva garantida não retirada até o fim do dia cobra uma diária e libera o carro (RF40) |
| CT-NC-05 | sem cartão cadastrado registra ocorrência de pagamento além do não comparecimento |
| CT-NC-06 | cobrança negada pela operadora registra ocorrência de pagamento |
| CT-NC-07 | cancela a locação programada da reserva e cobra no cartão garantidor do contrato |
| CT-NC-08 | reserva com locação em andamento não é tratada como não comparecimento |
| CT-NC-09 | registro manual recusa reserva ainda dentro da tolerância |
| CT-NC-10 | registro manual recusa reserva garantida antes do fim do dia |
| CT-NC-11 | registro manual de reserva não garantida encerra a reserva e libera o carro |
| CT-NC-12 | registro manual recusa reserva que não está alocada |

### DevolucaoModel — `DevolucaoModelTest`

| ID | Descrição |
|---|---|
| CT-DEV-01 | devolução no prazo grava retorno, libera o carro, registra vistoria e emite nota com diárias e imposto |
| CT-DEV-02 | informa inexistência de locação ativa quando a locação não está em andamento |
| CT-DEV-03 | recusa registrar a devolução duas vezes para a mesma locação |
| CT-DEV-04 | recusa quilometragem de retorno menor que a de saída (RN14) |
| CT-DEV-05 | devolução antecipada recalcula pelas diárias usadas e a simulação não grava nada (RN37) |
| CT-DEV-06 | atraso de até 6 horas cobra tarifa horária além das diárias previstas (RN12) |
| CT-DEV-07 | atraso acima de 6 horas cobra um dia inteiro por dia iniciado (RN12) |
| CT-DEV-08 | retorno em outra filial cobra taxa fora de ponto e transfere a propriedade do carro (RN28, RN13) |
| CT-DEV-09 | dano do cliente é cobrado no cartão garantidor, carro fica indisponível e conserto é agendado (RN36, RF36) |
| CT-DEV-10 | cobrança do dano recusada pela operadora registra problema de pagamento e mantém o item na nota |
| CT-DEV-11 | dano sem responsabilidade do cliente não é cobrado, mas o carro vai para reparo |
| CT-DEV-12 | sem estação de serviço para a filial, o carro fica indisponível e o agente é avisado |
| CT-DEV-13 | tanque abaixo do cheio cobra combustível, que exige valor informado |
| CT-DEV-14 | carro de concorrente é devolvido à locadora externa, sem transferência de propriedade |
| CT-DEV-15 | acidente informado na devolução é registrado no histórico do cliente (RF25) |
| CT-DEV-16 | recusa retorno com data futura, anterior à retirada ou sem condições da vistoria |
| CT-DEV-17 | recusa nova nota quando a locação já possui nota fiscal |
| CT-DEV-18 | lista apenas locações em andamento sem devolução e indica as atrasadas |
| CT-DEV-19 | devolução na própria filial de retirada não cobra taxa fora de ponto (RN28) |

### CalculoTarifaModel — `CalculoTarifaModelTest`

| ID | Descrição |
|---|---|
| CT-TAR-01 | fração de dia conta como diária inteira, com mínimo de uma |
| CT-TAR-02 | custo básico é diárias vezes a tarifa do grupo |
| CT-TAR-03 | atraso de até 6 horas é cobrado por hora iniciada (RN12) |
| CT-TAR-04 | atraso acima de 6 horas cobra um dia inteiro por dia iniciado (RN12) |
| CT-TAR-05 | devolução no horário não gera multa |
| CT-TAR-06 | imposto e taxa de retorno fora de ponto vêm dos parâmetros (RN28) |
| CT-TAR-07 | upgrade mantém a tarifa do grupo reservado (RN05) |
| CT-TAR-08 | downgrade cobra a tarifa do grupo inferior entregue (RN06) |
| CT-TAR-09 | locação sem reserva usa o grupo do carro entregue |

### PagamentoModel — `PagamentoModelTest`

| ID | Descrição |
|---|---|
| CT-PAG-01 | saldo devedor = total da nota - pagamentos confirmados - valor coberto por pontos |
| CT-PAG-02 | pagamento parcial em dinheiro é confirmado e a locação continua aberta |
| CT-PAG-03 | pagamento que quita a nota encerra a locação, libera a pré-autorização e lança os pontos (RF34, RN20) |
| CT-PAG-04 | recusa pagamento com o cartão garantidor (RN34) |
| CT-PAG-05 | recusa cartão que não pertence ao cliente da locação e cartão não informado |
| CT-PAG-06 | pagamento com outro cartão do cliente aprovado pela operadora é confirmado (RF23, RI03) |
| CT-PAG-07 | cartão recusado registra problema de pagamento no histórico e mantém a pendência (RF24) |
| CT-PAG-08 | recusa valor zero, negativo ou acima do saldo devedor |
| CT-PAG-09 | valor coberto por pontos reduz o saldo e o restante quita a locação |
| CT-PAG-10 | recusa pagamento de locação sem devolução registrada ou já encerrada |
| CT-PAG-11 | registra problema de pagamento informado pelo agente e exige descrição (RF24) |
| CT-PAG-12 | cartões oferecidos para pagamento excluem o cartão garantidor (RN34) |
| CT-PAG-13 | encerra locação já quitada por pontos e recusa encerrar com saldo devedor |
| CT-PAG-14 | lista como pendentes apenas locações devolvidas, em andamento e com nota |

### AtrasoExtensaoModel — `AtrasoExtensaoModelTest`

| ID | Descrição |
|---|---|
| CT-ATR-01 | extensão sem manutenção nem reserva no período é aprovada e atualiza prazo e valor estimado (RN38) |
| CT-ATR-02 | extensão é recusada quando há manutenção programada no período e o prazo é mantido |
| CT-ATR-03 | extensão é recusada quando o carro está alocado a outra reserva antes da nova data |
| CT-ATR-04 | recusa nova data não posterior à devolução prevista e locação que não está em andamento |
| CT-ATR-05 | rotina registra o contato com o cliente quando o carro não voltou até o fim do dia previsto (RN39) |
| CT-ATR-06 | rotina não age antes do fim do dia previsto para a devolução |
| CT-ATR-07 | rotina registra no máximo uma notificação de atraso por dia (RN39) |
| CT-ATR-08 | atraso de 3 dias ou mais registra o acionamento de seguradora e polícia (RN40) |
| CT-ATR-09 | acionamento de seguradora e polícia é registrado uma única vez por locação |
| CT-ATR-10 | rotina ignora locação já devolvida e locação com pedido de extensão pendente |
| CT-ATR-11 | agente registra contato com o cliente no histórico (RF49) |
| CT-ATR-12 | somente o gerente registra o acionamento manual de seguradora e polícia (RNF02) |
| CT-ATR-13 | gerente registra acionamento após 3 dias de atraso; antes disso ou em duplicidade é recusado (RN40) |
| CT-ATR-14 | lista de atrasadas traz somente locações com devolução prevista vencida, com horas de atraso |

### ManutencaoModel — `ManutencaoModelTest`

| ID | Descrição |
|---|---|
| CT-MAN-01 | agenda manutenção futura em estação que atende a filial do carro |
| CT-MAN-02 | recusa agendamento para carro inexistente |
| CT-MAN-03 | recusa agendamento em estação que não atende a filial do carro |
| CT-MAN-04 | recusa agendamento em estação inativa |
| CT-MAN-05 | recusa segunda manutenção no mesmo dia, mesmo em horário diferente (RN18) |
| CT-MAN-06 | recusa agendamento quando o carro tem locação ou reserva alocada no período |
| CT-MAN-07 | recusa término previsto anterior ao início |
| CT-MAN-08 | serviço que começa hoje bloqueia o carro imediatamente |
| CT-MAN-09 | inicia manutenção agendada registrando o início real |
| CT-MAN-10 | conclui manutenção, atualiza quilometragem e libera o carro (RF08) |
| CT-MAN-11 | recusa conclusão com término anterior ao início real |
| CT-MAN-12 | conclusão mantém o carro em manutenção se houver outra em andamento |
| CT-MAN-13 | cancela manutenção agendada e devolve o carro à disponibilidade |
| CT-MAN-14 | revisão vencida por tempo sem falta de carros é agendada no próximo dia útil (RN29) |
| CT-MAN-15 | com falta de carros e atraso dentro de 10%, a revisão é adiada (RN30) |
| CT-MAN-16 | com falta de carros mas atraso acima de 10%, o carro é bloqueado para revisão (RN30) |
| CT-MAN-17 | carro com revisão em dia mantém controle normal, sem agendamento |
| CT-MAN-18 | carro com conserto pendente aparece bloqueado para locação |
| CT-MAN-19 | sem revisão anterior, a referência é a data de compra e o km zero |
| CT-MAN-20 | revisão automática pula o dia em que o carro já tem manutenção (RN18) |
| CT-MAN-21 | revisão vencida já agendada não gera novo agendamento |
| CT-MAN-22 | carro vendido ou de concorrente fica fora do controle periódico |

### FrotaModel — `FrotaModelTest`

| ID | Descrição |
|---|---|
| CT-FRO-01 | consulta a frota filtrando por grupo e situação, com modelo e filiais (RF37) |
| CT-FRO-02 | gerente torna um carro disponível indisponível manualmente |
| CT-FRO-03 | recusa alteração manual de carro locado ou para situação não manual |
| CT-FRO-04 | agente não pode executar operações de frota (RNF02) |
| CT-FRO-05 | registra solicitação de carros da filial do gerente com justificativa |
| CT-FRO-06 | lista como transferíveis apenas carros livres de outras filiais sem compromisso futuro |
| CT-FRO-07 | informa impossibilidade quando não há tempo de preparo antes da retirada (RN08) |
| CT-FRO-08 | transfere carro, passando propriedade e presença à filial recebedora (RF04, RN13) |
| CT-FRO-09 | transferência que atende solicitação registra o atendimento e atualiza o andamento |
| CT-FRO-10 | recusa transferência de carro locado ou com compromisso futuro |
| CT-FRO-11 | recusa solicitação de grupo diferente do carro transferido |
| CT-FRO-12 | compra modelo autorizado e inclui o carro na frota da filial (RF52, RN31) |
| CT-FRO-13 | recusa compra de modelo fora da lista autorizada (RN31) |
| CT-FRO-14 | recusa compra com placa já cadastrada |
| CT-FRO-15 | vende carro que atingiu 40 mil km e o remove da frota ativa (RF53, RN32) |
| CT-FRO-16 | carro com 1 ano de uso atende ao critério de venda mesmo com pouca quilometragem (RN32) |
| CT-FRO-17 | informa que carro novo e com pouca quilometragem não atende ao critério de venda |
| CT-FRO-18 | recusa venda de carro reservado ou com reserva futura |
| CT-FRO-19 | lista apenas os carros elegíveis para venda |
| CT-FRO-20 | análise de cota sugere redução acima de 10% e aumento abaixo de 10% (RN33) |

### FidelidadeModel — `FidelidadeModelTest`

| ID | Descrição |
|---|---|
| CT-FID-01 | registra no programa cliente com 4 locações pagas no último ano e gera os pontos delas (RN19, RN20) |
| CT-FID-02 | recusa entrada de cliente com menos de 4 locações pagas no último ano (RN19) |
| CT-FID-03 | locação encerrada sem pagamento suficiente não conta como paga |
| CT-FID-04 | recusa registrar cliente que já participa do programa |
| CT-FID-05 | locação paga de participante gera pontos pelas diárias, com validade de 3 anos (RN20, RN24, RF41) |
| CT-FID-06 | cliente que não participa do programa não acumula pontos |
| CT-FID-07 | locação gratuita (reserva paga com pontos) não gera pontos (RN23) |
| CT-FID-08 | locação que já gerou pontos ou ainda não está paga não gera pontos novamente |
| CT-FID-09 | saldo válido desconsidera lote vencido e abate resgates dos lotes mais antigos (RN24) |
| CT-FID-10 | resgata locação gratuita com 14 dias de antecedência, cobrindo o custo básico (RN21, RN22) |
| CT-FID-11 | recusa locação gratuita reservada com menos de 14 dias de antecedência (RN22) |
| CT-FID-12 | recusa uso por ausência de pontos válidos (só lotes vencidos) |
| CT-FID-13 | recusa locação gratuita quando o saldo não cobre o custo básico |
| CT-FID-14 | recusa uso de pontos por cliente que não participa do programa |
| CT-FID-15 | usa pontos no custo básico de locação devolvida e ainda não encerrada (RF42) |
| CT-FID-16 | recusa pontos acima do custo básico (extras e impostos são pagos em dinheiro ou cartão, RN21) |
| CT-FID-17 | recusa uso de pontos em locação já encerrada |
| CT-FID-18 | valor coberto soma resgates da locação e da reserva gratuita, limitado às diárias |
| CT-FID-19 | expira o restante não consumido de lote com mais de 3 anos (RN24) |
| CT-FID-20 | não expira de novo lote já baixado |

### CadastrosModel — `CadastrosModelTest`

| ID | Descrição |
|---|---|
| CT-CAD-01 | agente de locação não pode alterar cadastros de apoio (RNF02) |
| CT-CAD-02 | cadastra filial ativa e registra auditoria (RNF04) |
| CT-CAD-03 | cadastra funcionário gravando apenas o hash da senha |
| CT-CAD-04 | na edição, senha em branco mantém a senha atual |
| CT-CAD-05 | recusa funcionário novo sem senha e login já usado por outro |
| CT-CAD-06 | gerente não pode desativar o próprio cadastro |
| CT-CAD-07 | cadastra grupo com código em maiúsculas e tarifas |
| CT-CAD-08 | recusa grupo com código ou ordem de upgrade repetidos |
| CT-CAD-09 | recusa grupo com tarifa negativa |
| CT-CAD-10 | recusa modelo com nome repetido no mesmo grupo |
| CT-CAD-11 | define cota inserindo ou atualizando, e recusa cota negativa |
| CT-CAD-12 | normaliza CNPJ da locadora, aceita CNPJ vazio e recusa CNPJ inválido ou repetido |
| CT-CAD-13 | altera parâmetro numérico e recusa valor não numérico |
| CT-CAD-14 | exclusão com dependências vira mensagem amigável |
| CT-CAD-15 | vincula filial à estação de serviço e recusa vínculo repetido |
