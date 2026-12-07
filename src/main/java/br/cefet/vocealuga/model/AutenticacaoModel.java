package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.admin.Funcionario;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import br.cefet.vocealuga.model.shared.Sessao;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.HexFormat;

/**
 * Controle de acesso ao sistema.
 * <p>
 * Valida login e senha do funcionário e mantém a {@link Sessao} com o usuário
 * autenticado. As senhas são guardadas como {@code salt$hash}, em que o hash é o
 * SHA-256 do salt concatenado com a senha.
 */
public class AutenticacaoModel extends ModeloBase {

    /** Gerador do salt das senhas. */
    private static final SecureRandom ALEATORIO = new SecureRandom();

    /**
     * Cria o Model com a fábrica de DAOs, o relógio e a sessão informados.
     *
     * @param daos    fábrica de DAOs
     * @param relogio relógio de referência
     * @param sessao  sessão que receberá o usuário autenticado
     */
    public AutenticacaoModel(DAOFactory daos, Clock relogio, Sessao sessao) {
        super(daos, relogio, sessao);
    }

    /**
     * Autentica o funcionário e o registra na sessão.
     *
     * @param login login informado
     * @param senha senha informada
     * @return funcionário autenticado
     */
    public Funcionario entrar(String login, String senha) {
        exigirTexto(login, "o login");
        exigirTexto(senha, "a senha");
        Funcionario funcionario = this.daos.getFuncionarioDAO().buscarPorLogin(login.trim())
                .filter(f -> conferirSenha(senha, f.getSenhaHash()))
                .orElseThrow(() -> new RegraNegocioException("Login ou senha inválidos."));
        if (!Boolean.TRUE.equals(funcionario.getAtivo())) {
            throw new RegraNegocioException("Funcionário inativo não pode acessar o sistema.");
        }
        this.sessao.setUsuario(funcionario);
        this.auditar("LOGIN", "funcionario", funcionario.getId(), null);
        this.notificarObservadores();
        return funcionario;
    }

    /**
     * Encerra a sessão do usuário atual.
     */
    public void sair() {
        if (this.sessao.isAutenticada()) {
            this.auditar("LOGOUT", "funcionario", this.sessao.getUsuarioId(), null);
        }
        this.sessao.setUsuario(null);
        this.notificarObservadores();
    }

    /**
     * Obtém sessão com o usuário autenticado.
     *
     * @return sessão com o usuário autenticado
     */
    public Sessao getSessao() {
        return this.sessao;
    }

    /**
     * Gera o valor a ser gravado em {@code funcionario.senha_hash} para uma senha.
     *
     * @param senha senha em texto puro
     * @return texto no formato {@code salt$hash}
     */
    public static String gerarHash(String senha) {
        byte[] bytes = new byte[8];
        ALEATORIO.nextBytes(bytes);
        String salt = HexFormat.of().formatHex(bytes);
        return salt + "$" + sha256(salt + senha);
    }

    /**
     * Confere uma senha com o valor gravado.
     *
     * @param senha        senha em texto puro
     * @param hashGravado  valor no formato {@code salt$hash}
     * @return {@code true} se a senha corresponde ao hash
     */
    public static boolean conferirSenha(String senha, String hashGravado) {
        if (hashGravado == null || !hashGravado.contains("$")) {
            return false;
        }
        String salt = hashGravado.substring(0, hashGravado.indexOf('$'));
        String esperado = hashGravado.substring(hashGravado.indexOf('$') + 1);
        return MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8),
                sha256(salt + senha).getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Obtém resumo SHA-256 em hexadecimal.
     *
     * @param texto texto a resumir
     * @return resumo SHA-256 em hexadecimal
     */
    private static String sha256(String texto) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
