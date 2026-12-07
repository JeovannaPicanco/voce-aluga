package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.Carro;
import br.cefet.vocealuga.model.entity.Cliente;
import br.cefet.vocealuga.model.entity.Locacao;
import br.cefet.vocealuga.model.factory.DAOFactory;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Locação em andamento acompanhada dos dados exibidos nas telas de devolução e de atraso.
 *
 * @param locacao     a locação
 * @param cliente     nome do motorista principal
 * @param carro       identificação do carro
 * @param horasAtraso horas completas desde a devolução prevista; zero se ainda não venceu
 */
public record LocacaoEmCurso(Locacao locacao, String cliente, String carro, long horasAtraso) {

    /**
     * Verifica se a devolução prevista já passou.
     *
     * @return {@code true} se a devolução prevista já passou
     */
    public boolean atrasada() {
        return this.horasAtraso > 0;
    }

    /**
     * Obtém dias completos de atraso.
     *
     * @return dias completos de atraso
     */
    public long diasAtraso() {
        return this.horasAtraso / 24;
    }

    /**
     * Reúne os dados de exibição de uma locação.
     *
     * @param daos    fábrica de DAOs
     * @param locacao locação
     * @param agora   momento de referência para o atraso
     * @return locação com cliente, carro e atraso
     */
    static LocacaoEmCurso montar(DAOFactory daos, Locacao locacao, LocalDateTime agora) {
        String cliente = daos.getContratoDAO().buscarPorLocacao(locacao.getId())
                .flatMap(contrato -> daos.getClienteDAO().buscarPorId(contrato.getClientePrincipalId()))
                .map(Cliente::getNome)
                .orElse("");
        String carro = daos.getCarroDAO().buscarPorId(locacao.getCarroId()).map(Carro::toString).orElse("");
        long horas = agora.isAfter(locacao.getDevolucaoPrevista())
                ? Math.max(1, Duration.between(locacao.getDevolucaoPrevista(), agora).toHours())
                : 0;
        return new LocacaoEmCurso(locacao, cliente, carro, horas);
    }
}
