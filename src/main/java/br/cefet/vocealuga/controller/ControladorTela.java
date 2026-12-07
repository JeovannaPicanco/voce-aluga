package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.shared.PersistenciaException;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;

/**
 * Comportamento comum aos controladores das visões.
 * <p>
 * Executa as ações do usuário tratando as recusas de regra de negócio como
 * mensagens na tela e oferece conversões entre os campos da visão e os tipos
 * usados pelo Model.
 */
public abstract class ControladorTela {

    /** Formato de data exibido nas telas. */
    protected static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    /** Formato de data e hora exibido nas telas. */
    protected static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    /** Formato de hora digitado nas telas. */
    protected static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    /** Localidade usada na formatação de moeda. */
    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");

    /**
     * Chamado pelo {@link Navegador} quando a visão deixa de ser exibida. Os
     * controladores que observam algum Model devem cancelar o registro aqui.
     */
    public void aoSair() {
    }

    /**
     * Executa uma ação do usuário, exibindo a mensagem de erro se ela for recusada.
     *
     * @param acao ação a executar
     * @return {@code true} se a ação terminou sem erro
     */
    protected boolean executar(Runnable acao) {
        try {
            acao.run();
            return true;
        } catch (RegraNegocioException e) {
            this.avisar(e.getMessage());
        } catch (PersistenciaException e) {
            this.erro("Falha ao acessar o banco de dados.\n" + e.getMessage());
        } catch (RuntimeException e) {
            this.erro("Erro inesperado: " + e.getMessage());
        }
        return false;
    }

    /**
     * Exibe uma mensagem informativa.
     *
     * @param mensagem texto informativo
     */
    protected void informar(String mensagem) {
        new Alert(Alert.AlertType.INFORMATION, mensagem, ButtonType.OK).showAndWait();
    }

    /**
     * Exibe um aviso de regra de negócio.
     *
     * @param mensagem aviso de regra de negócio
     */
    protected void avisar(String mensagem) {
        new Alert(Alert.AlertType.WARNING, mensagem, ButtonType.OK).showAndWait();
    }

    /**
     * Exibe uma mensagem de erro.
     *
     * @param mensagem descrição do erro
     */
    protected void erro(String mensagem) {
        new Alert(Alert.AlertType.ERROR, mensagem, ButtonType.OK).showAndWait();
    }

    /**
     * Pede confirmação ao usuário.
     *
     * @param mensagem pergunta exibida
     * @return {@code true} se o usuário confirmou
     */
    protected boolean confirmar(String mensagem) {
        Optional<ButtonType> resposta = new Alert(Alert.AlertType.CONFIRMATION, mensagem,
                ButtonType.YES, ButtonType.NO).showAndWait();
        return resposta.isPresent() && resposta.get() == ButtonType.YES;
    }

    /**
     * Pede um texto ao usuário.
     *
     * @param titulo   título da janela
     * @param pergunta texto da pergunta
     * @return texto digitado, se o usuário confirmou
     */
    protected Optional<String> perguntar(String titulo, String pergunta) {
        TextInputDialog dialogo = new TextInputDialog();
        dialogo.setTitle(titulo);
        dialogo.setHeaderText(null);
        dialogo.setContentText(pergunta);
        return dialogo.showAndWait().map(String::trim);
    }

    /**
     * Combina a data de um seletor com a hora digitada em um campo.
     *
     * @param data  seletor de data
     * @param hora  campo com hora no formato HH:mm; vazio significa 00:00
     * @param campo nome do campo, usado na mensagem de erro
     * @return data e hora informadas
     */
    protected LocalDateTime lerDataHora(DatePicker data, TextField hora, String campo) {
        if (data.getValue() == null) {
            throw new RegraNegocioException("Informe a data de " + campo + ".");
        }
        String texto = hora.getText() == null ? "" : hora.getText().trim();
        if (texto.isEmpty()) {
            return data.getValue().atStartOfDay();
        }
        try {
            return data.getValue().atTime(LocalTime.parse(texto, FORMATO_HORA));
        } catch (DateTimeParseException e) {
            throw new RegraNegocioException("Hora de " + campo + " inválida. Use o formato HH:mm.");
        }
    }

    /**
     * Lê o valor monetário digitado no campo.
     *
     * @param campo campo com valor monetário digitado, aceitando vírgula ou ponto
     * @param nome  nome do campo, usado na mensagem de erro
     * @return valor informado
     */
    protected BigDecimal lerValor(TextField campo, String nome) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.contains(",")) {
            texto = texto.replace(".", "").replace(",", ".");
        }
        try {
            return new BigDecimal(texto);
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("Valor inválido em " + nome + ".");
        }
    }

    /**
     * Lê o número inteiro digitado no campo.
     *
     * @param campo campo com número inteiro
     * @param nome  nome do campo, usado na mensagem de erro
     * @return número informado
     */
    protected Integer lerInteiro(TextField campo, String nome) {
        try {
            return Integer.valueOf(campo.getText().trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new RegraNegocioException("Número inválido em " + nome + ".");
        }
    }

    /**
     * Define o conteúdo de uma coluna de tabela a partir de cada linha.
     *
     * @param coluna coluna da tabela
     * @param valor  função que extrai o texto exibido a partir da linha
     * @param <T>    tipo das linhas da tabela
     */
    protected static <T> void coluna(TableColumn<T, String> coluna, Function<T, String> valor) {
        coluna.setCellValueFactory(celula -> new SimpleStringProperty(valor.apply(celula.getValue())));
    }

    /**
     * Formata um valor monetário em reais.
     *
     * @param valor valor monetário
     * @return valor no formato R$ 1.234,56
     */
    protected static String moeda(BigDecimal valor) {
        return valor == null ? "" : NumberFormat.getCurrencyInstance(BRASIL).format(valor);
    }

    /**
     * Formata uma data.
     *
     * @param data data
     * @return data no formato dd/MM/yyyy
     */
    protected static String formatar(LocalDate data) {
        return data == null ? "" : data.format(FORMATO_DATA);
    }

    /**
     * Formata uma data e hora.
     *
     * @param dataHora data e hora
     * @return data e hora no formato dd/MM/yyyy HH:mm
     */
    protected static String formatar(LocalDateTime dataHora) {
        return dataHora == null ? "" : dataHora.format(FORMATO_DATA_HORA);
    }
}
