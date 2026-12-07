-- =============================================================================
-- Você Aluga - Modelo físico (MySQL 8)
-- Base: dicionário de dados "voce_aluga_dicionario_dados".
-- Itens marcados com [AJUSTE] não constam no dicionário original e estão
-- registrados em docs/AJUSTES_DOCUMENTACAO.md.
-- =============================================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS voce_aluga
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE voce_aluga;

-- -----------------------------------------------------------------------------
-- Agências, pessoas e frota
-- -----------------------------------------------------------------------------

CREATE TABLE filial (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    nome VARCHAR(120) NOT NULL COMMENT 'Identificação da filial',
    cidade VARCHAR(100) NOT NULL COMMENT 'Cidade',
    pais VARCHAR(80) NOT NULL COMMENT 'País',
    ativa BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'Disponibilidade operacional',
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='Unidade da Você Aluga que atende reservas, retira e recebe veículos e responde pela frota';

CREATE TABLE funcionario (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    filial_id BIGINT UNSIGNED NOT NULL COMMENT 'Filial de trabalho',
    nome VARCHAR(150) NOT NULL COMMENT 'Nome do funcionário',
    papel ENUM('GERENTE','AGENTE') NOT NULL COMMENT 'Função na operação',
    ativo BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'Situação cadastral',
    login VARCHAR(60) NOT NULL COMMENT 'Login de acesso ao sistema [AJUSTE]',
    senha_hash VARCHAR(100) NOT NULL COMMENT 'Hash da senha com salt [AJUSTE]',
    PRIMARY KEY (id),
    CONSTRAINT uk_funcionario_login UNIQUE (login),
    CONSTRAINT fk_funcionario_filial FOREIGN KEY (filial_id) REFERENCES filial (id)
) ENGINE=InnoDB COMMENT='Pessoa vinculada a uma filial, com papel de gerente ou agente de locação';

CREATE TABLE grupo_carro (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    codigo VARCHAR(12) NOT NULL COMMENT 'Código do grupo, inclusive A como padrão',
    ordem_upgrade SMALLINT UNSIGNED NOT NULL COMMENT 'Ordem da categoria para sugerir upgrades',
    descricao VARCHAR(150) NULL COMMENT 'Descrição comercial',
    tarifa_diaria DECIMAL(10,2) NOT NULL COMMENT 'Valor da diária do grupo [AJUSTE]',
    tarifa_hora DECIMAL(10,2) NOT NULL COMMENT 'Valor da hora usado em atrasos de até 6 horas [AJUSTE]',
    PRIMARY KEY (id),
    CONSTRAINT uk_grupo_carro_codigo UNIQUE (codigo),
    CONSTRAINT uk_grupo_carro_ordem UNIQUE (ordem_upgrade),
    CONSTRAINT ck_grupo_carro_tarifas CHECK (tarifa_diaria >= 0 AND tarifa_hora >= 0)
) ENGINE=InnoDB COMMENT='Categoria comercial usada para reservas, tarifa e upgrades';

CREATE TABLE modelo_carro (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    grupo_carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Grupo do modelo',
    nome VARCHAR(120) NOT NULL COMMENT 'Marca e modelo',
    compra_autorizada BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'Indica se o modelo consta da lista autorizada para compra',
    PRIMARY KEY (id),
    CONSTRAINT uk_modelo_carro_grupo_nome UNIQUE (grupo_carro_id, nome),
    CONSTRAINT fk_modelo_carro_grupo FOREIGN KEY (grupo_carro_id) REFERENCES grupo_carro (id)
) ENGINE=InnoDB COMMENT='Modelo de veículo pertencente a exatamente um grupo';

CREATE TABLE filial_grupo_cota (
    filial_id BIGINT UNSIGNED NOT NULL COMMENT 'Filial da cota',
    grupo_carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Grupo da cota',
    cota INT UNSIGNED NOT NULL COMMENT 'Quantidade alvo definida pela empresa',
    PRIMARY KEY (filial_id, grupo_carro_id),
    CONSTRAINT fk_cota_filial FOREIGN KEY (filial_id) REFERENCES filial (id),
    CONSTRAINT fk_cota_grupo FOREIGN KEY (grupo_carro_id) REFERENCES grupo_carro (id)
) ENGINE=InnoDB COMMENT='Cota definida para um grupo em uma filial';

CREATE TABLE locadora_externa (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    nome VARCHAR(150) NOT NULL COMMENT 'Razão ou nome comercial',
    cnpj CHAR(14) NULL COMMENT 'Documento, quando aplicável',
    PRIMARY KEY (id),
    CONSTRAINT uk_locadora_externa_cnpj UNIQUE (cnpj)
) ENGINE=InnoDB COMMENT='Empresa concorrente da qual se pode obter um veículo excepcionalmente';

CREATE TABLE carro (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    modelo_carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Modelo e, por consequência, grupo',
    placa VARCHAR(20) NULL COMMENT 'Identificação do veículo',
    chassi VARCHAR(32) NULL COMMENT 'Identificação de fabricação',
    origem ENUM('PROPRIO','CONCORRENTE') NOT NULL COMMENT 'Classificação do veículo',
    filial_proprietaria_id BIGINT UNSIGNED NULL COMMENT 'Filial proprietária, quando o veículo é próprio',
    filial_presenca_id BIGINT UNSIGNED NULL COMMENT 'Filial onde está fisicamente presente; nulo em trânsito ou locação',
    quilometragem_atual INT UNSIGNED NOT NULL DEFAULT 0 COMMENT 'Última leitura consolidada',
    status ENUM('DISPONIVEL','RESERVADO','LOCADO','EM_TRANSFERENCIA','EM_MANUTENCAO','INDISPONIVEL','VENDIDO') NOT NULL DEFAULT 'DISPONIVEL' COMMENT 'Situação operacional atual',
    PRIMARY KEY (id),
    CONSTRAINT uk_carro_placa UNIQUE (placa),
    CONSTRAINT uk_carro_chassi UNIQUE (chassi),
    CONSTRAINT fk_carro_modelo FOREIGN KEY (modelo_carro_id) REFERENCES modelo_carro (id),
    CONSTRAINT fk_carro_filial_proprietaria FOREIGN KEY (filial_proprietaria_id) REFERENCES filial (id),
    CONSTRAINT fk_carro_filial_presenca FOREIGN KEY (filial_presenca_id) REFERENCES filial (id),
    CONSTRAINT ck_carro_origem CHECK ((origem = 'PROPRIO' AND filial_proprietaria_id IS NOT NULL)
                                   OR (origem = 'CONCORRENTE' AND filial_proprietaria_id IS NULL))
) ENGINE=InnoDB COMMENT='Veículo conhecido pelo sistema, próprio ou obtido de concorrente';

CREATE TABLE cliente (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    nome VARCHAR(150) NOT NULL COMMENT 'Nome do cliente',
    cpf CHAR(11) NULL COMMENT 'Documento brasileiro, quando aplicável',
    data_nascimento DATE NOT NULL COMMENT 'Data para verificar idade',
    email VARCHAR(254) NULL COMMENT 'Contato eletrônico',
    telefone VARCHAR(20) NULL COMMENT 'Contato telefônico para extensão e aviso de atraso [AJUSTE]',
    PRIMARY KEY (id),
    CONSTRAINT uk_cliente_cpf UNIQUE (cpf)
) ENGINE=InnoDB COMMENT='Pessoa que pode reservar, dirigir e pagar uma locação';

CREATE TABLE habilitacao (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    cliente_id BIGINT UNSIGNED NOT NULL COMMENT 'Titular da habilitação',
    numero VARCHAR(40) NOT NULL COMMENT 'Número do documento',
    categoria VARCHAR(15) NULL COMMENT 'Categoria de habilitação',
    data_primeira_habilitacao DATE NOT NULL COMMENT 'Data para aferir um ano de licença',
    data_validade DATE NOT NULL COMMENT 'Fim da validade',
    pais_emissor VARCHAR(80) NOT NULL COMMENT 'País emissor',
    PRIMARY KEY (id),
    CONSTRAINT uk_habilitacao_pais_numero UNIQUE (pais_emissor, numero),
    CONSTRAINT fk_habilitacao_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id)
) ENGINE=InnoDB COMMENT='Documento de direção de um cliente';

CREATE TABLE cartao_credito (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    cliente_id BIGINT UNSIGNED NOT NULL COMMENT 'Titular do cartão',
    token_referencia VARCHAR(180) NOT NULL COMMENT 'Token do provedor; nunca o número integral do cartão',
    ultimos_quatro CHAR(4) NOT NULL COMMENT 'Quatro dígitos para identificação',
    bandeira VARCHAR(30) NULL COMMENT 'Bandeira',
    validade_mes TINYINT UNSIGNED NOT NULL COMMENT 'Mês de vencimento',
    validade_ano SMALLINT UNSIGNED NOT NULL COMMENT 'Ano de vencimento',
    PRIMARY KEY (id),
    CONSTRAINT uk_cartao_credito_token UNIQUE (token_referencia),
    CONSTRAINT fk_cartao_credito_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id),
    CONSTRAINT ck_cartao_credito_mes CHECK (validade_mes BETWEEN 1 AND 12)
) ENGINE=InnoDB COMMENT='Referência segura ao cartão de um cliente';

CREATE TABLE seguro_motorista (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    cliente_id BIGINT UNSIGNED NOT NULL COMMENT 'Motorista segurado',
    seguradora VARCHAR(120) NOT NULL COMMENT 'Companhia de seguros',
    numero_apolice VARCHAR(60) NOT NULL COMMENT 'Número da apólice',
    paises_cobertos VARCHAR(250) NOT NULL COMMENT 'Países cobertos, separados por vírgula',
    data_validade DATE NOT NULL COMMENT 'Fim da vigência',
    PRIMARY KEY (id),
    CONSTRAINT uk_seguro_motorista_apolice UNIQUE (seguradora, numero_apolice),
    CONSTRAINT fk_seguro_motorista_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id)
) ENGINE=InnoDB COMMENT='Apólice de seguro do motorista autorizado [AJUSTE]';

CREATE TABLE lista_negra (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    cliente_id BIGINT UNSIGNED NOT NULL COMMENT 'Cliente impedido',
    motivo VARCHAR(500) NOT NULL COMMENT 'Justificativa do impedimento',
    data_inclusao DATETIME NOT NULL COMMENT 'Início da restrição',
    data_remocao DATETIME NULL COMMENT 'Término, quando removida',
    PRIMARY KEY (id),
    CONSTRAINT fk_lista_negra_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id),
    CONSTRAINT ck_lista_negra_datas CHECK (data_remocao IS NULL OR data_remocao >= data_inclusao)
) ENGINE=InnoDB COMMENT='Registro histórico de impedimento de um cliente';

-- -----------------------------------------------------------------------------
-- Reservas, locações e contratos
-- -----------------------------------------------------------------------------

CREATE TABLE reserva (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    cliente_id BIGINT UNSIGNED NOT NULL COMMENT 'Cliente solicitante',
    filial_retirada_id BIGINT UNSIGNED NOT NULL COMMENT 'Filial prevista para retirada',
    filial_devolucao_prevista_id BIGINT UNSIGNED NOT NULL COMMENT 'Filial prevista para devolução',
    grupo_carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Grupo solicitado; A quando omitido',
    modelo_carro_id BIGINT UNSIGNED NULL COMMENT 'Preferência opcional de modelo',
    retirada_prevista DATETIME NOT NULL COMMENT 'Horário combinado de coleta',
    devolucao_prevista DATETIME NOT NULL COMMENT 'Horário previsto de retorno',
    garantida_cartao BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'Indica reserva garantida por cartão',
    status ENUM('PENDENTE','CONFIRMADA','ALOCADA','ATENDIDA','CANCELADA','NAO_COMPARECEU') NOT NULL DEFAULT 'PENDENTE' COMMENT 'Estado da reserva',
    criada_em DATETIME NOT NULL COMMENT 'Registro do pedido',
    PRIMARY KEY (id),
    CONSTRAINT fk_reserva_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id),
    CONSTRAINT fk_reserva_filial_retirada FOREIGN KEY (filial_retirada_id) REFERENCES filial (id),
    CONSTRAINT fk_reserva_filial_devolucao FOREIGN KEY (filial_devolucao_prevista_id) REFERENCES filial (id),
    CONSTRAINT fk_reserva_grupo FOREIGN KEY (grupo_carro_id) REFERENCES grupo_carro (id),
    CONSTRAINT fk_reserva_modelo FOREIGN KEY (modelo_carro_id) REFERENCES modelo_carro (id),
    CONSTRAINT ck_reserva_periodo CHECK (devolucao_prevista > retirada_prevista)
) ENGINE=InnoDB COMMENT='Pedido antecipado por grupo e modelo opcional, sem carro fixo';

CREATE TABLE alocacao_reserva (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    reserva_id BIGINT UNSIGNED NOT NULL COMMENT 'Pedido atendido',
    carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Carro selecionado',
    funcionario_id BIGINT UNSIGNED NULL COMMENT 'Responsável pela decisão',
    tipo ENUM('NORMAL','UPGRADE','DOWNGRADE','OUTRA_FILIAL','EXCECAO') NOT NULL COMMENT 'Forma de atendimento',
    status ENUM('ATIVA','SUBSTITUIDA','CANCELADA') NOT NULL DEFAULT 'ATIVA' COMMENT 'Estado da escolha',
    alocada_em DATETIME NOT NULL COMMENT 'Momento da decisão',
    PRIMARY KEY (id),
    CONSTRAINT uk_alocacao_reserva UNIQUE (reserva_id, carro_id, alocada_em),
    CONSTRAINT fk_alocacao_reserva FOREIGN KEY (reserva_id) REFERENCES reserva (id),
    CONSTRAINT fk_alocacao_carro FOREIGN KEY (carro_id) REFERENCES carro (id),
    CONSTRAINT fk_alocacao_funcionario FOREIGN KEY (funcionario_id) REFERENCES funcionario (id)
) ENGINE=InnoDB COMMENT='Histórico da escolha de um carro para atender uma reserva';

CREATE TABLE locacao (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    reserva_id BIGINT UNSIGNED NULL COMMENT 'Reserva de origem; nulo para aluguel imediato',
    carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Veículo entregue',
    filial_retirada_id BIGINT UNSIGNED NOT NULL COMMENT 'Filial da entrega',
    filial_devolucao_prevista_id BIGINT UNSIGNED NOT NULL COMMENT 'Local combinado de retorno',
    filial_devolucao_real_id BIGINT UNSIGNED NULL COMMENT 'Local efetivo de retorno',
    retirada_prevista DATETIME NOT NULL COMMENT 'Início previsto',
    retirada_real DATETIME NULL COMMENT 'Entrega efetiva',
    devolucao_prevista DATETIME NOT NULL COMMENT 'Fim previsto, atualizado após extensão aceita',
    devolucao_real DATETIME NULL COMMENT 'Retorno efetivo',
    km_saida INT UNSIGNED NULL COMMENT 'Leitura na entrega',
    km_retorno INT UNSIGNED NULL COMMENT 'Leitura na devolução',
    status ENUM('PROGRAMADA','EM_ANDAMENTO','ENCERRADA','CANCELADA') NOT NULL DEFAULT 'PROGRAMADA' COMMENT 'Estado operacional',
    PRIMARY KEY (id),
    CONSTRAINT uk_locacao_reserva UNIQUE (reserva_id),
    CONSTRAINT fk_locacao_reserva FOREIGN KEY (reserva_id) REFERENCES reserva (id),
    CONSTRAINT fk_locacao_carro FOREIGN KEY (carro_id) REFERENCES carro (id),
    CONSTRAINT fk_locacao_filial_retirada FOREIGN KEY (filial_retirada_id) REFERENCES filial (id),
    CONSTRAINT fk_locacao_filial_devolucao_prevista FOREIGN KEY (filial_devolucao_prevista_id) REFERENCES filial (id),
    CONSTRAINT fk_locacao_filial_devolucao_real FOREIGN KEY (filial_devolucao_real_id) REFERENCES filial (id),
    CONSTRAINT ck_locacao_periodo CHECK (devolucao_prevista > retirada_prevista),
    CONSTRAINT ck_locacao_km CHECK (km_retorno IS NULL OR km_saida IS NULL OR km_retorno >= km_saida)
) ENGINE=InnoDB COMMENT='Uso efetivo de um carro, com ou sem reserva prévia';

CREATE TABLE contrato (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    locacao_id BIGINT UNSIGNED NOT NULL COMMENT 'Locação coberta pelo contrato',
    cliente_principal_id BIGINT UNSIGNED NOT NULL COMMENT 'Motorista principal e signatário',
    cartao_garantia_id BIGINT UNSIGNED NOT NULL COMMENT 'Cartão de um motorista autorizado',
    assinado_em DATETIME NULL COMMENT 'Momento da assinatura',
    valor_estimado DECIMAL(12,2) NOT NULL COMMENT 'Custo estimado para a pré-autorização',
    status ENUM('PENDENTE','ASSINADO','CANCELADO') NOT NULL DEFAULT 'PENDENTE' COMMENT 'Estado contratual',
    PRIMARY KEY (id),
    CONSTRAINT uk_contrato_locacao UNIQUE (locacao_id),
    CONSTRAINT fk_contrato_locacao FOREIGN KEY (locacao_id) REFERENCES locacao (id),
    CONSTRAINT fk_contrato_cliente FOREIGN KEY (cliente_principal_id) REFERENCES cliente (id),
    CONSTRAINT fk_contrato_cartao FOREIGN KEY (cartao_garantia_id) REFERENCES cartao_credito (id),
    CONSTRAINT ck_contrato_valor CHECK (valor_estimado >= 0)
) ENGINE=InnoDB COMMENT='Instrumento da locação, com motorista principal e cartão garantidor';

CREATE TABLE assinatura_autorizacao_locacao (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    locacao_id BIGINT UNSIGNED NOT NULL COMMENT 'Locação autorizada',
    cliente_id BIGINT UNSIGNED NOT NULL COMMENT 'Motorista autorizado',
    assinado_em DATETIME NOT NULL COMMENT 'Data da assinatura',
    tipo ENUM('PRINCIPAL','ADICIONAL') NOT NULL COMMENT 'Papel do motorista',
    PRIMARY KEY (id),
    CONSTRAINT uk_assinatura_locacao_cliente UNIQUE (locacao_id, cliente_id),
    CONSTRAINT fk_assinatura_locacao FOREIGN KEY (locacao_id) REFERENCES locacao (id),
    CONSTRAINT fk_assinatura_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id)
) ENGINE=InnoDB COMMENT='Vínculo assinado de cada motorista autorizado com uma locação, inclusive o principal';

CREATE TABLE pre_autorizacao_credito (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    contrato_id BIGINT UNSIGNED NOT NULL COMMENT 'Contrato garantido',
    cartao_credito_id BIGINT UNSIGNED NOT NULL COMMENT 'Cartão utilizado na autorização',
    valor DECIMAL(12,2) NOT NULL COMMENT 'Valor reservado',
    status ENUM('SOLICITADA','AUTORIZADA','NEGADA','CANCELADA','CAPTURADA') NOT NULL COMMENT 'Resultado da operação',
    solicitada_em DATETIME NOT NULL COMMENT 'Momento do pedido',
    codigo_referencia VARCHAR(100) NULL COMMENT 'Identificação no provedor',
    PRIMARY KEY (id),
    CONSTRAINT uk_pre_autorizacao_codigo UNIQUE (codigo_referencia),
    CONSTRAINT fk_pre_autorizacao_contrato FOREIGN KEY (contrato_id) REFERENCES contrato (id),
    CONSTRAINT fk_pre_autorizacao_cartao FOREIGN KEY (cartao_credito_id) REFERENCES cartao_credito (id),
    CONSTRAINT ck_pre_autorizacao_valor CHECK (valor >= 0)
) ENGINE=InnoDB COMMENT='Reserva de crédito efetuada antes de liberar o carro';

CREATE TABLE solicitacao_extensao_locacao (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    locacao_id BIGINT UNSIGNED NOT NULL COMMENT 'Locação afetada',
    devolucao_anterior DATETIME NOT NULL COMMENT 'Prazo vigente antes da decisão',
    devolucao_solicitada DATETIME NOT NULL COMMENT 'Novo prazo pedido',
    solicitada_em DATETIME NOT NULL COMMENT 'Hora do contato',
    decidida_em DATETIME NULL COMMENT 'Hora da decisão',
    status ENUM('PENDENTE','APROVADA','RECUSADA') NOT NULL DEFAULT 'PENDENTE' COMMENT 'Resultado',
    motivo_recusa VARCHAR(500) NULL COMMENT 'Justificativa se recusada',
    PRIMARY KEY (id),
    CONSTRAINT fk_extensao_locacao FOREIGN KEY (locacao_id) REFERENCES locacao (id),
    CONSTRAINT ck_extensao_prazo CHECK (devolucao_solicitada > devolucao_anterior)
) ENGINE=InnoDB COMMENT='Pedido de ampliação do prazo da locação e sua decisão';

CREATE TABLE ocorrencia_cliente (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    cliente_id BIGINT UNSIGNED NOT NULL COMMENT 'Cliente envolvido',
    locacao_id BIGINT UNSIGNED NULL COMMENT 'Locação associada, quando houver',
    tipo ENUM('ACIDENTE','PAGAMENTO','OUTRA','NAO_COMPARECIMENTO','NOTIFICACAO_ATRASO','ACIONAMENTO_SEGURADORA_POLICIA') NOT NULL COMMENT 'Classe da ocorrência [AJUSTE: novos tipos]',
    descricao VARCHAR(1000) NOT NULL COMMENT 'Descrição do fato',
    data_hora DATETIME NOT NULL COMMENT 'Momento da ocorrência',
    PRIMARY KEY (id),
    CONSTRAINT fk_ocorrencia_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id),
    CONSTRAINT fk_ocorrencia_locacao FOREIGN KEY (locacao_id) REFERENCES locacao (id)
) ENGINE=InnoDB COMMENT='Histórico de acidentes, problemas financeiros e outros incidentes';

-- -----------------------------------------------------------------------------
-- Manutenção
-- -----------------------------------------------------------------------------

CREATE TABLE estacao_servico (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    nome VARCHAR(150) NOT NULL COMMENT 'Nome da estação',
    ativa BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'Disponibilidade',
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='Local que executa revisão ou reparo de veículos';

CREATE TABLE estacao_servico_filial (
    estacao_servico_id BIGINT UNSIGNED NOT NULL COMMENT 'Estação prestadora',
    filial_id BIGINT UNSIGNED NOT NULL COMMENT 'Filial atendida',
    PRIMARY KEY (estacao_servico_id, filial_id),
    CONSTRAINT fk_estacao_filial_estacao FOREIGN KEY (estacao_servico_id) REFERENCES estacao_servico (id),
    CONSTRAINT fk_estacao_filial_filial FOREIGN KEY (filial_id) REFERENCES filial (id)
) ENGINE=InnoDB COMMENT='Associação entre estação e filiais que ela atende';

CREATE TABLE manutencao (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Carro em manutenção',
    estacao_servico_id BIGINT UNSIGNED NOT NULL COMMENT 'Unidade executora',
    tipo ENUM('REVISAO','CONSERTO') NOT NULL COMMENT 'Natureza do serviço',
    status ENUM('AGENDADA','EM_ANDAMENTO','CONCLUIDA','CANCELADA') NOT NULL DEFAULT 'AGENDADA' COMMENT 'Andamento',
    inicio_previsto DATETIME NOT NULL COMMENT 'Data e hora agendadas',
    fim_previsto DATETIME NOT NULL COMMENT 'Término estimado',
    inicio_real DATETIME NULL COMMENT 'Início efetivo',
    fim_real DATETIME NULL COMMENT 'Término efetivo',
    km_programado INT UNSIGNED NULL COMMENT 'Quilometragem alvo da revisão',
    km_execucao INT UNSIGNED NULL COMMENT 'Leitura ao concluir',
    PRIMARY KEY (id),
    CONSTRAINT fk_manutencao_carro FOREIGN KEY (carro_id) REFERENCES carro (id),
    CONSTRAINT fk_manutencao_estacao FOREIGN KEY (estacao_servico_id) REFERENCES estacao_servico (id),
    CONSTRAINT ck_manutencao_periodo CHECK (fim_previsto >= inicio_previsto)
) ENGINE=InnoDB COMMENT='Serviço programado ou realizado em um carro, inclusive revisão periódica';

-- -----------------------------------------------------------------------------
-- Movimentação de frota
-- -----------------------------------------------------------------------------

CREATE TABLE solicitacao_carro (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    filial_solicitante_id BIGINT UNSIGNED NOT NULL COMMENT 'Unidade que necessita dos carros',
    grupo_carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Grupo solicitado',
    gerente_id BIGINT UNSIGNED NOT NULL COMMENT 'Gerente responsável',
    quantidade INT UNSIGNED NOT NULL COMMENT 'Número solicitado',
    solicitada_em DATETIME NOT NULL COMMENT 'Momento do pedido',
    status ENUM('ABERTA','PARCIAL','ATENDIDA','CANCELADA') NOT NULL DEFAULT 'ABERTA' COMMENT 'Andamento',
    justificativa VARCHAR(500) NULL COMMENT 'Motivo da necessidade',
    PRIMARY KEY (id),
    CONSTRAINT fk_solicitacao_carro_filial FOREIGN KEY (filial_solicitante_id) REFERENCES filial (id),
    CONSTRAINT fk_solicitacao_carro_grupo FOREIGN KEY (grupo_carro_id) REFERENCES grupo_carro (id),
    CONSTRAINT fk_solicitacao_carro_gerente FOREIGN KEY (gerente_id) REFERENCES funcionario (id),
    CONSTRAINT ck_solicitacao_carro_quantidade CHECK (quantidade > 0)
) ENGINE=InnoDB COMMENT='Demanda de uma filial por carros de um grupo';

CREATE TABLE transferencia_carro (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Veículo movimentado',
    filial_origem_id BIGINT UNSIGNED NULL COMMENT 'Origem; nula em compra',
    filial_destino_id BIGINT UNSIGNED NOT NULL COMMENT 'Filial proprietária após o evento',
    tipo ENUM('ENTRE_FILIAIS','DEVOLUCAO_OUTRA_FILIAL','COMPRA') NOT NULL COMMENT 'Razão da mudança de propriedade',
    ocorrida_em DATETIME NOT NULL COMMENT 'Instante de transferência de propriedade',
    PRIMARY KEY (id),
    CONSTRAINT fk_transferencia_carro FOREIGN KEY (carro_id) REFERENCES carro (id),
    CONSTRAINT fk_transferencia_origem FOREIGN KEY (filial_origem_id) REFERENCES filial (id),
    CONSTRAINT fk_transferencia_destino FOREIGN KEY (filial_destino_id) REFERENCES filial (id),
    CONSTRAINT ck_transferencia_origem CHECK ((tipo = 'COMPRA' AND filial_origem_id IS NULL)
                                           OR (tipo <> 'COMPRA' AND filial_origem_id IS NOT NULL
                                               AND filial_origem_id <> filial_destino_id))
) ENGINE=InnoDB COMMENT='Evento de entrada ou mudança de propriedade entre filiais';

CREATE TABLE atendimento_solicitacao_carro (
    solicitacao_carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Pedido atendido',
    transferencia_carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Movimentação correspondente',
    PRIMARY KEY (solicitacao_carro_id, transferencia_carro_id),
    CONSTRAINT uk_atendimento_transferencia UNIQUE (transferencia_carro_id),
    CONSTRAINT fk_atendimento_solicitacao FOREIGN KEY (solicitacao_carro_id) REFERENCES solicitacao_carro (id),
    CONSTRAINT fk_atendimento_transferencia FOREIGN KEY (transferencia_carro_id) REFERENCES transferencia_carro (id)
) ENGINE=InnoDB COMMENT='Associação opcional entre uma solicitação e a transferência que a atendeu';

CREATE TABLE compra_carro (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Carro comprado',
    transferencia_carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Evento de entrada por compra',
    comprado_em DATE NOT NULL COMMENT 'Data da aquisição',
    valor DECIMAL(12,2) NOT NULL COMMENT 'Preço de aquisição',
    PRIMARY KEY (id),
    CONSTRAINT uk_compra_carro_carro UNIQUE (carro_id),
    CONSTRAINT uk_compra_carro_transferencia UNIQUE (transferencia_carro_id),
    CONSTRAINT fk_compra_carro_carro FOREIGN KEY (carro_id) REFERENCES carro (id),
    CONSTRAINT fk_compra_carro_transferencia FOREIGN KEY (transferencia_carro_id) REFERENCES transferencia_carro (id),
    CONSTRAINT ck_compra_carro_valor CHECK (valor >= 0)
) ENGINE=InnoDB COMMENT='Registro comercial da aquisição de um veículo próprio';

CREATE TABLE venda_carro (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Carro vendido',
    filial_id BIGINT UNSIGNED NOT NULL COMMENT 'Filial proprietária na venda',
    vendido_em DATE NOT NULL COMMENT 'Data da venda',
    quilometragem INT UNSIGNED NOT NULL COMMENT 'Leitura no ato da venda',
    valor DECIMAL(12,2) NOT NULL COMMENT 'Valor obtido',
    PRIMARY KEY (id),
    CONSTRAINT uk_venda_carro_carro UNIQUE (carro_id),
    CONSTRAINT fk_venda_carro_carro FOREIGN KEY (carro_id) REFERENCES carro (id),
    CONSTRAINT fk_venda_carro_filial FOREIGN KEY (filial_id) REFERENCES filial (id),
    CONSTRAINT ck_venda_carro_valor CHECK (valor >= 0)
) ENGINE=InnoDB COMMENT='Registro comercial da saída definitiva de um carro próprio';

CREATE TABLE locacao_carro_concorrente (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    locacao_id BIGINT UNSIGNED NOT NULL COMMENT 'Locação atendida pelo carro externo',
    carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Veículo do concorrente cadastrado em carro',
    locadora_externa_id BIGINT UNSIGNED NOT NULL COMMENT 'Empresa fornecedora',
    gerente_id BIGINT UNSIGNED NOT NULL COMMENT 'Gerente que autorizou',
    contratada_em DATETIME NOT NULL COMMENT 'Momento do acordo',
    valor DECIMAL(12,2) NULL COMMENT 'Custo contratado',
    PRIMARY KEY (id),
    CONSTRAINT uk_locacao_concorrente_locacao UNIQUE (locacao_id),
    CONSTRAINT fk_locacao_concorrente_locacao FOREIGN KEY (locacao_id) REFERENCES locacao (id),
    CONSTRAINT fk_locacao_concorrente_carro FOREIGN KEY (carro_id) REFERENCES carro (id),
    CONSTRAINT fk_locacao_concorrente_locadora FOREIGN KEY (locadora_externa_id) REFERENCES locadora_externa (id),
    CONSTRAINT fk_locacao_concorrente_gerente FOREIGN KEY (gerente_id) REFERENCES funcionario (id)
) ENGINE=InnoDB COMMENT='Contratação excepcional de um carro de locadora externa';

CREATE TABLE vistoria_carro (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    locacao_id BIGINT UNSIGNED NOT NULL COMMENT 'Locação vistoriada',
    carro_id BIGINT UNSIGNED NOT NULL COMMENT 'Veículo inspecionado',
    funcionario_id BIGINT UNSIGNED NOT NULL COMMENT 'Agente responsável',
    tipo ENUM('PRE_ENTREGA','DEVOLUCAO') NOT NULL COMMENT 'Momento da inspeção',
    realizada_em DATETIME NOT NULL COMMENT 'Data e hora da inspeção',
    condicoes TEXT NOT NULL COMMENT 'Pneus, freios, luzes, limpeza, combustível e danos',
    aprovada BOOLEAN NOT NULL COMMENT 'Resultado da vistoria',
    PRIMARY KEY (id),
    CONSTRAINT fk_vistoria_locacao FOREIGN KEY (locacao_id) REFERENCES locacao (id),
    CONSTRAINT fk_vistoria_carro FOREIGN KEY (carro_id) REFERENCES carro (id),
    CONSTRAINT fk_vistoria_funcionario FOREIGN KEY (funcionario_id) REFERENCES funcionario (id)
) ENGINE=InnoDB COMMENT='Inspeção do carro na entrega ou devolução, com registro de condição e danos';

-- -----------------------------------------------------------------------------
-- Programa de fidelidade
-- -----------------------------------------------------------------------------

CREATE TABLE programa_fidelidade (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    nome VARCHAR(100) NOT NULL COMMENT 'Nome do programa',
    locacoes_qualificacao SMALLINT UNSIGNED NOT NULL COMMENT 'Locações exigidas em um ano',
    pontos_por_real DECIMAL(10,4) NOT NULL COMMENT 'Taxa configurável de acúmulo',
    ativo BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'Programa vigente',
    PRIMARY KEY (id),
    CONSTRAINT uk_programa_fidelidade_nome UNIQUE (nome)
) ENGINE=InnoDB COMMENT='Definição do programa gratuito de pontos';

CREATE TABLE cliente_fidelidade (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    cliente_id BIGINT UNSIGNED NOT NULL COMMENT 'Participante',
    programa_fidelidade_id BIGINT UNSIGNED NOT NULL COMMENT 'Programa aplicável',
    qualificado_em DATETIME NOT NULL COMMENT 'Data da qualificação',
    status ENUM('ATIVO','SUSPENSO','ENCERRADO') NOT NULL DEFAULT 'ATIVO' COMMENT 'Situação do participante',
    PRIMARY KEY (id),
    CONSTRAINT uk_cliente_fidelidade UNIQUE (cliente_id, programa_fidelidade_id),
    CONSTRAINT fk_cliente_fidelidade_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id),
    CONSTRAINT fk_cliente_fidelidade_programa FOREIGN KEY (programa_fidelidade_id) REFERENCES programa_fidelidade (id)
) ENGINE=InnoDB COMMENT='Participação de um cliente qualificado no programa';

CREATE TABLE movimento_pontos (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    cliente_fidelidade_id BIGINT UNSIGNED NOT NULL COMMENT 'Conta de pontos',
    locacao_id BIGINT UNSIGNED NULL COMMENT 'Locação de origem ou de resgate',
    reserva_id BIGINT UNSIGNED NULL COMMENT 'Reserva da locação grátis, quando houver',
    tipo ENUM('GANHO','RESGATE','EXPIRACAO','AJUSTE') NOT NULL COMMENT 'Natureza da movimentação',
    pontos INT NOT NULL COMMENT 'Crédito positivo ou débito negativo',
    ocorrido_em DATETIME NOT NULL COMMENT 'Hora do evento',
    validade_em DATETIME NULL COMMENT 'Validade de um lote ganho',
    PRIMARY KEY (id),
    CONSTRAINT fk_movimento_cliente_fidelidade FOREIGN KEY (cliente_fidelidade_id) REFERENCES cliente_fidelidade (id),
    CONSTRAINT fk_movimento_locacao FOREIGN KEY (locacao_id) REFERENCES locacao (id),
    CONSTRAINT fk_movimento_reserva FOREIGN KEY (reserva_id) REFERENCES reserva (id),
    CONSTRAINT ck_movimento_pontos_nao_zero CHECK (pontos <> 0),
    CONSTRAINT ck_movimento_pontos_tipo CHECK ((tipo = 'GANHO' AND pontos > 0 AND validade_em IS NOT NULL)
                                            OR (tipo IN ('RESGATE','EXPIRACAO') AND pontos < 0)
                                            OR (tipo = 'AJUSTE'))
) ENGINE=InnoDB COMMENT='Livro razão de pontos ganhos, usados, expirados ou ajustados';

-- -----------------------------------------------------------------------------
-- Cobrança
-- -----------------------------------------------------------------------------

CREATE TABLE nota_fiscal (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    locacao_id BIGINT UNSIGNED NOT NULL COMMENT 'Locação faturada',
    numero VARCHAR(60) NULL COMMENT 'Identificação da nota',
    emitida_em DATETIME NULL COMMENT 'Momento da emissão',
    valor_total DECIMAL(12,2) NOT NULL COMMENT 'Soma dos itens da nota',
    status ENUM('RASCUNHO','EMITIDA','CANCELADA') NOT NULL DEFAULT 'RASCUNHO' COMMENT 'Situação do documento',
    PRIMARY KEY (id),
    CONSTRAINT uk_nota_fiscal_locacao UNIQUE (locacao_id),
    CONSTRAINT uk_nota_fiscal_numero UNIQUE (numero),
    CONSTRAINT fk_nota_fiscal_locacao FOREIGN KEY (locacao_id) REFERENCES locacao (id),
    CONSTRAINT ck_nota_fiscal_valor CHECK (valor_total >= 0)
) ENGINE=InnoDB COMMENT='Documento de cobrança consolidado para uma locação';

CREATE TABLE nota_fiscal_item (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    nota_fiscal_id BIGINT UNSIGNED NOT NULL COMMENT 'Nota que contém o item',
    tipo ENUM('DIARIA','ATRASO','RETORNO_FORA_PONTO','COMBUSTIVEL','DANO','SEGURO','IMPOSTO','OUTRO') NOT NULL COMMENT 'Classificação de cobrança',
    descricao VARCHAR(250) NOT NULL COMMENT 'Descrição legível',
    valor DECIMAL(12,2) NOT NULL COMMENT 'Valor cobrado',
    elegivel_pontos BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'Somente custo básico pode ser pago com pontos',
    PRIMARY KEY (id),
    CONSTRAINT fk_nota_fiscal_item_nota FOREIGN KEY (nota_fiscal_id) REFERENCES nota_fiscal (id),
    CONSTRAINT ck_nota_fiscal_item_valor CHECK (valor >= 0)
) ENGINE=InnoDB COMMENT='Parcela discriminada da cobrança de uma nota fiscal';

CREATE TABLE pagamento (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    nota_fiscal_id BIGINT UNSIGNED NOT NULL COMMENT 'Nota quitada',
    cliente_id BIGINT UNSIGNED NOT NULL COMMENT 'Pagador',
    cartao_credito_id BIGINT UNSIGNED NULL COMMENT 'Cartão usado, se pagamento por cartão',
    forma ENUM('DINHEIRO','CARTAO_CREDITO') NOT NULL COMMENT 'Meio de pagamento',
    valor DECIMAL(12,2) NOT NULL COMMENT 'Valor pago',
    pago_em DATETIME NOT NULL COMMENT 'Data e hora do pagamento',
    status ENUM('PENDENTE','CONFIRMADO','ESTORNADO') NOT NULL COMMENT 'Resultado financeiro',
    PRIMARY KEY (id),
    CONSTRAINT fk_pagamento_nota FOREIGN KEY (nota_fiscal_id) REFERENCES nota_fiscal (id),
    CONSTRAINT fk_pagamento_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id),
    CONSTRAINT fk_pagamento_cartao FOREIGN KEY (cartao_credito_id) REFERENCES cartao_credito (id),
    CONSTRAINT ck_pagamento_valor CHECK (valor > 0),
    CONSTRAINT ck_pagamento_forma CHECK ((forma = 'DINHEIRO' AND cartao_credito_id IS NULL)
                                      OR (forma = 'CARTAO_CREDITO' AND cartao_credito_id IS NOT NULL))
) ENGINE=InnoDB COMMENT='Operação financeira que aponta diretamente para a nota fiscal';

-- -----------------------------------------------------------------------------
-- Apoio [AJUSTE]
-- -----------------------------------------------------------------------------

CREATE TABLE parametro_sistema (
    chave VARCHAR(60) NOT NULL COMMENT 'Nome do parâmetro',
    valor VARCHAR(100) NOT NULL COMMENT 'Valor configurado',
    descricao VARCHAR(250) NOT NULL COMMENT 'Finalidade do parâmetro',
    PRIMARY KEY (chave)
) ENGINE=InnoDB COMMENT='Valores de regra de negócio configuráveis [AJUSTE]';

CREATE TABLE auditoria (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Identificador da linha',
    funcionario_id BIGINT UNSIGNED NULL COMMENT 'Usuário responsável; nulo para rotinas do sistema',
    operacao VARCHAR(60) NOT NULL COMMENT 'Operação realizada',
    entidade VARCHAR(60) NOT NULL COMMENT 'Tabela afetada',
    entidade_id BIGINT UNSIGNED NULL COMMENT 'Linha afetada',
    detalhe VARCHAR(1000) NULL COMMENT 'Informações complementares',
    realizada_em DATETIME NOT NULL COMMENT 'Data e hora da operação',
    PRIMARY KEY (id),
    CONSTRAINT fk_auditoria_funcionario FOREIGN KEY (funcionario_id) REFERENCES funcionario (id)
) ENGINE=InnoDB COMMENT='Registro das operações relevantes realizadas no sistema [AJUSTE]';
