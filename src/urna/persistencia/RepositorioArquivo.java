package urna.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import urna.voto.TipoVoto;
import urna.voto.Voto;

/** Guarda os votos num CSV. Funciona sem internet. */
public class RepositorioArquivo implements RepositorioVotos {

    private static final String CABECALHO = "id;dataHora;cargo;tipo;numero";

    private final Path arquivo;

    public RepositorioArquivo(Path arquivo) {
        this.arquivo = arquivo;
    }

    @Override
    public synchronized void salvar(List<Voto> votos) throws IOException {
        if (votos.isEmpty()) {
            return;
        }
        if (arquivo.getParent() != null) {
            Files.createDirectories(arquivo.getParent());
        }
        StringBuilder sb = new StringBuilder();
        if (!Files.exists(arquivo) || Files.size(arquivo) == 0) {
            sb.append(CABECALHO).append(System.lineSeparator());
        }
        for (Voto v : votos) {
            sb.append(v.getId()).append(';')
              .append(v.getDataHora()).append(';')
              .append(v.getCargo()).append(';')
              .append(v.getTipo()).append(';')
              .append(v.getNumero())
              .append(System.lineSeparator());
        }
        Files.writeString(arquivo, sb.toString(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    @Override
    public synchronized List<Voto> listarTodos() throws IOException {
        List<Voto> votos = new ArrayList<>();
        if (!Files.exists(arquivo)) {
            return votos;
        }
        for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
            if (linha.isBlank() || linha.startsWith("id;")) {
                continue;
            }
            String[] c = linha.split(";", -1);
            if (c.length < 5) {
                continue; // linha quebrada, por exemplo se o programa fechou no meio da gravação
            }
            votos.add(Voto.recriar(c[0], TipoVoto.valueOf(c[3]), c[2], c[4], Instant.parse(c[1])));
        }
        return votos;
    }

    /** Apaga o arquivo. Usado para limpar a fila de votos pendentes. */
    public synchronized void limpar() throws IOException {
        Files.deleteIfExists(arquivo);
    }

    @Override
    public String getDescricao() {
        return "arquivo local (" + arquivo + ")";
    }
}
