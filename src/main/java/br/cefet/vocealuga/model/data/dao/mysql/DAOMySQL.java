package br.cefet.vocealuga.model.data.dao.mysql;

import br.cefet.vocealuga.model.data.factory.ConnectionFactory;
import br.cefet.vocealuga.model.shared.PersistenciaException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Base dos DAOs JDBC.
 * <p>
 * Concentra a obtenção e devolução de conexões, a passagem de parâmetros e a
 * leitura de colunas que podem ser nulas, deixando cada DAO apenas com o SQL e o
 * mapeamento de suas colunas.
 */
public abstract class DAOMySQL {

    /**
     * Converte a linha corrente de um {@link ResultSet} em um objeto.
     *
     * @param <T> tipo produzido
     */
    @FunctionalInterface
    protected interface MapeadorLinha<T> {

        /**
         * Converte a linha corrente do resultado em um objeto.
         *
         * @param rs resultado posicionado na linha
         * @return objeto montado a partir da linha
         * @throws SQLException se uma coluna não puder ser lida
         */
        T mapear(ResultSet rs) throws SQLException;
    }

    /**
     * Executa uma consulta e mapeia todas as linhas.
     *
     * @param sql        comando com marcadores {@code ?}
     * @param mapeador   conversor de linha
     * @param parametros valores dos marcadores, na ordem
     * @param <T>        tipo produzido
     * @return lista com um objeto por linha
     */
    protected <T> List<T> consultar(String sql, MapeadorLinha<T> mapeador, Object... parametros) {
        ConnectionFactory fabrica = ConnectionFactory.getInstancia();
        Connection conexao = fabrica.obterConexao();
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            this.preencher(comando, parametros);
            try (ResultSet rs = comando.executeQuery()) {
                List<T> resultado = new ArrayList<>();
                while (rs.next()) {
                    resultado.add(mapeador.mapear(rs));
                }
                return resultado;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error querying: " + e.getMessage(), e);
        } finally {
            fabrica.liberar(conexao);
        }
    }

    /**
     * Executa uma consulta que deve retornar no máximo uma linha.
     *
     * @param sql        comando com marcadores {@code ?}
     * @param mapeador   conversor de linha
     * @param parametros valores dos marcadores, na ordem
     * @param <T>        tipo produzido
     * @return o objeto da primeira linha, se houver
     */
    protected <T> Optional<T> consultarUm(String sql, MapeadorLinha<T> mapeador, Object... parametros) {
        List<T> lista = this.consultar(sql, mapeador, parametros);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    /**
     * Executa uma consulta cujo resultado é um único número, como {@code COUNT} ou {@code SUM}.
     *
     * @param sql        comando com marcadores {@code ?}
     * @param parametros valores dos marcadores, na ordem
     * @return valor da primeira coluna da primeira linha, ou zero se for nulo
     */
    protected long consultarNumero(String sql, Object... parametros) {
        return this.consultarUm(sql, rs -> rs.getLong(1), parametros).orElse(0L);
    }

    /**
     * Executa um comando de alteração.
     *
     * @param sql        comando com marcadores {@code ?}
     * @param parametros valores dos marcadores, na ordem
     * @return quantidade de linhas afetadas
     */
    protected int executar(String sql, Object... parametros) {
        ConnectionFactory fabrica = ConnectionFactory.getInstancia();
        Connection conexao = fabrica.obterConexao();
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            this.preencher(comando, parametros);
            return comando.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error writing: " + e.getMessage(), e);
        } finally {
            fabrica.liberar(conexao);
        }
    }

    /**
     * Executa um {@code INSERT} e devolve a chave gerada pelo banco.
     *
     * @param sql        comando com marcadores {@code ?}
     * @param parametros valores dos marcadores, na ordem
     * @return identificador gerado
     */
    protected Long inserirRetornandoId(String sql, Object... parametros) {
        ConnectionFactory fabrica = ConnectionFactory.getInstancia();
        Connection conexao = fabrica.obterConexao();
        try (PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            this.preencher(comando, parametros);
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (!chaves.next()) {
                    throw new PersistenciaException("The database did not return the generated key");
                }
                return chaves.getLong(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error inserting: " + e.getMessage(), e);
        } finally {
            fabrica.liberar(conexao);
        }
    }

    /**
     * Atribui os parâmetros ao comando, gravando enums pelo nome da constante.
     *
     * @param comando    comando preparado
     * @param parametros valores dos marcadores, na ordem
     * @throws SQLException se algum valor não puder ser atribuído
     */
    private void preencher(PreparedStatement comando, Object... parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            Object valor = parametros[i];
            if (valor instanceof Enum<?> constante) {
                valor = constante.name();
            }
            comando.setObject(i + 1, valor);
        }
    }

    /**
     * Lê valor da coluna, ou nulo.
     *
     * @param rs     resultado posicionado na linha
     * @param coluna nome da coluna
     * @return valor da coluna, ou nulo
     * @throws SQLException se a coluna não puder ser lida
     */
    protected static Long lerLong(ResultSet rs, String coluna) throws SQLException {
        long valor = rs.getLong(coluna);
        return rs.wasNull() ? null : valor;
    }

    /**
     * Lê valor da coluna, ou nulo.
     *
     * @param rs     resultado posicionado na linha
     * @param coluna nome da coluna
     * @return valor da coluna, ou nulo
     * @throws SQLException se a coluna não puder ser lida
     */
    protected static Integer lerInteger(ResultSet rs, String coluna) throws SQLException {
        int valor = rs.getInt(coluna);
        return rs.wasNull() ? null : valor;
    }

    /**
     * Lê valor da coluna, ou nulo.
     *
     * @param rs     resultado posicionado na linha
     * @param coluna nome da coluna
     * @return valor da coluna, ou nulo
     * @throws SQLException se a coluna não puder ser lida
     */
    protected static Boolean lerBoolean(ResultSet rs, String coluna) throws SQLException {
        boolean valor = rs.getBoolean(coluna);
        return rs.wasNull() ? null : valor;
    }

    /**
     * Lê valor da coluna, ou nulo.
     *
     * @param rs     resultado posicionado na linha
     * @param coluna nome da coluna
     * @return valor da coluna, ou nulo
     * @throws SQLException se a coluna não puder ser lida
     */
    protected static LocalDate lerData(ResultSet rs, String coluna) throws SQLException {
        return rs.getObject(coluna, LocalDate.class);
    }

    /**
     * Lê valor da coluna, ou nulo.
     *
     * @param rs     resultado posicionado na linha
     * @param coluna nome da coluna
     * @return valor da coluna, ou nulo
     * @throws SQLException se a coluna não puder ser lida
     */
    protected static LocalDateTime lerDataHora(ResultSet rs, String coluna) throws SQLException {
        return rs.getObject(coluna, LocalDateTime.class);
    }

    /**
     * Lê constante correspondente ao texto da coluna, ou nulo.
     *
     * @param rs     resultado posicionado na linha
     * @param coluna nome da coluna
     * @param tipo   classe do enum
     * @param <E>    tipo do enum
     * @return constante correspondente ao texto da coluna, ou nulo
     * @throws SQLException se a coluna não puder ser lida
     */
    protected static <E extends Enum<E>> E lerEnum(ResultSet rs, String coluna, Class<E> tipo) throws SQLException {
        String valor = rs.getString(coluna);
        return valor == null ? null : Enum.valueOf(tipo, valor);
    }
}
