package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.admin.Auditoria;
import br.cefet.vocealuga.model.observer.Observavel;
import br.cefet.vocealuga.model.shared.Parametros;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import br.cefet.vocealuga.model.shared.Sessao;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.function.Supplier;

/**
 * Base dos Models da aplicação.
 * <p>
 * Reúne o que os Models compartilham: a fábrica de DAOs, o relógio, a sessão do usuário,
 * o registro de auditoria e o controle de transação. Por estender
 * {@link Observavel}, cada Model pode notificar as visões interessadas quando
 * seu estado muda.
 */
public abstract class ModeloBase extends Observavel {

    /** Fábrica que fornece os DAOs usados pelo Model. */
    protected final DAOFactory daos;
    /** Relógio usado para obter a data e hora atuais. */
    protected final Clock relogio;
    /** Sessão do funcionário que está operando o sistema. */
    protected final Sessao sessao;
    /** Acesso aos parâmetros de regra configuráveis. */
    protected final Parametros parametros;

    /**
     * Cria o Model com a fábrica de DAOs, o relógio e a sessão informados.
     *
     * @param daos    {@link #daos}
     * @param relogio {@link #relogio}
     * @param sessao  {@link #sessao}
     */
    protected ModeloBase(DAOFactory daos, Clock relogio, Sessao sessao) {
        this.daos = daos;
        this.relogio = relogio;
        this.sessao = sessao;
        this.parametros = new Parametros(daos.getParametroSistemaDAO());
    }

    /**
     * Obtém data e hora atuais, sem frações de segundo.
     *
     * @return data e hora atuais, sem frações de segundo
     */
    protected LocalDateTime agora() {
        return LocalDateTime.now(this.relogio).truncatedTo(ChronoUnit.SECONDS);
    }

    /**
     * Obtém data atual.
     *
     * @return data atual
     */
    protected LocalDate hoje() {
        return LocalDate.now(this.relogio);
    }

    /**
     * Executa a operação em uma transação.
     *
     * @param operacao trabalho a executar
     */
    protected void emTransacao(Runnable operacao) {
        this.daos.getTransacao().executar(operacao);
    }

    /**
     * Executa a operação em uma transação e devolve o resultado.
     *
     * @param operacao trabalho a executar
     * @param <T>      tipo do resultado
     * @return resultado da operação
     */
    protected <T> T emTransacao(Supplier<T> operacao) {
        return this.daos.getTransacao().executarComResultado(operacao);
    }

    /**
     * Garante que o usuário autenticado é gerente.
     *
     * @param operacao descrição da operação, usada na mensagem de recusa
     */
    protected void exigirGerente(String operacao) {
        if (!this.sessao.isGerente()) {
            throw new RegraNegocioException("Somente o gerente da filial pode " + operacao + ".");
        }
    }

    /**
     * Registra uma operação relevante na auditoria.
     *
     * @param operacao   nome da operação
     * @param entidade   tabela afetada
     * @param entidadeId linha afetada, se houver
     * @param detalhe    informação complementar, se houver
     */
    protected void auditar(String operacao, String entidade, Long entidadeId, String detalhe) {
        Auditoria registro = new Auditoria();
        registro.setFuncionarioId(this.sessao.getUsuarioId());
        registro.setOperacao(operacao);
        registro.setEntidade(entidade);
        registro.setEntidadeId(entidadeId);
        registro.setDetalhe(detalhe != null && detalhe.length() > 1000 ? detalhe.substring(0, 1000) : detalhe);
        registro.setRealizadaEm(this.agora());
        this.daos.getAuditoriaDAO().inserir(registro);
    }

    /**
     * Valida que um texto obrigatório foi informado.
     *
     * @param valor texto a validar
     * @param campo nome do campo, usado na mensagem
     * @return o texto sem espaços nas extremidades
     */
    protected static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new RegraNegocioException("Informe " + campo + ".");
        }
        return valor.trim();
    }

    /**
     * Valida que um valor obrigatório foi informado.
     *
     * @param valor valor a validar
     * @param campo nome do campo, usado na mensagem
     * @param <T>   tipo do valor
     * @return o próprio valor
     */
    protected static <T> T exigir(T valor, String campo) {
        if (valor == null) {
            throw new RegraNegocioException("Informe " + campo + ".");
        }
        return valor;
    }
}
