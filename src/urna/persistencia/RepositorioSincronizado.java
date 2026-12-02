package urna.persistencia;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import urna.voto.Voto;

/**
 * Arquivo local + Firebase. O voto vai primeiro pro arquivo (nao depende
 * de internet) e depois sobe numa thread separada pra tela nao travar.
 * Se a internet cair fica na fila de pendentes e vai junto com o proximo eleitor.
 */
public class RepositorioSincronizado implements RepositorioVotos {

    private final RepositorioArquivo local;
    private final RepositorioArquivo pendentes;
    private final RepositorioVotos nuvem;
    private final ExecutorService envio = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "envio-firebase");
        t.setDaemon(true);
        return t;
    });

    private volatile String situacao = "nenhum voto enviado ainda";
    private volatile String ultimaOrigem;

    public RepositorioSincronizado(RepositorioArquivo local, RepositorioArquivo pendentes, RepositorioVotos nuvem) {
        this.local = local;
        this.pendentes = pendentes;
        this.nuvem = nuvem;
        this.ultimaOrigem = nuvem.getDescricao();
    }

    @Override
    public void salvar(List<Voto> votos) throws IOException {
        local.salvar(votos);
        List<Voto> copia = new ArrayList<>(votos);
        envio.submit(() -> enviarParaNuvem(copia));
    }

    private void enviarParaNuvem(List<Voto> votos) {
        try {
            List<Voto> atrasados = pendentes.listarTodos();
            if (!atrasados.isEmpty()) {
                nuvem.salvar(atrasados);
                pendentes.limpar();
            }
            nuvem.salvar(votos);
            situacao = "nuvem em dia";
        } catch (IOException | RuntimeException e) {
            try {
                pendentes.salvar(votos);
            } catch (IOException ignorada) {
                // o voto continua no arquivo local de qualquer forma
            }
            situacao = "sem conexão com o Firebase, votos guardados para reenvio (" + e.getMessage() + ")";
        }
    }

    /**
     * Para a apuração, tenta ler da nuvem, que junta todas as urnas da oficina.
     * Se não conseguir, usa o arquivo local desta máquina.
     */
    @Override
    public List<Voto> listarTodos() throws IOException {
        try {
            Map<String, Voto> porId = new LinkedHashMap<>();
            for (Voto v : nuvem.listarTodos()) {
                porId.put(v.getId(), v);
            }
            for (Voto v : pendentes.listarTodos()) {
                porId.putIfAbsent(v.getId(), v);
            }
            ultimaOrigem = nuvem.getDescricao() + " + pendentes desta urna";
            return new ArrayList<>(porId.values());
        } catch (IOException | RuntimeException e) {
            ultimaOrigem = local.getDescricao() + " (Firebase indisponível: " + e.getMessage() + ")";
            return local.listarTodos();
        }
    }

    public String getSituacao() {
        return situacao;
    }

    @Override
    public String getDescricao() {
        return ultimaOrigem;
    }
}
