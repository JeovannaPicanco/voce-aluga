package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.customer.Habilitacao;
import br.cefet.vocealuga.model.dto.customer.ListaNegra;
import br.cefet.vocealuga.model.dto.customer.OcorrenciaCliente;
import br.cefet.vocealuga.model.dto.enums.PapelFuncionario;
import br.cefet.vocealuga.model.dto.enums.TipoOcorrencia;
import br.cefet.vocealuga.model.dto.operation.HistoricoCliente;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes de {@link ClienteModel}: cadastro (diagrama 01) e lista negra (RF26).
 */
class ClienteModelTest {

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Model em teste. */
    private ClienteModel model;

    /**
     * Monta o cenário com os DAOs simulados antes de cada teste.
     */
    @BeforeEach
    void preparar() {
    /** Ambiente com DAOs simulados. */
        cenario = new Cenario();
    /** Model em teste. */
        model = new ClienteModel(cenario.daos, cenario.relogio, cenario.sessao);
    }

    /**
     * @return cliente com todos os dados válidos
     */
    private Cliente clienteValido() {
        Cliente cliente = new Cliente();
        cliente.setNome("Maria Souza");
        cliente.setCpf("529.982.247-25");
        cliente.setDataNascimento(LocalDate.of(1990, 5, 10));
        cliente.setEmail("maria@email.com");
        return cliente;
    }

    /**
     * Cadastra cliente com dados válidos e normaliza o CPF.
     */
    @Test
    @DisplayName("CT-CLI-01: cadastra cliente com dados válidos e normaliza o CPF")
    void cadastraClienteValido() {
        when(cenario.clienteDAO.buscarPorCpf("52998224725")).thenReturn(Optional.empty());

        Cliente cliente = model.cadastrar(clienteValido());

        assertEquals("52998224725", cliente.getCpf());
        verify(cenario.clienteDAO).inserir(cliente);
        verify(cenario.auditoriaDAO).inserir(any());
    }

    /**
     * Recusa cadastro com CPF já existente (duplicidade).
     */
    @Test
    @DisplayName("CT-CLI-02: recusa cadastro com CPF já existente (duplicidade)")
    void recusaCpfDuplicado() {
        when(cenario.clienteDAO.buscarPorCpf("52998224725")).thenReturn(Optional.of(new Cliente()));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.cadastrar(clienteValido()));

        assertTrue(erro.getMessage().contains("CPF"));
        verify(cenario.clienteDAO, never()).inserir(any());
    }

    /**
     * Recusa CPF com dígito verificador inválido.
     */
    @Test
    @DisplayName("CT-CLI-03: recusa CPF com dígito verificador inválido")
    void recusaCpfInvalido() {
        Cliente cliente = clienteValido();
        cliente.setCpf("52998224724");

        assertThrows(RegraNegocioException.class, () -> model.cadastrar(cliente));
    }

    /**
     * Recusa cadastro sem nome.
     */
    @Test
    @DisplayName("CT-CLI-04: recusa cadastro sem nome")
    void recusaSemNome() {
        Cliente cliente = clienteValido();
        cliente.setNome("  ");

        assertThrows(RegraNegocioException.class, () -> model.cadastrar(cliente));
    }

    /**
     * Valida dígitos verificadores de CPF.
     */
    @Test
    @DisplayName("CT-CLI-05: valida dígitos verificadores de CPF")
    void validaCpf() {
        assertTrue(ClienteModel.cpfValido("52998224725"));
        assertFalse(ClienteModel.cpfValido("11111111111"));
        assertFalse(ClienteModel.cpfValido("12345678900"));
    }

    /**
     * Agente não pode incluir cliente na lista negra.
     */
    @Test
    @DisplayName("CT-CLI-06: agente não pode incluir cliente na lista negra")
    void agenteNaoIncluiNaListaNegra() {
        cenario.entrarComo(PapelFuncionario.AGENTE);

        assertThrows(RegraNegocioException.class, () -> model.incluirNaListaNegra(1L, "Inadimplência"));
        verify(cenario.listaNegraDAO, never()).inserir(any());
    }

    /**
     * Inclusão na lista negra exige histórico negativo.
     */
    @Test
    @DisplayName("CT-CLI-07: inclusão na lista negra exige histórico negativo")
    void listaNegraExigeHistoricoNegativo() {
        cenario.entrarComo(PapelFuncionario.GERENTE);
        when(cenario.clienteDAO.buscarPorId(1L)).thenReturn(Optional.of(new Cliente()));
        when(cenario.ocorrenciaClienteDAO.contarNegativasPorCliente(1L)).thenReturn(0L);

        assertThrows(RegraNegocioException.class, () -> model.incluirNaListaNegra(1L, "Sem motivo registrado"));
    }

    /**
     * Gerente inclui cliente com histórico negativo na lista negra.
     */
    @Test
    @DisplayName("CT-CLI-08: gerente inclui cliente com histórico negativo na lista negra")
    void gerenteIncluiNaListaNegra() {
        cenario.entrarComo(PapelFuncionario.GERENTE);
        when(cenario.clienteDAO.buscarPorId(1L)).thenReturn(Optional.of(new Cliente()));
        when(cenario.ocorrenciaClienteDAO.contarNegativasPorCliente(1L)).thenReturn(2L);

        ListaNegra registro = model.incluirNaListaNegra(1L, "Dois pagamentos recusados");

        assertNotNull(registro.getDataInclusao());
        verify(cenario.listaNegraDAO).inserir(registro);
    }

    /**
     * Atualização recusa CPF que pertence a outro cliente.
     */
    @Test
    @DisplayName("CT-CLI-09: atualização recusa CPF que pertence a outro cliente")
    void atualizacaoRecusaCpfDeOutro() {
        Cliente outro = new Cliente();
        outro.setId(2L);
        when(cenario.clienteDAO.buscarPorCpf("52998224725")).thenReturn(Optional.of(outro));
        Cliente cliente = clienteValido();
        cliente.setId(1L);

        assertThrows(RegraNegocioException.class, () -> model.atualizar(cliente));
        verify(cenario.clienteDAO, never()).atualizar(any());
    }

    /**
     * Habilitação válida é registrada; duplicada ou com primeira data futura é recusada.
     */
    @Test
    @DisplayName("CT-CLI-10: habilitação válida é registrada; duplicada ou com data futura é recusada")
    void habilitacao() {
        Habilitacao valida = habilitacao(LocalDate.of(2015, 1, 1));
        model.adicionarHabilitacao(valida);
        verify(cenario.habilitacaoDAO).inserir(valida);

        assertThrows(RegraNegocioException.class, () -> model.adicionarHabilitacao(habilitacao(LocalDate.of(2026, 1, 1))));
        when(cenario.habilitacaoDAO.buscarPorPaisNumero("Brasil", "123")).thenReturn(Optional.of(new Habilitacao()));
        assertThrows(RegraNegocioException.class, () -> model.adicionarHabilitacao(habilitacao(LocalDate.of(2015, 1, 1))));
    }

    /**
     * @param primeira data da primeira habilitação
     * @return habilitação do cliente 1 válida até 2030
     */
    private static Habilitacao habilitacao(LocalDate primeira) {
        Habilitacao habilitacao = new Habilitacao();
        habilitacao.setClienteId(1L);
        habilitacao.setNumero("123");
        habilitacao.setPaisEmissor("Brasil");
        habilitacao.setDataPrimeiraHabilitacao(primeira);
        habilitacao.setDataValidade(LocalDate.of(2030, 1, 1));
        return habilitacao;
    }

    /**
     * Cartão guarda apenas token e final; final inválido ou cartão vencido são recusados (RNF12).
     */
    @Test
    @DisplayName("CT-CLI-11: cartão guarda só token e final; final inválido ou vencido é recusado (RNF12)")
    void cartao() {
        CartaoCredito cartao = new CartaoCredito();
        cartao.setClienteId(1L);
        cartao.setTokenReferencia("tok_1");
        cartao.setUltimosQuatro("1234");
        cartao.setValidadeMes(12);
        cartao.setValidadeAno(2027);
        model.adicionarCartao(cartao);
        verify(cenario.cartaoCreditoDAO).inserir(cartao);

        cartao.setUltimosQuatro("12a4");
        assertThrows(RegraNegocioException.class, () -> model.adicionarCartao(cartao));
        cartao.setUltimosQuatro("1234");
        cartao.setValidadeAno(2024);
        assertThrows(RegraNegocioException.class, () -> model.adicionarCartao(cartao));
    }

    /**
     * Ocorrência é registrada no histórico com data e auditoria (RF11, RF24, RF25).
     */
    @Test
    @DisplayName("CT-CLI-12: ocorrência é registrada no histórico com data e auditoria (RF11, RF24, RF25)")
    void registraOcorrencia() {
        when(cenario.clienteDAO.buscarPorId(1L)).thenReturn(Optional.of(new Cliente()));

        OcorrenciaCliente ocorrencia = model.registrarOcorrencia(1L, 5L, TipoOcorrencia.ACIDENTE, "Colisão leve");

        assertEquals(Cenario.AGORA, ocorrencia.getDataHora());
        verify(cenario.ocorrenciaClienteDAO).inserir(ocorrencia);
        verify(cenario.auditoriaDAO).inserir(any());
    }

    /**
     * Histórico reúne reservas, locações, ocorrências e lista negra e indica restrição ativa (RF27).
     */
    @Test
    @DisplayName("CT-CLI-13: histórico reúne reservas, locações, ocorrências e lista negra (RF27)")
    void historico() {
        when(cenario.clienteDAO.buscarPorId(1L)).thenReturn(Optional.of(new Cliente()));
        ListaNegra ativa = new ListaNegra();
        when(cenario.listaNegraDAO.listarPorCliente(1L)).thenReturn(List.of(ativa));

        HistoricoCliente historico = model.consultarHistorico(1L);

        assertTrue(historico.isRestrito());
        assertTrue(historico.getReservas().isEmpty());
    }

    /**
     * Cliente já restrito não é incluído de novo na lista negra.
     */
    @Test
    @DisplayName("CT-CLI-14: cliente já restrito não é incluído de novo na lista negra")
    void naoDuplicaListaNegra() {
        cenario.entrarComo(PapelFuncionario.GERENTE);
        when(cenario.clienteDAO.buscarPorId(1L)).thenReturn(Optional.of(new Cliente()));
        when(cenario.listaNegraDAO.buscarAtivaPorCliente(1L)).thenReturn(Optional.of(new ListaNegra()));

        assertThrows(RegraNegocioException.class, () -> model.incluirNaListaNegra(1L, "Inadimplência"));
    }

    /**
     * Gerente remove a restrição mantendo o registro com data de remoção.
     */
    @Test
    @DisplayName("CT-CLI-15: gerente remove a restrição mantendo o registro com data de remoção")
    void removeDaListaNegra() {
        cenario.entrarComo(PapelFuncionario.GERENTE);
        ListaNegra registro = new ListaNegra();
        registro.setId(7L);
        when(cenario.listaNegraDAO.buscarPorId(7L)).thenReturn(Optional.of(registro));

        model.removerDaListaNegra(7L);

        assertEquals(Cenario.AGORA, registro.getDataRemocao());
        verify(cenario.listaNegraDAO).atualizar(registro);
        assertThrows(RegraNegocioException.class, () -> model.removerDaListaNegra(7L));
    }
}
