package br.cefet.vocealuga.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Itens conferidos pelo agente na vistoria pré-entrega do carro (RF44, RN27, RNF11).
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
     * @return {@code true} se todos os itens foram conferidos e estão em ordem
     */
    public boolean aprovada() {
        return itensPendentes().isEmpty();
    }

    /**
     * @return nomes dos itens que não estão em ordem
     */
    public List<String> itensPendentes() {
        List<String> pendentes = new ArrayList<>();
        adicionarSeFalso(pendentes, pneus, "pneus");
        adicionarSeFalso(pendentes, freios, "freios");
        adicionarSeFalso(pendentes, luzes, "luzes");
        adicionarSeFalso(pendentes, escapamento, "escapamento");
        adicionarSeFalso(pendentes, limpadores, "limpadores");
        adicionarSeFalso(pendentes, limpeza, "limpeza");
        adicionarSeFalso(pendentes, tanqueCheio, "tanque cheio");
        adicionarSeFalso(pendentes, oleoAgua, "óleo e água");
        adicionarSeFalso(pendentes, conformidadeLegal, "conformidade legal mecânica e ambiental");
        return pendentes;
    }

    /**
     * @return texto gravado no campo de condições da vistoria
     */
    public String descrever() {
        return String.format("Pneus: %s; freios: %s; luzes: %s; escapamento: %s; limpadores: %s; limpeza: %s;"
                        + " tanque cheio: %s; óleo e água: %s; conformidade legal: %s.",
                ok(pneus), ok(freios), ok(luzes), ok(escapamento), ok(limpadores), ok(limpeza),
                ok(tanqueCheio), ok(oleoAgua), ok(conformidadeLegal));
    }

    /**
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
     * @param conferido situação do item
     * @return "ok" ou "pendente"
     */
    private static String ok(boolean conferido) {
        return conferido ? "ok" : "pendente";
    }
}
