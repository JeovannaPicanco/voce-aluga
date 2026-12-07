package br.cefet.vocealuga.model.dto.customer;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Pessoa que pode reservar, dirigir e pagar uma locação.
 * <p>
 * TransferObject correspondente à tabela {@code cliente}.
 */
public class Cliente {

    /** Identificador da linha. */
    private Long id;
    /** Nome do cliente. */
    private String nome;
    /** Documento brasileiro, quando aplicável. */
    private String cpf;
    /** Data para verificar idade. */
    private LocalDate dataNascimento;
    /** Contato eletrônico. */
    private String email;
    /** Contato telefônico para extensão e aviso de atraso. */
    private String telefone;

    /**
     * Obtém o valor de {@link #id}.
     *
     * @return identificador da linha
     */
    public Long getId() {
        return this.id;
    }

    /**
     * Define o valor de {@link #id}.
     *
     * @param id identificador da linha
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Obtém o valor de {@link #nome}.
     *
     * @return nome do cliente
     */
    public String getNome() {
        return this.nome;
    }

    /**
     * Define o valor de {@link #nome}.
     *
     * @param nome nome do cliente
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Obtém o valor de {@link #cpf}.
     *
     * @return documento brasileiro, quando aplicável
     */
    public String getCpf() {
        return this.cpf;
    }

    /**
     * Define o valor de {@link #cpf}.
     *
     * @param cpf documento brasileiro, quando aplicável
     */
    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    /**
     * Obtém o valor de {@link #dataNascimento}.
     *
     * @return data para verificar idade
     */
    public LocalDate getDataNascimento() {
        return this.dataNascimento;
    }

    /**
     * Define o valor de {@link #dataNascimento}.
     *
     * @param dataNascimento data para verificar idade
     */
    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    /**
     * Obtém o valor de {@link #email}.
     *
     * @return contato eletrônico
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * Define o valor de {@link #email}.
     *
     * @param email contato eletrônico
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Obtém o valor de {@link #telefone}.
     *
     * @return contato telefônico para extensão e aviso de atraso
     */
    public String getTelefone() {
        return this.telefone;
    }

    /**
     * Define o valor de {@link #telefone}.
     *
     * @param telefone contato telefônico para extensão e aviso de atraso
     */
    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cliente outro)) {
            return false;
        }
        return Objects.equals(this.id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return this.nome;
    }
}
