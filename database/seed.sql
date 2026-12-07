-- =============================================================================
-- Você Aluga - Dados de exemplo
-- As datas são relativas ao momento da carga para que os cenários de
-- demonstração (retirada hoje, alocação de amanhã, atrasos) estejam sempre válidos.
-- Todos os funcionários usam a senha 123456.
-- =============================================================================

SET NAMES utf8mb4;
USE voce_aluga;
SET @agora = NOW();
SET @hoje = CURDATE();

INSERT INTO parametro_sistema (chave, valor, descricao) VALUES
('TAXA_RETORNO_FORA_PONTO', '150.00', 'Taxa por devolução em filial diferente da filial de retirada (RN28)'),
('ALIQUOTA_IMPOSTO', '0.05', 'Alíquota de imposto sobre a locação, em fração'),
('TOLERANCIA_NAO_COMPARECIMENTO_MIN', '90', 'Minutos de tolerância para retirada sem garantia (RF39)'),
('LIMITE_ATRASO_HORARIO_HORAS', '6', 'Horas de atraso cobradas por hora antes de cobrar o dia (RN12)'),
('ANTECEDENCIA_LOCACAO_GRATUITA_DIAS', '14', 'Antecedência mínima para locação gratuita com pontos (RN22)'),
('VALIDADE_PONTOS_ANOS', '3', 'Anos de validade dos pontos ganhos (RN24)'),
('VALOR_RESGATE_PONTO', '0.10', 'Valor em reais de cada ponto resgatado'),
('PERCENTUAL_RESERVA_IMEDIATA', '10', 'Percentual da cota reservado para locação imediata (RN03)'),
('IDADE_MINIMA_MOTORISTA', '25', 'Idade que o motorista deve superar (RN17)'),
('TEMPO_MINIMO_HABILITACAO_ANOS', '1', 'Anos mínimos de habilitação (RN17)'),
('DIAS_ATRASO_ACIONAMENTO', '3', 'Dias de atraso para acionar seguradora e polícia (RN40)'),
('REVISAO_INTERVALO_MESES', '3', 'Meses entre revisões (RN29)'),
('REVISAO_INTERVALO_KM', '10000', 'Quilômetros entre revisões (RN29)'),
('TOLERANCIA_ATRASO_REVISAO_PERCENTUAL', '10', 'Tolerância para adiar revisão em falta de carros (RN30)'),
('VENDA_IDADE_MESES', '12', 'Meses de uso para venda (RN32)'),
('VENDA_KM', '40000', 'Quilometragem para venda (RN32)'),
('MARGEM_COTA_PERCENTUAL', '10', 'Margem tolerada entre estoque e cota (RN33)'),
('HORAS_PREPARO_TRANSFERENCIA', '6', 'Horas para preparar carro vindo de outra filial (RN08)');

INSERT INTO filial (id, nome, cidade, pais, ativa) VALUES
(1, 'Rio Centro', 'Rio de Janeiro', 'Brasil', TRUE),
(2, 'Rio Barra', 'Rio de Janeiro', 'Brasil', TRUE),
(3, 'São Paulo Paulista', 'São Paulo', 'Brasil', TRUE);

INSERT INTO funcionario (id, filial_id, nome, papel, ativo, login, senha_hash) VALUES
(1, 1, 'Patrícia Moura', 'GERENTE', TRUE, 'gerente.centro', 'f2a74de452e6b438$74a53fdd51a2348f148819322840c9aac1f258a104ae87f5203cf0c528ce35ad'),
(2, 1, 'Rafael Torres', 'AGENTE', TRUE, 'agente.centro', '6513270e269e0d37$19c6c9614db960b091ba97a6ff50ae837c116088934c7920e0a50c555ba3b836'),
(3, 1, 'Sabrina Lopes', 'AGENTE', TRUE, 'agente.centro2', '0c5c7fd0a6a3a450$e10020746ba09e133be9f94ffd486203e964359d28bdd3d1198f80549cf6c22b'),
(4, 2, 'Otávio Reis', 'GERENTE', TRUE, 'gerente.barra', 'd23f0824128b2f33$5e9f4768fa0ec8c2a65e37040cc83857f3a8130373dc78353f4fedcb7362dba9'),
(5, 2, 'Tânia Rezende', 'AGENTE', TRUE, 'agente.barra', '1818e811892f902b$a7c38df6f65c663c74cac026df4a6ff3ae41c5a595485d1fc8d4571bd56e7cbe'),
(6, 2, 'Vítor Campos', 'AGENTE', TRUE, 'agente.barra2', '9531985d5d9dc9f8$c26025d291f9a08ccfb42d3a5f1e80b670dd039ad1c6f9dde9df8ff57eff4dca'),
(7, 3, 'Mônica Prado', 'GERENTE', TRUE, 'gerente.sp', 'e8e25d940ed90475$659bb3392a4157b41784f4ca3411d86ef8712c39dc2f0875d18213baa516d7be'),
(8, 3, 'Nelson Aguiar', 'AGENTE', TRUE, 'agente.sp', '36f675cc81e74ef5$610ffceac90b72d6d3c69ba1bb8b8c4dd1a49ff5a48b210b378774fca5d9cf30'),
(9, 3, 'Paula Siqueira', 'AGENTE', TRUE, 'agente.sp2', '1600a35a099950d8$55bf0bd4132a2c5641152a30d50bca02d29a4887f07c963349dc82db449b62cf');

INSERT INTO grupo_carro (id, codigo, ordem_upgrade, descricao, tarifa_diaria, tarifa_hora) VALUES
(1, 'A', 1, 'Econômico', 120.00, 20.00),
(2, 'B', 2, 'Compacto', 150.00, 25.00),
(3, 'C', 3, 'Sedã médio', 190.00, 32.00),
(4, 'D', 4, 'SUV', 260.00, 45.00),
(5, 'E', 5, 'Executivo', 380.00, 65.00);

INSERT INTO modelo_carro (id, grupo_carro_id, nome, compra_autorizada) VALUES
(1, 1, 'Fiat Mobi', TRUE),
(2, 1, 'Renault Kwid', TRUE),
(3, 2, 'Hyundai HB20', TRUE),
(4, 2, 'Chevrolet Onix', TRUE),
(5, 3, 'Toyota Corolla', TRUE),
(6, 3, 'Honda Civic', TRUE),
(7, 4, 'Jeep Compass', TRUE),
(8, 4, 'Hyundai Creta', TRUE),
(9, 5, 'BMW 320i', TRUE),
(10, 5, 'Mercedes-Benz C200', TRUE),
(11, 1, 'Fiat Uno', FALSE);

INSERT INTO filial_grupo_cota (filial_id, grupo_carro_id, cota) VALUES
(1, 1, 4),
(1, 2, 3),
(1, 3, 2),
(1, 4, 2),
(1, 5, 1),
(2, 1, 2),
(2, 2, 2),
(2, 3, 1),
(2, 4, 2),
(2, 5, 1),
(3, 1, 3),
(3, 2, 2),
(3, 3, 2),
(3, 4, 1),
(3, 5, 1);

INSERT INTO locadora_externa (id, nome, cnpj) VALUES
(1, 'Rival Locadora de Veículos', '12345678000190'),
(2, 'Movida Parceira', NULL);

INSERT INTO estacao_servico (id, nome, ativa) VALUES
(1, 'Auto Center Centro', TRUE),
(2, 'Oficina Paulista', TRUE);

INSERT INTO estacao_servico_filial (estacao_servico_id, filial_id) VALUES
(1, 1), (1, 2), (2, 3);

INSERT INTO carro (id, modelo_carro_id, placa, chassi, origem, filial_proprietaria_id, filial_presenca_id, quilometragem_atual, status) VALUES
(1, 1, 'RIO1A01', '9BW0001XYZ007919', 'PROPRIO', 1, 1, 8000, 'DISPONIVEL'),
(2, 2, 'RIO1A02', '9BW0002XYZ015838', 'PROPRIO', 1, 1, 15000, 'DISPONIVEL'),
(3, 1, 'RIO1A03', '9BW0003XYZ023757', 'PROPRIO', 1, 1, 3000, 'RESERVADO'),
(4, 3, 'RIO1B01', '9BW0004XYZ031676', 'PROPRIO', 1, 1, 12000, 'DISPONIVEL'),
(5, 4, 'RIO1B02', '9BW0005XYZ039595', 'PROPRIO', 1, 1, 9500, 'DISPONIVEL'),
(6, 5, 'RIO1C01', '9BW0006XYZ047514', 'PROPRIO', 1, 1, 22000, 'DISPONIVEL'),
(7, 6, 'RIO1C02', '9BW0007XYZ055433', 'PROPRIO', 1, 1, 41000, 'DISPONIVEL'),
(8, 7, 'RIO1D01', '9BW0008XYZ063352', 'PROPRIO', 1, 1, 5000, 'DISPONIVEL'),
(9, 8, 'RIO1D02', '9BW0009XYZ071271', 'PROPRIO', 1, NULL, 17500, 'LOCADO'),
(10, 9, 'RIO1E01', '9BW0010XYZ079190', 'PROPRIO', 1, 1, 7000, 'DISPONIVEL'),
(11, 3, 'RIO1B03', '9BW0011XYZ087109', 'PROPRIO', 1, NULL, 30000, 'LOCADO'),
(12, 1, 'RIO1A04', '9BW0012XYZ095028', 'PROPRIO', 1, 1, 25000, 'RESERVADO'),
(13, 1, 'BAR2A01', '9BW0013XYZ102947', 'PROPRIO', 2, 2, 11000, 'DISPONIVEL'),
(14, 2, 'BAR2A02', '9BW0014XYZ110866', 'PROPRIO', 2, 2, 6000, 'DISPONIVEL'),
(15, 3, 'BAR2B01', '9BW0015XYZ118785', 'PROPRIO', 2, 2, 14000, 'DISPONIVEL'),
(16, 4, 'BAR2B02', '9BW0016XYZ126704', 'PROPRIO', 2, 2, 2000, 'DISPONIVEL'),
(17, 5, 'BAR2C01', '9BW0017XYZ134623', 'PROPRIO', 2, 2, 16000, 'DISPONIVEL'),
(18, 7, 'BAR2D01', '9BW0018XYZ142542', 'PROPRIO', 2, 2, 9000, 'DISPONIVEL'),
(19, 8, 'BAR2D02', '9BW0019XYZ150461', 'PROPRIO', 2, 2, 27000, 'EM_MANUTENCAO'),
(20, 10, 'BAR2E01', '9BW0020XYZ158380', 'PROPRIO', 2, 2, 4000, 'DISPONIVEL'),
(21, 1, 'SAO3A01', '9BW0021XYZ166299', 'PROPRIO', 3, 3, 9000, 'DISPONIVEL'),
(22, 3, 'SAO3B01', '9BW0022XYZ174218', 'PROPRIO', 3, 3, 13000, 'DISPONIVEL'),
(23, 4, 'SAO3B02', '9BW0023XYZ182137', 'PROPRIO', 3, 3, 35000, 'DISPONIVEL'),
(24, 6, 'SAO3C01', '9BW0024XYZ190056', 'PROPRIO', 3, 3, 12000, 'DISPONIVEL'),
(25, 8, 'SAO3D01', '9BW0025XYZ197975', 'PROPRIO', 3, 3, 8000, 'DISPONIVEL'),
(26, 9, 'SAO3E01', '9BW0026XYZ205894', 'PROPRIO', 3, 3, 10000, 'DISPONIVEL'),
(27, 2, 'SAO3A02', '9BW0027XYZ213813', 'PROPRIO', 3, 3, 39000, 'DISPONIVEL'),
(28, 5, 'SAO3C02', '9BW0028XYZ221732', 'PROPRIO', 3, 3, 5000, 'DISPONIVEL');

INSERT INTO transferencia_carro (id, carro_id, filial_origem_id, filial_destino_id, tipo, ocorrida_em) VALUES
(1, 1, NULL, 1, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 5 MONTH, '09:00:00')),
(2, 2, NULL, 1, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 8 MONTH, '09:00:00')),
(3, 3, NULL, 1, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 2 MONTH, '09:00:00')),
(4, 4, NULL, 1, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 6 MONTH, '09:00:00')),
(5, 5, NULL, 1, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 4 MONTH, '09:00:00')),
(6, 6, NULL, 1, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 9 MONTH, '09:00:00')),
(7, 7, NULL, 1, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 14 MONTH, '09:00:00')),
(8, 8, NULL, 1, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 3 MONTH, '09:00:00')),
(9, 9, NULL, 1, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 7 MONTH, '09:00:00')),
(10, 10, NULL, 1, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 4 MONTH, '09:00:00')),
(11, 11, NULL, 1, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 10 MONTH, '09:00:00')),
(12, 12, NULL, 1, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 11 MONTH, '09:00:00')),
(13, 13, NULL, 2, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 6 MONTH, '09:00:00')),
(14, 14, NULL, 2, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 3 MONTH, '09:00:00')),
(15, 15, NULL, 2, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 7 MONTH, '09:00:00')),
(16, 16, NULL, 2, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 1 MONTH, '09:00:00')),
(17, 17, NULL, 2, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 6 MONTH, '09:00:00')),
(18, 18, NULL, 2, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 4 MONTH, '09:00:00')),
(19, 19, NULL, 2, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 9 MONTH, '09:00:00')),
(20, 20, NULL, 2, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 2 MONTH, '09:00:00')),
(21, 21, NULL, 3, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 5 MONTH, '09:00:00')),
(22, 22, NULL, 3, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 6 MONTH, '09:00:00')),
(23, 23, NULL, 3, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 11 MONTH, '09:00:00')),
(24, 24, NULL, 3, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 5 MONTH, '09:00:00')),
(25, 25, NULL, 3, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 3 MONTH, '09:00:00')),
(26, 26, NULL, 3, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 4 MONTH, '09:00:00')),
(27, 27, NULL, 3, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 15 MONTH, '09:00:00')),
(28, 28, NULL, 3, 'COMPRA', TIMESTAMP(@hoje - INTERVAL 2 MONTH, '09:00:00'));

INSERT INTO compra_carro (id, carro_id, transferencia_carro_id, comprado_em, valor) VALUES
(1, 1, 1, @hoje - INTERVAL 5 MONTH, 62000.00),
(2, 2, 2, @hoje - INTERVAL 8 MONTH, 64000.00),
(3, 3, 3, @hoje - INTERVAL 2 MONTH, 63000.00),
(4, 4, 4, @hoje - INTERVAL 6 MONTH, 85000.00),
(5, 5, 5, @hoje - INTERVAL 4 MONTH, 88000.00),
(6, 6, 6, @hoje - INTERVAL 9 MONTH, 145000.00),
(7, 7, 7, @hoje - INTERVAL 14 MONTH, 150000.00),
(8, 8, 8, @hoje - INTERVAL 3 MONTH, 190000.00),
(9, 9, 9, @hoje - INTERVAL 7 MONTH, 155000.00),
(10, 10, 10, @hoje - INTERVAL 4 MONTH, 290000.00),
(11, 11, 11, @hoje - INTERVAL 10 MONTH, 84000.00),
(12, 12, 12, @hoje - INTERVAL 11 MONTH, 61000.00),
(13, 13, 13, @hoje - INTERVAL 6 MONTH, 62000.00),
(14, 14, 14, @hoje - INTERVAL 3 MONTH, 64000.00),
(15, 15, 15, @hoje - INTERVAL 7 MONTH, 85000.00),
(16, 16, 16, @hoje - INTERVAL 1 MONTH, 88000.00),
(17, 17, 17, @hoje - INTERVAL 6 MONTH, 146000.00),
(18, 18, 18, @hoje - INTERVAL 4 MONTH, 191000.00),
(19, 19, 19, @hoje - INTERVAL 9 MONTH, 154000.00),
(20, 20, 20, @hoje - INTERVAL 2 MONTH, 310000.00),
(21, 21, 21, @hoje - INTERVAL 5 MONTH, 62000.00),
(22, 22, 22, @hoje - INTERVAL 6 MONTH, 85000.00),
(23, 23, 23, @hoje - INTERVAL 11 MONTH, 87000.00),
(24, 24, 24, @hoje - INTERVAL 5 MONTH, 151000.00),
(25, 25, 25, @hoje - INTERVAL 3 MONTH, 156000.00),
(26, 26, 26, @hoje - INTERVAL 4 MONTH, 292000.00),
(27, 27, 27, @hoje - INTERVAL 15 MONTH, 60000.00),
(28, 28, 28, @hoje - INTERVAL 2 MONTH, 147000.00);

INSERT INTO manutencao (id, carro_id, estacao_servico_id, tipo, status, inicio_previsto, fim_previsto, inicio_real, fim_real, km_programado, km_execucao) VALUES
(1, 5, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 80 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 80 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 80 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 80 DAY, '16:00:00'), 500, 500),
(2, 6, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 100 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 100 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 100 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 100 DAY, '15:00:00'), 20000, 20000),
(3, 19, 1, 'CONSERTO', 'EM_ANDAMENTO', TIMESTAMP(@hoje - INTERVAL 1 DAY, '08:00:00'), TIMESTAMP(@hoje + INTERVAL 2 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 1 DAY, '08:30:00'), NULL, NULL, NULL),
(5, 1, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 40 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 40 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 40 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 40 DAY, '16:00:00'), 6500, 6500),
(6, 2, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 25 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 25 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 25 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 25 DAY, '16:00:00'), 13000, 13000),
(7, 3, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 30 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 30 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 30 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 30 DAY, '16:00:00'), 1500, 1500),
(8, 4, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 50 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 50 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 50 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 50 DAY, '16:00:00'), 9000, 9000),
(9, 8, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 20 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 20 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 20 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 20 DAY, '16:00:00'), 4000, 4000),
(10, 9, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 35 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 35 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 35 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 35 DAY, '16:00:00'), 15000, 15000),
(11, 10, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 45 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 45 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 45 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 45 DAY, '16:00:00'), 5000, 5000),
(12, 11, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 60 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 60 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 60 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 60 DAY, '16:00:00'), 25000, 25000),
(13, 12, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 30 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 30 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 30 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 30 DAY, '16:00:00'), 22000, 22000),
(14, 13, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 40 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 40 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 40 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 40 DAY, '16:00:00'), 9000, 9000),
(15, 14, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 20 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 20 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 20 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 20 DAY, '16:00:00'), 5000, 5000),
(16, 15, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 55 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 55 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 55 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 55 DAY, '16:00:00'), 10000, 10000),
(17, 16, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 15 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 15 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 15 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 15 DAY, '16:00:00'), 1000, 1000),
(18, 17, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 35 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 35 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 35 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 35 DAY, '16:00:00'), 13000, 13000),
(19, 18, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 25 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 25 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 25 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 25 DAY, '16:00:00'), 7000, 7000),
(20, 20, 1, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 10 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 10 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 10 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 10 DAY, '16:00:00'), 3000, 3000),
(21, 21, 2, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 30 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 30 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 30 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 30 DAY, '16:00:00'), 7000, 7000),
(22, 22, 2, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 45 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 45 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 45 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 45 DAY, '16:00:00'), 10000, 10000),
(23, 23, 2, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 20 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 20 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 20 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 20 DAY, '16:00:00'), 32000, 32000),
(24, 24, 2, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 50 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 50 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 50 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 50 DAY, '16:00:00'), 9000, 9000),
(25, 25, 2, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 40 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 40 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 40 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 40 DAY, '16:00:00'), 6000, 6000),
(26, 26, 2, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 30 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 30 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 30 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 30 DAY, '16:00:00'), 8000, 8000),
(27, 27, 2, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 60 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 60 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 60 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 60 DAY, '16:00:00'), 36000, 36000),
(28, 28, 2, 'REVISAO', 'CONCLUIDA', TIMESTAMP(@hoje - INTERVAL 15 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 15 DAY, '17:00:00'), TIMESTAMP(@hoje - INTERVAL 15 DAY, '08:00:00'), TIMESTAMP(@hoje - INTERVAL 15 DAY, '16:00:00'), 4000, 4000),
(4, 8, 1, 'REVISAO', 'AGENDADA', TIMESTAMP(@hoje + INTERVAL 3 DAY, '08:00:00'), TIMESTAMP(@hoje + INTERVAL 3 DAY, '17:00:00'), NULL, NULL, 10000, NULL);

INSERT INTO cliente (id, nome, cpf, data_nascimento, email, telefone) VALUES
(1, 'Ana Paula Ferreira', '10765432196', '1985-04-12', 'ana.ferreira@email.com', '(21) 99811-2001'),
(2, 'Bruno Carvalho Lima', '11530864259', '1990-09-03', 'bruno.lima@email.com', '(21) 99811-2002'),
(3, 'Carla Mendes Rocha', '12296296378', '2003-02-20', 'carla.rocha@email.com', '(21) 99811-2003'),
(4, 'Diego Santos Almeida', '13061728457', '1992-11-30', 'diego.almeida@email.com', '(21) 99811-2004'),
(5, 'Eduardo Pereira Gomes', '13827160529', '1980-06-15', 'eduardo.gomes@email.com', '(21) 99811-2005'),
(6, 'Fernanda Oliveira Costa', '14592592620', '1988-01-25', 'fernanda.costa@email.com', '(21) 99811-2006'),
(7, 'Gabriel Ribeiro Martins', '15358024727', '1975-08-08', 'gabriel.martins@email.com', '(21) 99811-2007'),
(8, 'Helena Barbosa Dias', '16123456890', '1995-12-01', 'helena.dias@email.com', '(21) 99811-2008'),
(9, 'Igor Nascimento Teixeira', '16888888967', '1987-03-17', 'igor.teixeira@email.com', '(21) 99811-2009'),
(10, 'Juliana Araújo Pinto', '17654321031', '1993-07-22', 'juliana.pinto@email.com', '(21) 99811-2010'),
(11, 'Lucas Moreira Freitas', '18419753114', '1984-10-05', 'lucas.freitas@email.com', '(11) 99811-2011'),
(12, 'Mariana Cardoso Vieira', '19185185213', '1991-05-28', 'mariana.vieira@email.com', '(11) 99811-2012');

INSERT INTO habilitacao (id, cliente_id, numero, categoria, data_primeira_habilitacao, data_validade, pais_emissor) VALUES
(1, 1, '04000013579', 'B', '2001-06-01', @hoje + INTERVAL 3 YEAR, 'Brasil'),
(2, 2, '04000027158', 'B', '2002-06-01', @hoje + INTERVAL 4 YEAR, 'Brasil'),
(3, 3, '04000040737', 'B', '2021-03-01', @hoje + INTERVAL 5 YEAR, 'Brasil'),
(4, 4, '04000054316', 'B', @hoje - INTERVAL 4 MONTH, @hoje + INTERVAL 2 YEAR, 'Brasil'),
(5, 5, '04000067895', 'B', '2005-06-01', @hoje + INTERVAL 3 YEAR, 'Brasil'),
(6, 6, '04000081474', 'B', '2006-06-01', @hoje + INTERVAL 4 YEAR, 'Brasil'),
(7, 7, '04000095053', 'B', '2007-06-01', @hoje + INTERVAL 5 YEAR, 'Brasil'),
(8, 8, '04000108632', 'B', '2008-06-01', @hoje + INTERVAL 2 YEAR, 'Brasil'),
(9, 9, '04000122211', 'B', '2009-06-01', @hoje + INTERVAL 3 YEAR, 'Brasil'),
(10, 10, '04000135790', 'B', '2010-06-01', @hoje + INTERVAL 4 YEAR, 'Brasil'),
(11, 11, '04000149369', 'B', '2011-06-01', @hoje + INTERVAL 5 YEAR, 'Brasil'),
(12, 12, '04000162948', 'B', '2012-06-01', @hoje + INTERVAL 2 YEAR, 'Brasil');

INSERT INTO cartao_credito (id, cliente_id, token_referencia, ultimos_quatro, bandeira, validade_mes, validade_ano) VALUES
(1, 1, 'tok_visa_0001', '1037', 'Mastercard', 2, YEAR(@hoje) + 2),
(2, 2, 'tok_visa_0002', '1074', 'Visa', 3, YEAR(@hoje) + 2),
(3, 3, 'tok_visa_0003', '1111', 'Mastercard', 4, YEAR(@hoje) + 2),
(4, 4, 'tok_visa_0004', '1148', 'Visa', 5, YEAR(@hoje) + 2),
(5, 5, 'tok_visa_0005', '1185', 'Mastercard', 6, YEAR(@hoje) + 2),
(6, 6, 'NEG_tok_0006', '1222', 'Visa', 7, YEAR(@hoje) + 2),
(7, 7, 'tok_visa_0007', '1259', 'Mastercard', 8, YEAR(@hoje) + 2),
(8, 8, 'tok_visa_0008', '1296', 'Visa', 9, YEAR(@hoje) + 2),
(9, 9, 'tok_visa_0009', '1333', 'Mastercard', 10, YEAR(@hoje) + 2),
(10, 10, 'tok_visa_0010', '1370', 'Visa', 11, YEAR(@hoje) + 2),
(11, 11, 'tok_visa_0011', '1407', 'Mastercard', 12, YEAR(@hoje) + 2),
(12, 12, 'tok_visa_0012', '1444', 'Visa', 1, YEAR(@hoje) + 2),
(13, 1, 'tok_master_0013', '5544', 'Mastercard', 8, YEAR(@hoje) + 3);

INSERT INTO seguro_motorista (id, cliente_id, seguradora, numero_apolice, paises_cobertos, data_validade) VALUES
(1, 1, 'Seguradora Porto Seguro', 'AP-2024001', 'Brasil', @hoje + INTERVAL 1 YEAR),
(2, 2, 'Seguradora Porto Seguro', 'AP-2024002', 'Brasil', @hoje + INTERVAL 1 YEAR),
(3, 3, 'Seguradora Porto Seguro', 'AP-2024003', 'Brasil', @hoje + INTERVAL 1 YEAR),
(4, 4, 'Seguradora Porto Seguro', 'AP-2024004', 'Brasil', @hoje + INTERVAL 1 YEAR),
(5, 5, 'Seguradora Porto Seguro', 'AP-2024005', 'Brasil', @hoje + INTERVAL 1 YEAR),
(6, 6, 'Seguradora Porto Seguro', 'AP-2024006', 'Brasil', @hoje + INTERVAL 1 YEAR),
(7, 7, 'Seguradora Porto Seguro', 'AP-2024007', 'Brasil', @hoje + INTERVAL 1 YEAR),
(8, 8, 'Seguradora Porto Seguro', 'AP-2024008', 'Brasil', @hoje + INTERVAL 1 YEAR),
(9, 9, 'Seguradora Porto Seguro', 'AP-2024009', 'Brasil', @hoje + INTERVAL 1 YEAR),
(10, 10, 'Seguradora Porto Seguro', 'AP-2024010', 'Brasil', @hoje + INTERVAL 1 YEAR),
(11, 11, 'Seguradora Porto Seguro', 'AP-2024011', 'Brasil', @hoje + INTERVAL 1 YEAR),
(12, 12, 'Seguradora Porto Seguro', 'AP-2024012', 'Brasil', @hoje + INTERVAL 1 YEAR);

INSERT INTO programa_fidelidade (id, nome, locacoes_qualificacao, pontos_por_real, ativo) VALUES
(1, 'Você Aluga Mais', 4, 1.0000, TRUE);

INSERT INTO reserva (id, cliente_id, filial_retirada_id, filial_devolucao_prevista_id, grupo_carro_id, modelo_carro_id, retirada_prevista, devolucao_prevista, garantida_cartao, status, criada_em) VALUES
(1, 9, 1, 1, 1, NULL, @agora + INTERVAL 2 HOUR, @agora + INTERVAL 3 DAY, TRUE, 'ALOCADA', @agora - INTERVAL 5 DAY),
(2, 4, 1, 1, 1, NULL, @agora - INTERVAL 3 HOUR, @agora + INTERVAL 2 DAY, FALSE, 'ALOCADA', @agora - INTERVAL 4 DAY),
(3, 10, 1, 1, 2, NULL, TIMESTAMP(@hoje + INTERVAL 1 DAY, '09:00:00'), TIMESTAMP(@hoje + INTERVAL 3 DAY, '09:00:00'), TRUE, 'CONFIRMADA', @agora - INTERVAL 3 DAY),
(4, 11, 1, 1, 5, NULL, TIMESTAMP(@hoje + INTERVAL 1 DAY, '10:00:00'), TIMESTAMP(@hoje + INTERVAL 5 DAY, '10:00:00'), TRUE, 'CONFIRMADA', @agora - INTERVAL 3 DAY),
(5, 2, 1, 2, 4, NULL, TIMESTAMP(@hoje + INTERVAL 1 DAY, '11:00:00'), TIMESTAMP(@hoje + INTERVAL 4 DAY, '11:00:00'), FALSE, 'CONFIRMADA', @agora - INTERVAL 2 DAY),
(6, 1, 1, 1, 3, 5, TIMESTAMP(@hoje + INTERVAL 1 DAY, '08:00:00'), TIMESTAMP(@hoje + INTERVAL 3 DAY, '08:00:00'), TRUE, 'CONFIRMADA', @agora - INTERVAL 6 DAY),
(7, 12, 2, 2, 3, NULL, TIMESTAMP(@hoje + INTERVAL 5 DAY, '10:00:00'), TIMESTAMP(@hoje + INTERVAL 8 DAY, '10:00:00'), FALSE, 'PENDENTE', @agora - INTERVAL 1 DAY),
(8, 3, 1, 1, 1, NULL, TIMESTAMP(@hoje + INTERVAL 2 DAY, '14:00:00'), TIMESTAMP(@hoje + INTERVAL 4 DAY, '14:00:00'), FALSE, 'PENDENTE', @agora - INTERVAL 1 DAY);

INSERT INTO alocacao_reserva (id, reserva_id, carro_id, funcionario_id, tipo, status, alocada_em) VALUES
(1, 1, 12, NULL, 'NORMAL', 'ATIVA', TIMESTAMP(@hoje - INTERVAL 1 DAY, '22:00:00')),
(2, 2, 3, NULL, 'NORMAL', 'ATIVA', TIMESTAMP(@hoje - INTERVAL 1 DAY, '22:00:00'));

INSERT INTO locacao (id, reserva_id, carro_id, filial_retirada_id, filial_devolucao_prevista_id, filial_devolucao_real_id, retirada_prevista, retirada_real, devolucao_prevista, devolucao_real, km_saida, km_retorno, status) VALUES
(1, NULL, 1, 1, 1, 1, TIMESTAMP(@hoje - INTERVAL 300 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 300 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 297 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 297 DAY, '09:00:00'), 1000, 1350, 'ENCERRADA'),
(2, NULL, 4, 1, 1, 1, TIMESTAMP(@hoje - INTERVAL 200 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 200 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 197 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 197 DAY, '09:00:00'), 1000, 1350, 'ENCERRADA'),
(3, NULL, 6, 1, 1, 1, TIMESTAMP(@hoje - INTERVAL 120 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 120 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 117 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 117 DAY, '09:00:00'), 1000, 1350, 'ENCERRADA'),
(4, NULL, 8, 1, 1, 1, TIMESTAMP(@hoje - INTERVAL 40 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 40 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 37 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 37 DAY, '09:00:00'), 1000, 1350, 'ENCERRADA'),
(5, NULL, 9, 1, 1, NULL, TIMESTAMP(@hoje - INTERVAL 2 DAY, '10:00:00'), TIMESTAMP(@hoje - INTERVAL 2 DAY, '10:15:00'), TIMESTAMP(@hoje, '18:00:00'), NULL, 17500, NULL, 'EM_ANDAMENTO'),
(6, NULL, 11, 1, 1, NULL, TIMESTAMP(@hoje - INTERVAL 7 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 7 DAY, '09:20:00'), TIMESTAMP(@hoje - INTERVAL 4 DAY, '09:00:00'), NULL, 29200, NULL, 'EM_ANDAMENTO');

INSERT INTO contrato (id, locacao_id, cliente_principal_id, cartao_garantia_id, assinado_em, valor_estimado, status) VALUES
(1, 1, 1, 1, TIMESTAMP(@hoje - INTERVAL 300 DAY, '09:00:00'), 378.00, 'ASSINADO'),
(2, 2, 1, 1, TIMESTAMP(@hoje - INTERVAL 200 DAY, '09:00:00'), 472.50, 'ASSINADO'),
(3, 3, 1, 1, TIMESTAMP(@hoje - INTERVAL 120 DAY, '09:00:00'), 598.50, 'ASSINADO'),
(4, 4, 1, 1, TIMESTAMP(@hoje - INTERVAL 40 DAY, '09:00:00'), 819.00, 'ASSINADO'),
(5, 5, 7, 7, TIMESTAMP(@hoje - INTERVAL 2 DAY, '10:10:00'), 819.00, 'ASSINADO'),
(6, 6, 8, 8, TIMESTAMP(@hoje - INTERVAL 7 DAY, '09:15:00'), 472.50, 'ASSINADO');

INSERT INTO assinatura_autorizacao_locacao (id, locacao_id, cliente_id, assinado_em, tipo) VALUES
(1, 1, 1, TIMESTAMP(@hoje - INTERVAL 300 DAY, '09:00:00'), 'PRINCIPAL'),
(2, 2, 1, TIMESTAMP(@hoje - INTERVAL 200 DAY, '09:00:00'), 'PRINCIPAL'),
(3, 3, 1, TIMESTAMP(@hoje - INTERVAL 120 DAY, '09:00:00'), 'PRINCIPAL'),
(4, 4, 1, TIMESTAMP(@hoje - INTERVAL 40 DAY, '09:00:00'), 'PRINCIPAL'),
(5, 5, 7, TIMESTAMP(@hoje - INTERVAL 2 DAY, '10:10:00'), 'PRINCIPAL'),
(6, 6, 8, TIMESTAMP(@hoje - INTERVAL 7 DAY, '09:15:00'), 'PRINCIPAL');

INSERT INTO pre_autorizacao_credito (id, contrato_id, cartao_credito_id, valor, status, solicitada_em, codigo_referencia) VALUES
(1, 1, 1, 378.00, 'CAPTURADA', TIMESTAMP(@hoje - INTERVAL 300 DAY, '09:00:00'), 'PRE-HIST0001'),
(2, 2, 1, 472.50, 'CAPTURADA', TIMESTAMP(@hoje - INTERVAL 200 DAY, '09:00:00'), 'PRE-HIST0002'),
(3, 3, 1, 598.50, 'CAPTURADA', TIMESTAMP(@hoje - INTERVAL 120 DAY, '09:00:00'), 'PRE-HIST0003'),
(4, 4, 1, 819.00, 'CAPTURADA', TIMESTAMP(@hoje - INTERVAL 40 DAY, '09:00:00'), 'PRE-HIST0004'),
(5, 5, 7, 819.00, 'AUTORIZADA', TIMESTAMP(@hoje - INTERVAL 2 DAY, '10:05:00'), 'PRE-ATIVA0005'),
(6, 6, 8, 472.50, 'AUTORIZADA', TIMESTAMP(@hoje - INTERVAL 7 DAY, '09:10:00'), 'PRE-ATIVA0006');

INSERT INTO vistoria_carro (id, locacao_id, carro_id, funcionario_id, tipo, realizada_em, condicoes, aprovada) VALUES
(1, 1, 1, 2, 'PRE_ENTREGA', TIMESTAMP(@hoje - INTERVAL 300 DAY, '09:00:00'), 'Pneus, freios, luzes, escapamento e limpadores conferidos. Tanque cheio.', TRUE),
(2, 1, 1, 2, 'DEVOLUCAO', TIMESTAMP(@hoje - INTERVAL 297 DAY, '09:00:00'), 'Sem avarias. Tanque cheio.', TRUE),
(3, 2, 4, 2, 'PRE_ENTREGA', TIMESTAMP(@hoje - INTERVAL 200 DAY, '09:00:00'), 'Pneus, freios, luzes, escapamento e limpadores conferidos. Tanque cheio.', TRUE),
(4, 2, 4, 2, 'DEVOLUCAO', TIMESTAMP(@hoje - INTERVAL 197 DAY, '09:00:00'), 'Sem avarias. Tanque cheio.', TRUE),
(5, 3, 6, 2, 'PRE_ENTREGA', TIMESTAMP(@hoje - INTERVAL 120 DAY, '09:00:00'), 'Pneus, freios, luzes, escapamento e limpadores conferidos. Tanque cheio.', TRUE),
(6, 3, 6, 2, 'DEVOLUCAO', TIMESTAMP(@hoje - INTERVAL 117 DAY, '09:00:00'), 'Sem avarias. Tanque cheio.', TRUE),
(7, 4, 8, 2, 'PRE_ENTREGA', TIMESTAMP(@hoje - INTERVAL 40 DAY, '09:00:00'), 'Pneus, freios, luzes, escapamento e limpadores conferidos. Tanque cheio.', TRUE),
(8, 4, 8, 2, 'DEVOLUCAO', TIMESTAMP(@hoje - INTERVAL 37 DAY, '09:00:00'), 'Sem avarias. Tanque cheio.', TRUE),
(9, 5, 9, 2, 'PRE_ENTREGA', TIMESTAMP(@hoje - INTERVAL 2 DAY, '10:00:00'), 'Pneus, freios, luzes, escapamento e limpadores conferidos. Tanque cheio.', TRUE),
(10, 6, 11, 3, 'PRE_ENTREGA', TIMESTAMP(@hoje - INTERVAL 7 DAY, '09:00:00'), 'Pneus, freios, luzes, escapamento e limpadores conferidos. Tanque cheio.', TRUE);

INSERT INTO nota_fiscal (id, locacao_id, numero, emitida_em, valor_total, status) VALUES
(1, 1, 'NF-2025001', TIMESTAMP(@hoje - INTERVAL 297 DAY, '09:00:00'), 378.00, 'EMITIDA'),
(2, 2, 'NF-2025002', TIMESTAMP(@hoje - INTERVAL 197 DAY, '09:00:00'), 472.50, 'EMITIDA'),
(3, 3, 'NF-2025003', TIMESTAMP(@hoje - INTERVAL 117 DAY, '09:00:00'), 598.50, 'EMITIDA'),
(4, 4, 'NF-2025004', TIMESTAMP(@hoje - INTERVAL 37 DAY, '09:00:00'), 819.00, 'EMITIDA');

INSERT INTO nota_fiscal_item (id, nota_fiscal_id, tipo, descricao, valor, elegivel_pontos) VALUES
(1, 1, 'DIARIA', '3 diária(s) do grupo', 360.00, TRUE),
(2, 1, 'IMPOSTO', 'Imposto (5%)', 18.00, FALSE),
(3, 2, 'DIARIA', '3 diária(s) do grupo', 450.00, TRUE),
(4, 2, 'IMPOSTO', 'Imposto (5%)', 22.50, FALSE),
(5, 3, 'DIARIA', '3 diária(s) do grupo', 570.00, TRUE),
(6, 3, 'IMPOSTO', 'Imposto (5%)', 28.50, FALSE),
(7, 4, 'DIARIA', '3 diária(s) do grupo', 780.00, TRUE),
(8, 4, 'IMPOSTO', 'Imposto (5%)', 39.00, FALSE);

INSERT INTO pagamento (id, nota_fiscal_id, cliente_id, cartao_credito_id, forma, valor, pago_em, status) VALUES
(1, 1, 1, 13, 'CARTAO_CREDITO', 378.00, TIMESTAMP(@hoje - INTERVAL 297 DAY, '09:00:00'), 'CONFIRMADO'),
(2, 2, 1, 13, 'CARTAO_CREDITO', 472.50, TIMESTAMP(@hoje - INTERVAL 197 DAY, '09:00:00'), 'CONFIRMADO'),
(3, 3, 1, 13, 'CARTAO_CREDITO', 598.50, TIMESTAMP(@hoje - INTERVAL 117 DAY, '09:00:00'), 'CONFIRMADO'),
(4, 4, 1, 13, 'CARTAO_CREDITO', 819.00, TIMESTAMP(@hoje - INTERVAL 37 DAY, '09:00:00'), 'CONFIRMADO');

INSERT INTO cliente_fidelidade (id, cliente_id, programa_fidelidade_id, qualificado_em, status) VALUES
(1, 1, 1, TIMESTAMP(@hoje - INTERVAL 37 DAY, '09:00:00'), 'ATIVO');

INSERT INTO movimento_pontos (id, cliente_fidelidade_id, locacao_id, reserva_id, tipo, pontos, ocorrido_em, validade_em) VALUES
(1, 1, 1, NULL, 'GANHO', 378, TIMESTAMP(@hoje - INTERVAL 297 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 297 DAY, '09:00:00') + INTERVAL 3 YEAR),
(2, 1, 2, NULL, 'GANHO', 472, TIMESTAMP(@hoje - INTERVAL 197 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 197 DAY, '09:00:00') + INTERVAL 3 YEAR),
(3, 1, 3, NULL, 'GANHO', 598, TIMESTAMP(@hoje - INTERVAL 117 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 117 DAY, '09:00:00') + INTERVAL 3 YEAR),
(4, 1, 4, NULL, 'GANHO', 819, TIMESTAMP(@hoje - INTERVAL 37 DAY, '09:00:00'), TIMESTAMP(@hoje - INTERVAL 37 DAY, '09:00:00') + INTERVAL 3 YEAR);

INSERT INTO ocorrencia_cliente (id, cliente_id, locacao_id, tipo, descricao, data_hora) VALUES
(1, 5, NULL, 'PAGAMENTO', 'Pagamento recusado na devolução e não regularizado.', TIMESTAMP(@hoje - INTERVAL 60 DAY, '15:00:00')),
(2, 5, NULL, 'ACIDENTE', 'Colisão traseira com danos ao para-choque.', TIMESTAMP(@hoje - INTERVAL 90 DAY, '11:00:00'));

INSERT INTO lista_negra (id, cliente_id, motivo, data_inclusao, data_remocao) VALUES
(1, 5, 'Inadimplência e acidente com danos não ressarcidos.', TIMESTAMP(@hoje - INTERVAL 55 DAY, '10:00:00'), NULL);
