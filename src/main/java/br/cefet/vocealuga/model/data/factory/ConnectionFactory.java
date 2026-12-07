package br.cefet.vocealuga.model.data.factory;

import br.cefet.vocealuga.model.shared.PersistenciaException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fábrica de conexões com o banco de dados.
 * <p>
 * Lê os dados de acesso de {@code database.properties}, que podem ser sobrescritos
 * pelas propriedades de sistema {@code db.url}, {@code db.usuario} e {@code db.senha}.
 * Quando há uma transação aberta na thread atual, todas as solicitações de conexão
 * recebem a mesma conexão, para que os DAOs participem da mesma unidade de trabalho.
 */
public final class ConnectionFactory {

    /** Instância única. */
    private static final ConnectionFactory INSTANCIA = new ConnectionFactory();

    /** Conexão da transação aberta em cada thread. */
    private final ThreadLocal<Connection> conexaoDaTransacao = new ThreadLocal<>();
    /** Endereço JDBC do banco. */
    private final String url;
    /** Usuário do banco. */
    private final String usuario;
    /** Senha do banco. */
    private final String senha;

    /**
     * Lê as configurações de acesso ao banco.
     */
    private ConnectionFactory() {
        Properties propriedades = new Properties();
        try (InputStream entrada = ConnectionFactory.class.getResourceAsStream("/br/cefet/vocealuga/database.properties")) {
            if (entrada != null) {
                propriedades.load(entrada);
            }
        } catch (IOException e) {
            throw new PersistenciaException("Unable to read database.properties", e);
        }
        this.url = System.getProperty("db.url", propriedades.getProperty("db.url"));
        this.usuario = System.getProperty("db.usuario", propriedades.getProperty("db.usuario"));
        this.senha = System.getProperty("db.senha", propriedades.getProperty("db.senha"));
    }

    /**
     * Obtém instância única da fábrica.
     *
     * @return instância única da fábrica
     */
    public static ConnectionFactory getInstancia() {
        return INSTANCIA;
    }

    /**
     * Fornece uma conexão: a da transação corrente, se houver, ou uma nova.
     *
     * @return conexão aberta
     */
    public Connection obterConexao() {
        Connection daTransacao = this.conexaoDaTransacao.get();
        if (daTransacao != null) {
            return daTransacao;
        }
        return this.abrir();
    }

    /**
     * Devolve uma conexão obtida com {@link #obterConexao()}. A conexão só é
     * fechada se não pertencer a uma transação em andamento.
     *
     * @param conexao conexão a devolver
     */
    public void liberar(Connection conexao) {
        if (conexao == null || conexao == this.conexaoDaTransacao.get()) {
            return;
        }
        try {
            conexao.close();
        } catch (SQLException e) {
            throw new PersistenciaException("Failed to close the connection", e);
        }
    }

    /**
     * Verifica se há uma transação aberta na thread atual.
     *
     * @return {@code true} se há uma transação aberta na thread atual
     */
    public boolean emTransacao() {
        return this.conexaoDaTransacao.get() != null;
    }

    /**
     * Abre uma transação associada à thread atual.
     */
    public void iniciarTransacao() {
        Connection conexao = this.abrir();
        try {
            conexao.setAutoCommit(false);
        } catch (SQLException e) {
            throw new PersistenciaException("Failed to start the transaction", e);
        }
        this.conexaoDaTransacao.set(conexao);
    }

    /**
     * Confirma e encerra a transação da thread atual.
     */
    public void confirmarTransacao() {
        Connection conexao = this.conexaoDaTransacao.get();
        try {
            conexao.commit();
        } catch (SQLException e) {
            throw new PersistenciaException("Failed to commit the transaction", e);
        } finally {
            this.encerrar(conexao);
        }
    }

    /**
     * Desfaz e encerra a transação da thread atual.
     */
    public void desfazerTransacao() {
        Connection conexao = this.conexaoDaTransacao.get();
        if (conexao == null) {
            return;
        }
        try {
            conexao.rollback();
        } catch (SQLException e) {
            throw new PersistenciaException("Failed to roll back the transaction", e);
        } finally {
            this.encerrar(conexao);
        }
    }

    /**
     * Desassocia a conexão da thread e a fecha.
     *
     * @param conexao conexão da transação
     */
    private void encerrar(Connection conexao) {
        this.conexaoDaTransacao.remove();
        try {
            conexao.close();
        } catch (SQLException e) {
            throw new PersistenciaException("Failed to close the connection", e);
        }
    }

    /**
     * Obtém nova conexão com o banco.
     *
     * @return nova conexão com o banco
     */
    private Connection abrir() {
        try {
            return DriverManager.getConnection(this.url, this.usuario, this.senha);
        } catch (SQLException e) {
            throw new PersistenciaException("Unable to connect to the database at " + this.url, e);
        }
    }
}
