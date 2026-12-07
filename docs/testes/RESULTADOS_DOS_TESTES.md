# Resultados dos Testes — Você Aluga

Execução em **07/12/2026** com `mvn test` (JDK 21, JUnit 5, Mockito, JaCoCo).

## 1. Resumo
| Indicador | Valor |
|---|---|
| Casos executados | 240 |
| Aprovados | 240 |
| Reprovados | 0 |
| Taxa de aprovação | 100% |
| Cobertura de linhas do pacote `model` | 89.2% |
| Cobertura de ramos (decisões) do pacote `model` | 74.4% |

## 2. Resultado e cobertura por módulo
| Model | Casos | Aprovados | Linhas | Ramos |
|---|---|---|---|---|
| `ClienteModel` | 15 | 15 | 82.6% | 73.3% |
| `AutenticacaoModel` | 6 | 6 | 91.2% | 75.0% |
| `ReservaModel` | 23 | 23 | 92.3% | 69.4% |
| `AlocacaoModel` | 20 | 20 | 93.9% | 75.0% |
| `LocacaoModel` | 14 | 14 | 91.1% | 82.5% |
| `EntregaModel` | 17 | 17 | 94.0% | 75.0% |
| `NaoComparecimentoModel` | 12 | 12 | 99.1% | 82.0% |
| `DevolucaoModel` | 19 | 19 | 97.1% | 87.8% |
| `CalculoTarifaModel` | 9 | 9 | 95.2% | 75.0% |
| `PagamentoModel` | 14 | 14 | 96.2% | 90.9% |
| `AtrasoExtensaoModel` | 14 | 14 | 99.2% | 88.3% |
| `ManutencaoModel` | 22 | 22 | 90.9% | 73.2% |
| `FrotaModel` | 20 | 20 | 87.8% | 68.7% |
| `FidelidadeModel` | 20 | 20 | 89.2% | 71.4% |
| `CadastrosModel` | 15 | 15 | 66.8% | 58.3% |

A cobertura é medida apenas sobre o pacote `model`, onde estão as regras de negócio. Os pacotes
`controller`, `dao.mysql` e `factory` dependem de interface gráfica ou de banco e foram
verificados pelo roteiro de integração (seção 3).

## 3. Teste de integração (ponta a ponta)
Executado contra o MySQL 8 do `docker compose`, com os dados de exemplo, seguindo o roteiro da
seção 7 do plano de testes: **17 passos executados, 17 aprovados**. Todas as 15 visões FXML
carregaram sem erro.

Também foi verificado que as alterações feitas pelas telas são gravadas nas tabelas: 20 operações de
atualização (cliente, reserva, contrato, filial, grupo, cota, parâmetro, funcionário, carro, manutenção,
locação, extensão e devolução) foram executadas e conferidas diretamente no MySQL, todas com o valor esperado.

Durante a execução foram encontrados e corrigidos seis defeitos, depois confirmados na reexecução:
| Defeito | Causa | Correção |
|---|---|---|
| Acentos gravados incorretamente nos dados de exemplo | O MySQL lia os scripts de carga como latin1 | `SET NAMES utf8mb4` no início de `schema.sql` e `seed.sql` |
| Devolução recusada como "data no futuro" quando informada com segundos fracionários | Comparação com o relógio truncado em segundos | A data de retorno passa a ser truncada em segundos |
| Rotina de manutenção periódica bloqueava quase toda a frota de exemplo | Os dados de exemplo não tinham revisões anteriores | Revisões concluídas acrescentadas ao `seed.sql` |
| Coluna "Situação" das reservas ficava fora da área visível, dando a impressão de que aprovar ou cancelar não alterava a reserva | Tabelas com colunas mais largas que a tela | Colunas ajustadas à largura em todas as tabelas |
| Cancelar reserva com entrega já preparada mantinha o contrato pendente e o crédito reservado no cartão | Cancelamento tratava só a locação | Contrato passa a `CANCELADO` e a pré-autorização é liberada na operadora |
| Marcações da vistoria e motoristas sumiam após uma tentativa de entrega recusada | A tela recarregava a lista e reiniciava o formulário | A entrega em atendimento continua selecionada com o formulário preenchido |

## 4. Resultado por caso de teste

### ClienteModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-CLI-01 | cadastra cliente com dados válidos e normaliza o CPF | Aprovado | 0.005 |
| CT-CLI-02 | recusa cadastro com CPF já existente (duplicidade) | Aprovado | 0.005 |
| CT-CLI-03 | recusa CPF com dígito verificador inválido | Aprovado | 0.005 |
| CT-CLI-04 | recusa cadastro sem nome | Aprovado | 0.005 |
| CT-CLI-05 | valida dígitos verificadores de CPF | Aprovado | 0.005 |
| CT-CLI-06 | agente não pode incluir cliente na lista negra | Aprovado | 0.007 |
| CT-CLI-07 | inclusão na lista negra exige histórico negativo | Aprovado | 0.004 |
| CT-CLI-08 | gerente inclui cliente com histórico negativo na lista negra | Aprovado | 0.008 |
| CT-CLI-09 | atualização recusa CPF que pertence a outro cliente | Aprovado | 0.024 |
| CT-CLI-10 | habilitação válida é registrada; duplicada ou com data futura é recusada | Aprovado | 0.005 |
| CT-CLI-11 | cartão guarda só token e final; final inválido ou vencido é recusado (RNF12) | Aprovado | 0.006 |
| CT-CLI-12 | ocorrência é registrada no histórico com data e auditoria (RF11, RF24, RF25) | Aprovado | 0.005 |
| CT-CLI-13 | histórico reúne reservas, locações, ocorrências e lista negra (RF27) | Aprovado | 0.005 |
| CT-CLI-14 | cliente já restrito não é incluído de novo na lista negra | Aprovado | 0.005 |
| CT-CLI-15 | gerente remove a restrição mantendo o registro com data de remoção | Aprovado | 0.006 |

### AutenticacaoModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-AUT-01 | login e senha corretos autenticam e registram o gerente na sessão | Aprovado | 0.005 |
| CT-AUT-02 | senha incorreta é recusada sem revelar qual dado está errado | Aprovado | 0.005 |
| CT-AUT-03 | login inexistente é recusado com a mesma mensagem | Aprovado | 0.006 |
| CT-AUT-04 | funcionário inativo não acessa o sistema | Aprovado | 0.005 |
| CT-AUT-05 | sair encerra a sessão | Aprovado | 0.006 |
| CT-AUT-06 | o hash usa salt aleatório e não guarda a senha em texto | Aprovado | 0.006 |

### ReservaModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-RES-01 | registra reserva válida como pendente, com data de criação e auditoria | Aprovado | 0.006 |
| CT-RES-02 | rejeita pedido de cliente não cadastrado, pedindo cadastro prévio | Aprovado | 0.005 |
| CT-RES-03 | rejeita pedido de cliente na lista negra (RN15) | Aprovado | 0.005 |
| CT-RES-04 | rejeita pedido de cliente que já tem carro alugado no período (RN16) | Aprovado | 0.005 |
| CT-RES-05 | rejeita período com devolução não posterior à retirada | Aprovado | 0.005 |
| CT-RES-06 | rejeita período com retirada no passado | Aprovado | 0.004 |
| CT-RES-07 | sem grupo nem modelo informado, a reserva fica no grupo A (RN01) | Aprovado | 0.004 |
| CT-RES-08 | com modelo informado, o grupo da reserva é o do modelo | Aprovado | 0.005 |
| CT-RES-09 | rejeita modelo que não pertence ao grupo informado | Aprovado | 0.004 |
| CT-RES-10 | rejeita reserva quando a capacidade da filial no dia está esgotada (RF38) | Aprovado | 0.005 |
| CT-RES-11 | capacidade = cota menos reservas e locações que ocupam o dia (RF38) | Aprovado | 0.017 |
| CT-RES-12 | grupo sem cota cadastrada na filial tem capacidade zero | Aprovado | 0.003 |
| CT-RES-13 | cliente com outra reserva futura pode reservar outro período (RF10) | Aprovado | 0.006 |
| CT-RES-14 | aprova reserva pendente, que passa a confirmada (RF12) | Aprovado | 0.005 |
| CT-RES-15 | não aprova reserva de cliente incluído na lista negra após o pedido (RN15) | Aprovado | 0.004 |
| CT-RES-16 | não aprova reserva que não está pendente | Aprovado | 0.005 |
| CT-RES-17 | rejeição exige motivo | Aprovado | 0.003 |
| CT-RES-18 | rejeita reserva pendente e grava o motivo na auditoria (RF12, RNF13) | Aprovado | 0.004 |
| CT-RES-19 | cancelar reserva alocada cancela a alocação e devolve o carro a disponível | Aprovado | 0.007 |
| CT-RES-20 | carro alocado também a outra reserva continua reservado após o cancelamento | Aprovado | 0.007 |
| CT-RES-21 | não cancela reserva já atendida | Aprovado | 0.006 |
| CT-RES-22 | a reserva guarda a filial de retirada como referência de devolução | Aprovado | 0.005 |
| CT-RES-23 | cancelar reserva com entrega preparada cancela locação, contrato e pré-autorização | Aprovado | 0.006 |

### AlocacaoModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-ALO-01 | aloca carro do modelo solicitado, marca reserva alocada e carro reservado | Aprovado | 0.004 |
| CT-ALO-02 | sem o modelo solicitado, aloca carro do grupo com menor quilometragem (RN02) | Aprovado | 0.005 |
| CT-ALO-03 | preserva a parcela para locação imediata e faz upgrade gratuito (RN03, RN05) | Aprovado | 0.006 |
| CT-ALO-04 | sem upgrade possível, usa carro da parcela de locação imediata como exceção | Aprovado | 0.005 |
| CT-ALO-05 | upgrade em cascata realoca outra reserva para grupo mais alto e usa o carro liberado (RF14) | Aprovado | 0.012 |
| CT-ALO-06 | sem carro do grupo nem superior, faz downgrade para grupo inferior (RN06) | Aprovado | 0.005 |
| CT-ALO-07 | usa carro de outra filial com tempo de preparo e transfere a propriedade (RN08, RN13) | Aprovado | 0.006 |
| CT-ALO-08 | não usa carro de outra filial sem o tempo mínimo de preparo (RN08) | Aprovado | 0.006 |
| CT-ALO-09 | usa carro com revisão agendada dentro da tolerância e adia a revisão (RN07, RN30) | Aprovado | 0.007 |
| CT-ALO-10 | não usa carro cuja quilometragem passaria da tolerância de revisão (RN30) | Aprovado | 0.006 |
| CT-ALO-11 | sem nenhuma opção, mantém a reserva confirmada e pede decisão do gerente | Aprovado | 0.004 |
| CT-ALO-12 | cliente fidelizado é atendido antes, mesmo com retirada mais tarde (RF29, RN04) | Aprovado | 0.006 |
| CT-ALO-13 | lista sem carro apenas as reservas confirmadas com retirada na data | Aprovado | 0.004 |
| CT-ALO-14 | gerente adia a retirada e o horário anterior fica na auditoria | Aprovado | 0.005 |
| CT-ALO-15 | agente não pode adiar retirada (RNF02) | Aprovado | 0.020 |
| CT-ALO-16 | recusa adiamento para depois da devolução ou antes da retirada atual | Aprovado | 0.005 |
| CT-ALO-17 | regras extremas só se aplicam a reserva confirmada sem carro | Aprovado | 0.005 |
| CT-ALO-18 | gerente atende reserva com carro de concorrente (RN09, RF17) | Aprovado | 0.007 |
| CT-ALO-19 | recusa carro de concorrente de grupo inferior ao reservado | Aprovado | 0.004 |
| CT-ALO-20 | recusa carro de concorrente com placa já cadastrada | Aprovado | 0.006 |

### LocacaoModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-LOC-01 | registra locação imediata programada com o carro de menor quilometragem e contrato pendente | Aprovado | 0.006 |
| CT-LOC-02 | havendo um único carro livre, seleciona esse carro | Aprovado | 0.004 |
| CT-LOC-03 | sem carro livre do grupo, informa indisponibilidade para aluguel imediato | Aprovado | 0.005 |
| CT-LOC-04 | recusa cliente não cadastrado | Aprovado | 0.004 |
| CT-LOC-05 | recusa cliente na lista negra (RN15) | Aprovado | 0.004 |
| CT-LOC-06 | recusa cliente que já está de posse de outro carro (RN16) | Aprovado | 0.004 |
| CT-LOC-07 | recusa cliente com locação programada no mesmo período (RN16) | Aprovado | 0.004 |
| CT-LOC-08 | recusa devolução prevista anterior ao momento da retirada | Aprovado | 0.005 |
| CT-LOC-09 | recusa motorista com 25 anos ou menos (RN17) | Aprovado | 0.007 |
| CT-LOC-10 | recusa motorista com habilitação vencida na data da retirada (RN17) | Aprovado | 0.004 |
| CT-LOC-11 | recusa motorista habilitado há menos de um ano (RN17) | Aprovado | 0.004 |
| CT-LOC-12 | recusa cartão garantidor que não pertence ao cliente | Aprovado | 0.005 |
| CT-LOC-13 | simulação de disponibilidade lista carros da filial do agente por quilometragem | Aprovado | 0.005 |
| CT-LOC-14 | usa a filial de devolução informada quando diferente da retirada | Aprovado | 0.007 |

### EntregaModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-ENT-01 | entrega a partir de reserva alocada libera o carro e registra contrato, assinaturas e vistoria | Aprovado | 0.008 |
| CT-ENT-02 | reserva sem carro alocado informa ausência de carro alocado | Aprovado | 0.008 |
| CT-ENT-03 | bloqueia quando o motorista responsável não está autorizado na locação | Aprovado | 0.008 |
| CT-ENT-04 | bloqueia quando o responsável tem habilitação vencida (RNF09) | Aprovado | 0.008 |
| CT-ENT-05 | bloqueia quando o responsável é habilitado há menos de um ano (RN17) | Aprovado | 0.012 |
| CT-ENT-06 | bloqueia quando motorista adicional tem 25 anos ou menos (RN17) | Aprovado | 0.010 |
| CT-ENT-07 | bloqueia quando a apólice do motorista não cobre o país da filial (RNF10) | Aprovado | 0.010 |
| CT-ENT-08 | bloqueia quando o responsável já possui outro carro alugado (RN16) | Aprovado | 0.040 |
| CT-ENT-09 | rejeita cartão garantidor que não pertence a um motorista autorizado | Aprovado | 0.009 |
| CT-ENT-10 | pré-autorização negada registra a tentativa e não libera o carro (RN25) | Aprovado | 0.010 |
| CT-ENT-11 | após cartão negado, entrega com outro cartão e atualiza o garantidor do contrato | Aprovado | 0.012 |
| CT-ENT-12 | motorista inapto bloqueia a entrega e libera o crédito pré-autorizado (RN26) | Aprovado | 0.008 |
| CT-ENT-13 | vistoria pré-entrega com pendência bloqueia a entrega e registra a vistoria reprovada (RN27) | Aprovado | 0.008 |
| CT-ENT-14 | entrega de locação imediata programada usa o contrato já existente | Aprovado | 0.015 |
| CT-ENT-15 | recusa entrega de reserva cuja retirada está prevista para outro dia | Aprovado | 0.007 |
| CT-ENT-16 | recusa entrega de locação que não está programada | Aprovado | 0.006 |
| CT-ENT-17 | lista reservas alocadas até hoje sem locação e locações programadas da filial | Aprovado | 0.011 |

### NaoComparecimentoModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-NC-01 | reserva não garantida após a tolerância libera o carro e registra não comparecimento (RF19) | Aprovado | 0.004 |
| CT-NC-02 | dentro da tolerância de 90 minutos a reserva continua aguardando a retirada | Aprovado | 0.004 |
| CT-NC-03 | reserva garantida mantém o carro reservado até o fim do dia (RF40) | Aprovado | 0.004 |
| CT-NC-04 | reserva garantida não retirada até o fim do dia cobra uma diária e libera o carro (RF40) | Aprovado | 0.005 |
| CT-NC-05 | sem cartão cadastrado registra ocorrência de pagamento além do não comparecimento | Aprovado | 0.006 |
| CT-NC-06 | cobrança negada pela operadora registra ocorrência de pagamento | Aprovado | 0.008 |
| CT-NC-07 | cancela a locação programada da reserva e cobra no cartão garantidor do contrato | Aprovado | 0.006 |
| CT-NC-08 | reserva com locação em andamento não é tratada como não comparecimento | Aprovado | 0.004 |
| CT-NC-09 | registro manual recusa reserva ainda dentro da tolerância | Aprovado | 0.005 |
| CT-NC-10 | registro manual recusa reserva garantida antes do fim do dia | Aprovado | 0.004 |
| CT-NC-11 | registro manual de reserva não garantida encerra a reserva e libera o carro | Aprovado | 0.004 |
| CT-NC-12 | registro manual recusa reserva que não está alocada | Aprovado | 0.004 |

### DevolucaoModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-DEV-01 | devolução no prazo grava retorno, libera o carro, registra vistoria e emite nota com diárias e imposto | Aprovado | 0.007 |
| CT-DEV-02 | informa inexistência de locação ativa quando a locação não está em andamento | Aprovado | 0.005 |
| CT-DEV-03 | recusa registrar a devolução duas vezes para a mesma locação | Aprovado | 0.007 |
| CT-DEV-04 | recusa quilometragem de retorno menor que a de saída (RN14) | Aprovado | 0.006 |
| CT-DEV-05 | devolução antecipada recalcula pelas diárias usadas e a simulação não grava nada (RN37) | Aprovado | 0.006 |
| CT-DEV-06 | atraso de até 6 horas cobra tarifa horária além das diárias previstas (RN12) | Aprovado | 0.005 |
| CT-DEV-07 | atraso acima de 6 horas cobra um dia inteiro por dia iniciado (RN12) | Aprovado | 0.006 |
| CT-DEV-08 | retorno em outra filial cobra taxa fora de ponto e transfere a propriedade do carro (RN28, RN13) | Aprovado | 0.008 |
| CT-DEV-09 | dano do cliente é cobrado no cartão garantidor, carro fica indisponível e conserto é agendado (RN36, RF36) | Aprovado | 0.009 |
| CT-DEV-10 | cobrança do dano recusada pela operadora registra problema de pagamento e mantém o item na nota | Aprovado | 0.038 |
| CT-DEV-11 | dano sem responsabilidade do cliente não é cobrado, mas o carro vai para reparo | Aprovado | 0.006 |
| CT-DEV-12 | sem estação de serviço para a filial, o carro fica indisponível e o agente é avisado | Aprovado | 0.007 |
| CT-DEV-13 | tanque abaixo do cheio cobra combustível, que exige valor informado | Aprovado | 0.008 |
| CT-DEV-14 | carro de concorrente é devolvido à locadora externa, sem transferência de propriedade | Aprovado | 0.007 |
| CT-DEV-15 | acidente informado na devolução é registrado no histórico do cliente (RF25) | Aprovado | 0.007 |
| CT-DEV-16 | recusa retorno com data futura, anterior à retirada ou sem condições da vistoria | Aprovado | 0.011 |
| CT-DEV-17 | recusa nova nota quando a locação já possui nota fiscal | Aprovado | 0.010 |
| CT-DEV-18 | lista apenas locações em andamento sem devolução e indica as atrasadas | Aprovado | 0.008 |
| CT-DEV-19 | devolução na própria filial de retirada não cobra taxa fora de ponto (RN28) | Aprovado | 0.004 |

### CalculoTarifaModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-TAR-01 | fração de dia conta como diária inteira, com mínimo de uma | Aprovado | 0.004 |
| CT-TAR-02 | custo básico é diárias vezes a tarifa do grupo | Aprovado | 0.004 |
| CT-TAR-03 | atraso de até 6 horas é cobrado por hora iniciada (RN12) | Aprovado | 0.005 |
| CT-TAR-04 | atraso acima de 6 horas cobra um dia inteiro por dia iniciado (RN12) | Aprovado | 0.006 |
| CT-TAR-05 | devolução no horário não gera multa | Aprovado | 0.006 |
| CT-TAR-06 | imposto e taxa de retorno fora de ponto vêm dos parâmetros (RN28) | Aprovado | 0.005 |
| CT-TAR-07 | upgrade mantém a tarifa do grupo reservado (RN05) | Aprovado | 0.005 |
| CT-TAR-08 | downgrade cobra a tarifa do grupo inferior entregue (RN06) | Aprovado | 0.005 |
| CT-TAR-09 | locação sem reserva usa o grupo do carro entregue | Aprovado | 0.004 |

### PagamentoModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-PAG-01 | saldo devedor = total da nota - pagamentos confirmados - valor coberto por pontos | Aprovado | 0.006 |
| CT-PAG-02 | pagamento parcial em dinheiro é confirmado e a locação continua aberta | Aprovado | 0.007 |
| CT-PAG-03 | pagamento que quita a nota encerra a locação, libera a pré-autorização e lança os pontos (RF34, RN20) | Aprovado | 0.010 |
| CT-PAG-04 | recusa pagamento com o cartão garantidor (RN34) | Aprovado | 0.112 |
| CT-PAG-05 | recusa cartão que não pertence ao cliente da locação e cartão não informado | Aprovado | 0.005 |
| CT-PAG-06 | pagamento com outro cartão do cliente aprovado pela operadora é confirmado (RF23, RI03) | Aprovado | 0.006 |
| CT-PAG-07 | cartão recusado registra problema de pagamento no histórico e mantém a pendência (RF24) | Aprovado | 0.006 |
| CT-PAG-08 | recusa valor zero, negativo ou acima do saldo devedor | Aprovado | 0.006 |
| CT-PAG-09 | valor coberto por pontos reduz o saldo e o restante quita a locação | Aprovado | 0.005 |
| CT-PAG-10 | recusa pagamento de locação sem devolução registrada ou já encerrada | Aprovado | 0.005 |
| CT-PAG-11 | registra problema de pagamento informado pelo agente e exige descrição (RF24) | Aprovado | 0.006 |
| CT-PAG-12 | cartões oferecidos para pagamento excluem o cartão garantidor (RN34) | Aprovado | 0.004 |
| CT-PAG-13 | encerra locação já quitada por pontos e recusa encerrar com saldo devedor | Aprovado | 0.007 |
| CT-PAG-14 | lista como pendentes apenas locações devolvidas, em andamento e com nota | Aprovado | 0.006 |

### AtrasoExtensaoModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-ATR-01 | extensão sem manutenção nem reserva no período é aprovada e atualiza prazo e valor estimado (RN38) | Aprovado | 0.008 |
| CT-ATR-02 | extensão é recusada quando há manutenção programada no período e o prazo é mantido | Aprovado | 0.006 |
| CT-ATR-03 | extensão é recusada quando o carro está alocado a outra reserva antes da nova data | Aprovado | 0.005 |
| CT-ATR-04 | recusa nova data não posterior à devolução prevista e locação que não está em andamento | Aprovado | 0.007 |
| CT-ATR-05 | rotina registra o contato com o cliente quando o carro não voltou até o fim do dia previsto (RN39) | Aprovado | 0.005 |
| CT-ATR-06 | rotina não age antes do fim do dia previsto para a devolução | Aprovado | 0.006 |
| CT-ATR-07 | rotina registra no máximo uma notificação de atraso por dia (RN39) | Aprovado | 0.006 |
| CT-ATR-08 | atraso de 3 dias ou mais registra o acionamento de seguradora e polícia (RN40) | Aprovado | 0.013 |
| CT-ATR-09 | acionamento de seguradora e polícia é registrado uma única vez por locação | Aprovado | 0.005 |
| CT-ATR-10 | rotina ignora locação já devolvida e locação com pedido de extensão pendente | Aprovado | 0.006 |
| CT-ATR-11 | agente registra contato com o cliente no histórico (RF49) | Aprovado | 0.009 |
| CT-ATR-12 | somente o gerente registra o acionamento manual de seguradora e polícia (RNF02) | Aprovado | 0.005 |
| CT-ATR-13 | gerente registra acionamento após 3 dias de atraso; antes disso ou em duplicidade é recusado (RN40) | Aprovado | 0.012 |
| CT-ATR-14 | lista de atrasadas traz somente locações com devolução prevista vencida, com horas de atraso | Aprovado | 0.008 |

### ManutencaoModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-MAN-01 | agenda manutenção futura em estação que atende a filial do carro | Aprovado | 0.006 |
| CT-MAN-02 | recusa agendamento para carro inexistente | Aprovado | 0.005 |
| CT-MAN-03 | recusa agendamento em estação que não atende a filial do carro | Aprovado | 0.005 |
| CT-MAN-04 | recusa agendamento em estação inativa | Aprovado | 0.005 |
| CT-MAN-05 | recusa segunda manutenção no mesmo dia, mesmo em horário diferente (RN18) | Aprovado | 0.006 |
| CT-MAN-06 | recusa agendamento quando o carro tem locação ou reserva alocada no período | Aprovado | 0.006 |
| CT-MAN-07 | recusa término previsto anterior ao início | Aprovado | 0.005 |
| CT-MAN-08 | serviço que começa hoje bloqueia o carro imediatamente | Aprovado | 0.005 |
| CT-MAN-09 | inicia manutenção agendada registrando o início real | Aprovado | 0.006 |
| CT-MAN-10 | conclui manutenção, atualiza quilometragem e libera o carro (RF08) | Aprovado | 0.005 |
| CT-MAN-11 | recusa conclusão com término anterior ao início real | Aprovado | 0.006 |
| CT-MAN-12 | conclusão mantém o carro em manutenção se houver outra em andamento | Aprovado | 0.008 |
| CT-MAN-13 | cancela manutenção agendada e devolve o carro à disponibilidade | Aprovado | 0.006 |
| CT-MAN-14 | revisão vencida por tempo sem falta de carros é agendada no próximo dia útil (RN29) | Aprovado | 0.007 |
| CT-MAN-15 | com falta de carros e atraso dentro de 10%, a revisão é adiada (RN30) | Aprovado | 0.010 |
| CT-MAN-16 | com falta de carros mas atraso acima de 10%, o carro é bloqueado para revisão (RN30) | Aprovado | 0.011 |
| CT-MAN-17 | carro com revisão em dia mantém controle normal, sem agendamento | Aprovado | 0.005 |
| CT-MAN-18 | carro com conserto pendente aparece bloqueado para locação | Aprovado | 0.006 |
| CT-MAN-19 | sem revisão anterior, a referência é a data de compra e o km zero | Aprovado | 0.006 |
| CT-MAN-20 | revisão automática pula o dia em que o carro já tem manutenção (RN18) | Aprovado | 0.006 |
| CT-MAN-21 | revisão vencida já agendada não gera novo agendamento | Aprovado | 0.006 |
| CT-MAN-22 | carro vendido ou de concorrente fica fora do controle periódico | Aprovado | 0.005 |

### FrotaModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-FRO-01 | consulta a frota filtrando por grupo e situação, com modelo e filiais (RF37) | Aprovado | 0.026 |
| CT-FRO-02 | gerente torna um carro disponível indisponível manualmente | Aprovado | 0.005 |
| CT-FRO-03 | recusa alteração manual de carro locado ou para situação não manual | Aprovado | 0.004 |
| CT-FRO-04 | agente não pode executar operações de frota (RNF02) | Aprovado | 0.005 |
| CT-FRO-05 | registra solicitação de carros da filial do gerente com justificativa | Aprovado | 0.006 |
| CT-FRO-06 | lista como transferíveis apenas carros livres de outras filiais sem compromisso futuro | Aprovado | 0.006 |
| CT-FRO-07 | informa impossibilidade quando não há tempo de preparo antes da retirada (RN08) | Aprovado | 0.005 |
| CT-FRO-08 | transfere carro, passando propriedade e presença à filial recebedora (RF04, RN13) | Aprovado | 0.004 |
| CT-FRO-09 | transferência que atende solicitação registra o atendimento e atualiza o andamento | Aprovado | 0.009 |
| CT-FRO-10 | recusa transferência de carro locado ou com compromisso futuro | Aprovado | 0.005 |
| CT-FRO-11 | recusa solicitação de grupo diferente do carro transferido | Aprovado | 0.007 |
| CT-FRO-12 | compra modelo autorizado e inclui o carro na frota da filial (RF52, RN31) | Aprovado | 0.006 |
| CT-FRO-13 | recusa compra de modelo fora da lista autorizada (RN31) | Aprovado | 0.005 |
| CT-FRO-14 | recusa compra com placa já cadastrada | Aprovado | 0.004 |
| CT-FRO-15 | vende carro que atingiu 40 mil km e o remove da frota ativa (RF53, RN32) | Aprovado | 0.006 |
| CT-FRO-16 | carro com 1 ano de uso atende ao critério de venda mesmo com pouca quilometragem (RN32) | Aprovado | 0.003 |
| CT-FRO-17 | informa que carro novo e com pouca quilometragem não atende ao critério de venda | Aprovado | 0.008 |
| CT-FRO-18 | recusa venda de carro reservado ou com reserva futura | Aprovado | 0.009 |
| CT-FRO-19 | lista apenas os carros elegíveis para venda | Aprovado | 0.004 |
| CT-FRO-20 | análise de cota sugere redução acima de 10% e aumento abaixo de 10% (RN33) | Aprovado | 0.009 |

### FidelidadeModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-FID-01 | registra no programa cliente com 4 locações pagas no último ano e gera os pontos delas (RN19, RN20) | Aprovado | 0.011 |
| CT-FID-02 | recusa entrada de cliente com menos de 4 locações pagas no último ano (RN19) | Aprovado | 0.015 |
| CT-FID-03 | locação encerrada sem pagamento suficiente não conta como paga | Aprovado | 0.007 |
| CT-FID-04 | recusa registrar cliente que já participa do programa | Aprovado | 0.006 |
| CT-FID-05 | locação paga de participante gera pontos pelas diárias, com validade de 3 anos (RN20, RN24, RF41) | Aprovado | 0.007 |
| CT-FID-06 | cliente que não participa do programa não acumula pontos | Aprovado | 0.004 |
| CT-FID-07 | locação gratuita (reserva paga com pontos) não gera pontos (RN23) | Aprovado | 0.013 |
| CT-FID-08 | locação que já gerou pontos ou ainda não está paga não gera pontos novamente | Aprovado | 0.006 |
| CT-FID-09 | saldo válido desconsidera lote vencido e abate resgates dos lotes mais antigos (RN24) | Aprovado | 0.028 |
| CT-FID-10 | resgata locação gratuita com 14 dias de antecedência, cobrindo o custo básico (RN21, RN22) | Aprovado | 0.007 |
| CT-FID-11 | recusa locação gratuita reservada com menos de 14 dias de antecedência (RN22) | Aprovado | 0.008 |
| CT-FID-12 | recusa uso por ausência de pontos válidos (só lotes vencidos) | Aprovado | 0.005 |
| CT-FID-13 | recusa locação gratuita quando o saldo não cobre o custo básico | Aprovado | 0.008 |
| CT-FID-14 | recusa uso de pontos por cliente que não participa do programa | Aprovado | 0.005 |
| CT-FID-15 | usa pontos no custo básico de locação devolvida e ainda não encerrada (RF42) | Aprovado | 0.012 |
| CT-FID-16 | recusa pontos acima do custo básico (extras e impostos são pagos em dinheiro ou cartão, RN21) | Aprovado | 0.007 |
| CT-FID-17 | recusa uso de pontos em locação já encerrada | Aprovado | 0.006 |
| CT-FID-18 | valor coberto soma resgates da locação e da reserva gratuita, limitado às diárias | Aprovado | 0.007 |
| CT-FID-19 | expira o restante não consumido de lote com mais de 3 anos (RN24) | Aprovado | 0.010 |
| CT-FID-20 | não expira de novo lote já baixado | Aprovado | 0.006 |

### CadastrosModel

| ID | Descrição | Resultado | Tempo (s) |
|---|---|---|---|
| CT-CAD-01 | agente de locação não pode alterar cadastros de apoio (RNF02) | Aprovado | 0.007 |
| CT-CAD-02 | cadastra filial ativa e registra auditoria (RNF04) | Aprovado | 0.008 |
| CT-CAD-03 | cadastra funcionário gravando apenas o hash da senha | Aprovado | 0.009 |
| CT-CAD-04 | na edição, senha em branco mantém a senha atual | Aprovado | 0.036 |
| CT-CAD-05 | recusa funcionário novo sem senha e login já usado por outro | Aprovado | 0.012 |
| CT-CAD-06 | gerente não pode desativar o próprio cadastro | Aprovado | 0.006 |
| CT-CAD-07 | cadastra grupo com código em maiúsculas e tarifas | Aprovado | 0.019 |
| CT-CAD-08 | recusa grupo com código ou ordem de upgrade repetidos | Aprovado | 0.010 |
| CT-CAD-09 | recusa grupo com tarifa negativa | Aprovado | 0.008 |
| CT-CAD-10 | recusa modelo com nome repetido no mesmo grupo | Aprovado | 0.009 |
| CT-CAD-11 | define cota inserindo ou atualizando, e recusa cota negativa | Aprovado | 0.011 |
| CT-CAD-12 | normaliza CNPJ da locadora, aceita CNPJ vazio e recusa CNPJ inválido ou repetido | Aprovado | 2.777 |
| CT-CAD-13 | altera parâmetro numérico e recusa valor não numérico | Aprovado | 0.009 |
| CT-CAD-14 | exclusão com dependências vira mensagem amigável | Aprovado | 0.017 |
| CT-CAD-15 | vincula filial à estação de serviço e recusa vínculo repetido | Aprovado | 0.013 |

## 5. Como reproduzir
```bash
mvn test
```
- Relatórios por caso: `target/surefire-reports/`
- Cobertura: `target/site/jacoco/index.html`
