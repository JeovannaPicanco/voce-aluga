package br.cefet.vocealuga.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Resultado da execução de uma rotina operacional, como a alocação diária ou a
 * verificação de atrasos, exibido ao gerente após a execução.
 */
public class RelatorioRotina {

    /** Nome da rotina executada. */
    private final String titulo;
    /** Ações e situações registradas pela rotina. */
    private final List<String> linhas = new ArrayList<>();

    /**
     * @param titulo nome da rotina executada
     */
    public RelatorioRotina(String titulo) {
        this.titulo = titulo;
    }

    /**
     * Acrescenta uma linha ao relatório.
     *
     * @param linha texto descrevendo uma ação ou situação encontrada
     */
    public void adicionar(String linha) {
        linhas.add(linha);
    }

    /**
     * @return nome da rotina executada
     */
    public String getTitulo() {
        return titulo;
    }

    /**
     * @return linhas do relatório, na ordem em que foram registradas
     */
    public List<String> getLinhas() {
        return Collections.unmodifiableList(linhas);
    }

    /**
     * @return relatório em texto corrido, com o título na primeira linha
     */
    public String formatar() {
        StringBuilder texto = new StringBuilder(titulo).append('\n');
        if (linhas.isEmpty()) {
            texto.append("Nenhuma ação necessária.");
        }
        for (String linha : linhas) {
            texto.append("- ").append(linha).append('\n');
        }
        return texto.toString();
    }
}
