package br.cefet.vocealuga.model.entity;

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
     * @return identificador da linha
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id identificador da linha
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return nome do cliente
     */
    public String getNome() {
        return nome;
    }

    /**
     * @param nome nome do cliente
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @return documento brasileiro, quando aplicável
     */
    public String getCpf() {
        return cpf;
    }

    /**
     * @param cpf documento brasileiro, quando aplicável
     */
    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    /**
     * @return data para verificar idade
     */
    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    /**
     * @param dataNascimento data para verificar idade
     */
    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    /**
     * @return contato eletrônico
     */
    public String getEmail() {
        return email;
    }

    /**
     * @param email contato eletrônico
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @return contato telefônico para extensão e aviso de atraso
     */
    public String getTelefone() {
        return telefone;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nome;
    }
}
