package br.cefet.vocealuga.model.dto.operation;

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
     * Cria o relatório de uma rotina com o título informado.
     *
     * @param titulo {@link #titulo}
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
        this.linhas.add(linha);
    }

    /**
     * Obtém o valor de {@link #titulo}.
     *
     * @return nome da rotina executada
     */
    public String getTitulo() {
        return this.titulo;
    }

    /**
     * Obtém o valor de {@link #linhas}.
     *
     * @return linhas do relatório, na ordem em que foram registradas
     */
    public List<String> getLinhas() {
        return Collections.unmodifiableList(this.linhas);
    }

    /**
     * Obtém relatório em texto corrido, com o título na primeira linha.
     *
     * @return relatório em texto corrido, com o título na primeira linha
     */
    public String formatar() {
        StringBuilder texto = new StringBuilder(this.titulo).append('\n');
        if (this.linhas.isEmpty()) {
            texto.append("Nenhuma ação necessária.");
        }
        for (String linha : this.linhas) {
            texto.append("- ").append(linha).append('\n');
        }
        return texto.toString();
    }
}
