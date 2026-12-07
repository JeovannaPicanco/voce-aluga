package br.cefet.vocealuga.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Itens conferidos pelo agente na vistoria pré-entrega do carro.
 *
 * @param pneus              pneus em bom estado e calibrados
 * @param freios             freios funcionando
 * @param luzes              luzes funcionando
 * @param escapamento        escapamento em ordem
 * @param limpadores         limpadores de para-brisa funcionando
 * @param limpeza            carro limpo
 * @param tanqueCheio        tanque de combustível cheio
 * @param oleoAgua           níveis de óleo e água conferidos
 * @param conformidadeLegal  documentação e conformidade legal mecânica e ambiental em dia
 */
public record ChecklistVistoria(boolean pneus, boolean freios, boolean luzes, boolean escapamento,
                                boolean limpadores, boolean limpeza, boolean tanqueCheio, boolean oleoAgua,
                                boolean conformidadeLegal) {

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
