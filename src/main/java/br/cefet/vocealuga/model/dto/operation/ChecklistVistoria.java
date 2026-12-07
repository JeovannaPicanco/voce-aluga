package br.cefet.vocealuga.model.dto.operation;

import java.util.ArrayList;
import java.util.List;

/**
 * Itens conferidos pelo agente na vistoria pré-entrega do carro.
 */
public class ChecklistVistoria {

    /** Pneus em bom estado e calibrados. */
    private final boolean pneus;
    /** Freios funcionando. */
    private final boolean freios;
    /** Luzes funcionando. */
    private final boolean luzes;
    /** Escapamento em ordem. */
    private final boolean escapamento;
    /** Limpadores de para-brisa funcionando. */
    private final boolean limpadores;
    /** Carro limpo. */
    private final boolean limpeza;
    /** Tanque de combustível cheio. */
    private final boolean tanqueCheio;
    /** Níveis de óleo e água conferidos. */
    private final boolean oleoAgua;
    /** Documentação e conformidade legal mecânica e ambiental em dia. */
    private final boolean conformidadeLegal;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param pneus {@link #pneus}
     * @param freios {@link #freios}
     * @param luzes {@link #luzes}
     * @param escapamento {@link #escapamento}
     * @param limpadores {@link #limpadores}
     * @param limpeza {@link #limpeza}
     * @param tanqueCheio {@link #tanqueCheio}
     * @param oleoAgua {@link #oleoAgua}
     * @param conformidadeLegal {@link #conformidadeLegal}
     */
    public ChecklistVistoria(boolean pneus,
                             boolean freios,
                             boolean luzes,
                             boolean escapamento,
                             boolean limpadores,
                             boolean limpeza,
                             boolean tanqueCheio,
                             boolean oleoAgua,
                             boolean conformidadeLegal) {
        this.pneus = pneus;
        this.freios = freios;
        this.luzes = luzes;
        this.escapamento = escapamento;
        this.limpadores = limpadores;
        this.limpeza = limpeza;
        this.tanqueCheio = tanqueCheio;
        this.oleoAgua = oleoAgua;
        this.conformidadeLegal = conformidadeLegal;
    }

    /**
     * Obtém o valor de {@link #pneus}.
     *
     * @return pneus em bom estado e calibrados
     */
    public boolean isPneus() {
        return this.pneus;
    }

    /**
     * Obtém o valor de {@link #freios}.
     *
     * @return freios funcionando
     */
    public boolean isFreios() {
        return this.freios;
    }

    /**
     * Obtém o valor de {@link #luzes}.
     *
     * @return luzes funcionando
     */
    public boolean isLuzes() {
        return this.luzes;
    }

    /**
     * Obtém o valor de {@link #escapamento}.
     *
     * @return escapamento em ordem
     */
    public boolean isEscapamento() {
        return this.escapamento;
    }

    /**
     * Obtém o valor de {@link #limpadores}.
     *
     * @return limpadores de para-brisa funcionando
     */
    public boolean isLimpadores() {
        return this.limpadores;
    }

    /**
     * Obtém o valor de {@link #limpeza}.
     *
     * @return carro limpo
     */
    public boolean isLimpeza() {
        return this.limpeza;
    }

    /**
     * Obtém o valor de {@link #tanqueCheio}.
     *
     * @return tanque de combustível cheio
     */
    public boolean isTanqueCheio() {
        return this.tanqueCheio;
    }

    /**
     * Obtém o valor de {@link #oleoAgua}.
     *
     * @return níveis de óleo e água conferidos
     */
    public boolean isOleoAgua() {
        return this.oleoAgua;
    }

    /**
     * Obtém o valor de {@link #conformidadeLegal}.
     *
     * @return documentação e conformidade legal mecânica e ambiental em dia
     */
    public boolean isConformidadeLegal() {
        return this.conformidadeLegal;
    }

    /**
     * Verifica se todos os itens foram conferidos e estão em ordem.
     *
     * @return {@code true} se todos os itens foram conferidos e estão em ordem
     */
    public boolean aprovada() {
        return this.itensPendentes().isEmpty();
    }

    /**
     * Obtém nomes dos itens que não estão em ordem.
     *
     * @return nomes dos itens que não estão em ordem
     */
    public List<String> itensPendentes() {
        List<String> pendentes = new ArrayList<>();
        adicionarSeFalso(pendentes, this.pneus, "pneus");
        adicionarSeFalso(pendentes, this.freios, "freios");
        adicionarSeFalso(pendentes, this.luzes, "luzes");
        adicionarSeFalso(pendentes, this.escapamento, "escapamento");
        adicionarSeFalso(pendentes, this.limpadores, "limpadores");
        adicionarSeFalso(pendentes, this.limpeza, "limpeza");
        adicionarSeFalso(pendentes, this.tanqueCheio, "tanque cheio");
        adicionarSeFalso(pendentes, this.oleoAgua, "óleo e água");
        adicionarSeFalso(pendentes, this.conformidadeLegal, "conformidade legal mecânica e ambiental");
        return pendentes;
    }

    /**
     * Obtém texto gravado no campo de condições da vistoria.
     *
     * @return texto gravado no campo de condições da vistoria
     */
    public String descrever() {
        return String.format("Pneus: %s; freios: %s; luzes: %s; escapamento: %s; limpadores: %s; limpeza: %s;"
                        + " tanque cheio: %s; óleo e água: %s; conformidade legal: %s.",
                ok(this.pneus), ok(this.freios), ok(this.luzes), ok(this.escapamento), ok(this.limpadores), ok(this.limpeza),
                ok(this.tanqueCheio), ok(this.oleoAgua), ok(this.conformidadeLegal));
    }

    /**
     * Adiciona o nome do item à lista quando ele não foi conferido.
     *
     * @param lista    lista de pendências
     * @param conferido situação do item
     * @param nome     nome do item
     */
    private static void adicionarSeFalso(List<String> lista, boolean conferido, String nome) {
        if (!conferido) {
            lista.add(nome);
        }
    }

    /**
     * Converte a situação do item em texto.
     *
     * @param conferido situação do item
     * @return "ok" ou "pendente"
     */
    private static String ok(boolean conferido) {
        return conferido ? "ok" : "pendente";
    }
}
