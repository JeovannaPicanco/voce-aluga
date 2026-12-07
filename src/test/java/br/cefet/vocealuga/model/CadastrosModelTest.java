package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.admin.FilialGrupoCota;
import br.cefet.vocealuga.model.dto.admin.Funcionario;
import br.cefet.vocealuga.model.dto.admin.ParametroSistema;
import br.cefet.vocealuga.model.dto.enums.PapelFuncionario;
import br.cefet.vocealuga.model.dto.fleet.EstacaoServicoFilial;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.LocadoraExterna;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.shared.Parametros;
import br.cefet.vocealuga.model.shared.PersistenciaException;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes de {@link CadastrosModel}: cadastros de apoio mantidos pelo gerente.
 */
class CadastrosModelTest {

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Model em teste. */
    private CadastrosModel model;

    /**
     * Monta o cenário com o gerente autenticado e a filial 1 cadastrada.
     */
    @BeforeEach
    void preparar() {
    /** Ambiente com DAOs simulados. */
        cenario = new Cenario();
        cenario.entrarComo(PapelFuncionario.GERENTE);
    /** Model em teste. */
        model = new CadastrosModel(cenario.daos, cenario.relogio, cenario.sessao);
        Filial filial = new Filial();
        filial.setId(1L);
        filial.setNome("Rio Centro");
        when(cenario.filialDAO.buscarPorId(1L)).thenReturn(Optional.of(filial));
    }

    /**
     * @return funcionário com os dados obrigatórios preenchidos
     */
    private Funcionario funcionario() {
        Funcionario funcionario = new Funcionario();
        funcionario.setFilialId(1L);
        funcionario.setNome("Carla Dias");
        funcionario.setLogin("carla");
        funcionario.setPapel(PapelFuncionario.AGENTE);
        funcionario.setAtivo(true);
        return funcionario;
    }

    /**
     * @return grupo com os dados obrigatórios preenchidos
     */
    private GrupoCarro grupo() {
        GrupoCarro grupo = new GrupoCarro();
        grupo.setCodigo("d");
        grupo.setOrdemUpgrade(4);
        grupo.setTarifaDiaria(new BigDecimal("200.00"));
        grupo.setTarifaHora(new BigDecimal("30.00"));
        return grupo;
    }

    /**
     * Agente de locação não pode alterar cadastros de apoio (RNF02).
     */
    @Test
    @DisplayName("CT-CAD-01: agente de locação não pode alterar cadastros de apoio (RNF02)")
    void agenteNaoAltera() {
        cenario.entrarComo(PapelFuncionario.AGENTE);
        Filial filial = new Filial();
        filial.setNome("Nova");

        assertThrows(RegraNegocioException.class, () -> model.salvarFilial(filial));
        verify(cenario.filialDAO, never()).inserir(any());
    }

    /**
     * Cadastra filial ativa e registra auditoria (RNF04).
     */
    @Test
    @DisplayName("CT-CAD-02: cadastra filial ativa e registra auditoria (RNF04)")
    void cadastraFilial() {
        Filial filial = new Filial();
        filial.setNome(" Niterói ");
        filial.setCidade("Niterói");
        filial.setPais("Brasil");

        model.salvarFilial(filial);

        assertEquals("Niterói", filial.getNome());
        assertTrue(filial.getAtiva());
        verify(cenario.filialDAO).inserir(filial);
        verify(cenario.auditoriaDAO).inserir(any());
    }

    /**
     * Cadastra funcionário gravando apenas o hash da senha.
     */
    @Test
    @DisplayName("CT-CAD-03: cadastra funcionário gravando apenas o hash da senha")
    void cadastraFuncionarioComHash() {
        Funcionario funcionario = funcionario();

        model.salvarFuncionario(funcionario, "segredo123");

        assertTrue(AutenticacaoModel.conferirSenha("segredo123", funcionario.getSenhaHash()));
        verify(cenario.funcionarioDAO).inserir(funcionario);
    }

    /**
     * Na edição, senha em branco mantém a senha atual.
     */
    @Test
    @DisplayName("CT-CAD-04: na edição, senha em branco mantém a senha atual")
    void edicaoMantemSenha() {
        Funcionario gravado = funcionario();
        gravado.setId(7L);
        gravado.setSenhaHash("abc$123");
        when(cenario.funcionarioDAO.buscarPorId(7L)).thenReturn(Optional.of(gravado));
        Funcionario editado = funcionario();
        editado.setId(7L);

        model.salvarFuncionario(editado, " ");

        assertEquals("abc$123", editado.getSenhaHash());
        verify(cenario.funcionarioDAO).atualizar(editado);
    }

    /**
     * Recusa funcionário novo sem senha e login já usado por outro.
     */
    @Test
    @DisplayName("CT-CAD-05: recusa funcionário novo sem senha e login já usado por outro")
    void recusaSemSenhaELoginRepetido() {
        assertThrows(RegraNegocioException.class, () -> model.salvarFuncionario(funcionario(), ""));
        Funcionario outro = funcionario();
        outro.setId(9L);
        when(cenario.funcionarioDAO.buscarPorLogin("carla")).thenReturn(Optional.of(outro));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.salvarFuncionario(funcionario(), "x"));

        assertTrue(erro.getMessage().contains("login"));
        verify(cenario.funcionarioDAO, never()).inserir(any());
    }

    /**
     * Gerente não pode desativar o próprio cadastro.
     */
    @Test
    @DisplayName("CT-CAD-06: gerente não pode desativar o próprio cadastro")
    void gerenteNaoDesativaASi() {
        Funcionario proprio = funcionario();
        proprio.setId(1L);
        proprio.setPapel(PapelFuncionario.GERENTE);
        proprio.setAtivo(false);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.salvarFuncionario(proprio, "x"));

        assertTrue(erro.getMessage().contains("próprio"));
        verify(cenario.funcionarioDAO, never()).atualizar(any());
    }

    /**
     * Cadastra grupo com código em maiúsculas e tarifas.
     */
    @Test
    @DisplayName("CT-CAD-07: cadastra grupo com código em maiúsculas e tarifas")
    void cadastraGrupo() {
        GrupoCarro grupo = grupo();

        model.salvarGrupo(grupo);

        assertEquals("D", grupo.getCodigo());
        verify(cenario.grupoCarroDAO).inserir(grupo);
    }

    /**
     * Recusa grupo com código ou ordem de upgrade repetidos.
     */
    @Test
    @DisplayName("CT-CAD-08: recusa grupo com código ou ordem de upgrade repetidos")
    void recusaGrupoRepetido() {
        GrupoCarro existente = grupo();
        existente.setId(3L);
        existente.setCodigo("C");
        when(cenario.grupoCarroDAO.listarTodos()).thenReturn(List.of(existente));

        RegraNegocioException ordem = assertThrows(RegraNegocioException.class, () -> model.salvarGrupo(grupo()));
        when(cenario.grupoCarroDAO.buscarPorCodigo("D")).thenReturn(Optional.of(existente));
        RegraNegocioException codigo = assertThrows(RegraNegocioException.class, () -> model.salvarGrupo(grupo()));

        assertTrue(ordem.getMessage().contains("ordem"));
        assertTrue(codigo.getMessage().contains("código"));
    }

    /**
     * Recusa grupo com tarifa negativa.
     */
    @Test
    @DisplayName("CT-CAD-09: recusa grupo com tarifa negativa")
    void recusaTarifaNegativa() {
        GrupoCarro grupo = grupo();
        grupo.setTarifaHora(new BigDecimal("-1"));

        assertThrows(RegraNegocioException.class, () -> model.salvarGrupo(grupo));
    }

    /**
     * Recusa modelo com nome repetido no mesmo grupo.
     */
    @Test
    @DisplayName("CT-CAD-10: recusa modelo com nome repetido no mesmo grupo")
    void recusaModeloRepetido() {
        GrupoCarro grupo = grupo();
        grupo.setId(2L);
        when(cenario.grupoCarroDAO.buscarPorId(2L)).thenReturn(Optional.of(grupo));
        ModeloCarro existente = new ModeloCarro();
        existente.setId(5L);
        existente.setNome("Onix");
        when(cenario.modeloCarroDAO.listarPorGrupo(2L)).thenReturn(List.of(existente));
        ModeloCarro novo = new ModeloCarro();
        novo.setGrupoCarroId(2L);
        novo.setNome("onix");

        assertThrows(RegraNegocioException.class, () -> model.salvarModelo(novo));
        verify(cenario.modeloCarroDAO, never()).inserir(any());
    }

    /**
     * Define cota inserindo ou atualizando, e recusa cota negativa.
     */
    @Test
    @DisplayName("CT-CAD-11: define cota inserindo ou atualizando, e recusa cota negativa")
    void defineCota() {
        model.salvarCota(1L, 2L, 5);
        when(cenario.filialGrupoCotaDAO.buscar(1L, 3L)).thenReturn(Optional.of(new FilialGrupoCota()));
        model.salvarCota(1L, 3L, 8);

        verify(cenario.filialGrupoCotaDAO).inserir(any());
        verify(cenario.filialGrupoCotaDAO).atualizar(any());
        assertThrows(RegraNegocioException.class, () -> model.salvarCota(1L, 2L, -1));
    }

    /**
     * Normaliza CNPJ da locadora, aceita CNPJ vazio e recusa CNPJ inválido ou repetido.
     */
    @Test
    @DisplayName("CT-CAD-12: normaliza CNPJ da locadora, aceita CNPJ vazio e recusa CNPJ inválido ou repetido")
    void validaCnpjLocadora() {
        LocadoraExterna locadora = new LocadoraExterna();
        locadora.setNome("Rival");
        locadora.setCnpj("12.345.678/0001-90");
        model.salvarLocadora(locadora);
        assertEquals("12345678000190", locadora.getCnpj());

        LocadoraExterna semCnpj = new LocadoraExterna();
        semCnpj.setNome("Outra");
        semCnpj.setCnpj(" ");
        model.salvarLocadora(semCnpj);
        assertNull(semCnpj.getCnpj());

        LocadoraExterna invalida = new LocadoraExterna();
        invalida.setNome("Curta");
        invalida.setCnpj("123");
        assertThrows(RegraNegocioException.class, () -> model.salvarLocadora(invalida));

        locadora.setId(4L);
        when(cenario.locadoraExternaDAO.listarTodos()).thenReturn(List.of(locadora));
        LocadoraExterna repetida = new LocadoraExterna();
        repetida.setNome("Cópia");
        repetida.setCnpj("12345678000190");
        assertThrows(RegraNegocioException.class, () -> model.salvarLocadora(repetida));
    }

    /**
     * Altera parâmetro numérico e recusa valor não numérico.
     */
    @Test
    @DisplayName("CT-CAD-13: altera parâmetro numérico e recusa valor não numérico")
    void alteraParametro() {
        ParametroSistema parametro = new ParametroSistema();
        parametro.setChave(Parametros.VALOR_RESGATE_PONTO);
        parametro.setValor("0.10");
        when(cenario.parametroSistemaDAO.buscarPorChave(Parametros.VALOR_RESGATE_PONTO)).thenReturn(Optional.of(parametro));

        model.alterarParametro(Parametros.VALOR_RESGATE_PONTO, "0,20");
        assertEquals("0.20", parametro.getValor());
        verify(cenario.parametroSistemaDAO).atualizar(parametro);

        assertThrows(RegraNegocioException.class, () -> model.alterarParametro(Parametros.VALOR_RESGATE_PONTO, "abc"));
    }

    /**
     * Exclusão com dependências vira mensagem amigável.
     */
    @Test
    @DisplayName("CT-CAD-14: exclusão com dependências vira mensagem amigável")
    void exclusaoComDependencias() {
        doThrow(new PersistenciaException("FK")).when(cenario.filialDAO).excluir(1L);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.excluirFilial(1L));

        assertTrue(erro.getMessage().contains("Não é possível excluir"));
    }

    /**
     * Vincula filial à estação de serviço e recusa vínculo repetido.
     */
    @Test
    @DisplayName("CT-CAD-15: vincula filial à estação de serviço e recusa vínculo repetido")
    void vinculaFilialAEstacao() {
        model.vincularFilialAEstacao(3L, 1L);
        verify(cenario.estacaoServicoFilialDAO).inserir(any());

        when(cenario.estacaoServicoFilialDAO.buscar(3L, 2L)).thenReturn(Optional.of(new EstacaoServicoFilial()));
        assertThrows(RegraNegocioException.class, () -> model.vincularFilialAEstacao(3L, 2L));
    }
}
