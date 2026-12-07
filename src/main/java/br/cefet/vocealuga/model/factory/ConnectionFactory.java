package br.cefet.vocealuga.model.factory;

import br.cefet.vocealuga.model.dao.PersistenciaException;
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
            throw new PersistenciaException("Não foi possível ler database.properties", e);
        }
        url = System.getProperty("db.url", propriedades.getProperty("db.url"));
        usuario = System.getProperty("db.usuario", propriedades.getProperty("db.usuario"));
        senha = System.getProperty("db.senha", propriedades.getProperty("db.senha"));
    }

    /**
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
        Connection daTransacao = conexaoDaTransacao.get();
        if (daTransacao != null) {
            return daTransacao;
        }
        return abrir();
    }

    /**
     * Devolve uma conexão obtida com {@link #obterConexao()}. A conexão só é
     * fechada se não pertencer a uma transação em andamento.
     *
     * @param conexao conexão a devolver
     */
    public void liberar(Connection conexao) {
        if (conexao == null || conexao == conexaoDaTransacao.get()) {
            return;
        }
        try {
            conexao.close();
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao fechar a conexão", e);
        }
    }

    /**
     * @return {@code true} se há uma transação aberta na thread atual
     */
    public boolean emTransacao() {
        return conexaoDaTransacao.get() != null;
    }

    /**
     * Abre uma transação associada à thread atual.
     */
    public void iniciarTransacao() {
        Connection conexao = abrir();
        try {
            conexao.setAutoCommit(false);
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao iniciar a transação", e);
        }
        conexaoDaTransacao.set(conexao);
    }

    /**
     * Confirma e encerra a transação da thread atual.
     */
    public void confirmarTransacao() {
        Connection conexao = conexaoDaTransacao.get();
        try {
            conexao.commit();
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao confirmar a transação", e);
        } finally {
            encerrar(conexao);
        }
    }

    /**
     * Desfaz e encerra a transação da thread atual.
     */
    public void desfazerTransacao() {
        Connection conexao = conexaoDaTransacao.get();
        if (conexao == null) {
            return;
        }
        try {
            conexao.rollback();
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao desfazer a transação", e);
        } finally {
            encerrar(conexao);
        }
    }

    /**
     * Desassocia a conexão da thread e a fecha.
     *
     * @param conexao conexão da transação
     */
    private void encerrar(Connection conexao) {
        conexaoDaTransacao.remove();
        try {
            conexao.close();
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao fechar a conexão", e);
        }
    }

    /**
     * @return nova conexão com o banco
     */
    private Connection abrir() {
        try {
            return DriverManager.getConnection(url, usuario, senha);
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível conectar ao banco de dados em " + url, e);
        }
    }
}
