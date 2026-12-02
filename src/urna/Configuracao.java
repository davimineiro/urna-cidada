package urna;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Lê o config.properties. Se o arquivo não existir, usa os valores padrão. */
public class Configuracao {
    private final Properties props = new Properties();

    public static Configuracao carregar(Path arquivo) throws IOException {
        var cfg = new Configuracao();
        if (Files.exists(arquivo)) {
            try (Reader r = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
                cfg.props.load(r);
            }
        }
        return cfg;
    }

    private String texto(String chave, String padrao) {
        var v = props.getProperty(chave);
        return v == null || v.isBlank() ? padrao : v.trim();
    }

    public String getSessao() {
        String sessao = texto("eleicao.sessao", "oficina-teste");
        if (!sessao.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("eleicao.sessao só pode ter letras sem acento, números, - e _");
        }
        return sessao;
    }

    public String getNomeCargoProporcional() {
        return texto("cargo.proporcional.nome", "Vereador");
    }

    public int getDigitosCargoProporcional() {
        return Integer.parseInt(texto("cargo.proporcional.digitos", "5"));
    }

    public String getNomeCargoMajoritario() {
        return texto("cargo.majoritario.nome", "Prefeito");
    }

    public String getSenhaMesario() {
        return texto("mesario.senha", "1234");
    }

    public String getFirebaseProjectId() {
        return texto("firebase.projectId", "");
    }

    public String getFirebaseApiKey() {
        return texto("firebase.apiKey", "");
    }

    public boolean isFirebaseConfigurado() {
        return !getFirebaseProjectId().isEmpty();
    }
}
