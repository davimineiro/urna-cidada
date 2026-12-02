package urna.persistencia;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import urna.voto.TipoVoto;
import urna.voto.Voto;

/**
 * Guarda os votos no Cloud Firestore usando a API REST do Firebase.
 *
 * Caminho dos dados: eleicoes/{sessao}/votos/{idDoVoto}
 * Cada oficina usa uma sessão diferente, então uma votação não mistura com a outra.
 */
public class RepositorioFirebase implements RepositorioVotos {

    private static final String API = "https://firestore.googleapis.com/v1/projects/";

    private final String projectId;
    private final String apiKey;
    private final String sessao;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public RepositorioFirebase(String projectId, String apiKey, String sessao) {
        this.projectId = projectId;
        this.apiKey = apiKey;
        this.sessao = sessao;
    }

    private String urlColecao() {
        return API + projectId + "/databases/(default)/documents/eleicoes/" + sessao + "/votos";
    }

    @Override
    public void salvar(List<Voto> votos) throws IOException {
        for (Voto voto : votos) {
            // usando o id do voto como id do documento, um reenvio não cria voto repetido
            String url = urlColecao() + "?documentId=" + voto.getId() + parametroChave("&");
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(paraJson(voto), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> resp = enviar(req);
            if (resp.statusCode() == 409) {
                continue; // já estava salvo
            }
            if (resp.statusCode() != 200) {
                throw new IOException("Firebase recusou o voto (HTTP " + resp.statusCode() + "): " + resumo(resp.body()));
            }
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Voto> listarTodos() throws IOException {
        List<Voto> votos = new ArrayList<>();
        String token = null;
        do {
            String url = urlColecao() + "?pageSize=300" + parametroChave("&");
            if (token != null) {
                url += "&pageToken=" + URLEncoder.encode(token, StandardCharsets.UTF_8);
            }
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();
            HttpResponse<String> resp = enviar(req);
            if (resp.statusCode() != 200) {
                throw new IOException("Não deu para ler os votos do Firebase (HTTP " + resp.statusCode() + "): "
                        + resumo(resp.body()));
            }

            Map<String, Object> corpo = (Map<String, Object>) Json.ler(resp.body());
            List<Object> documentos = (List<Object>) corpo.get("documents");
            if (documentos != null) {
                for (Object doc : documentos) {
                    votos.add(deJson((Map<String, Object>) doc));
                }
            }
            token = (String) corpo.get("nextPageToken");
        } while (token != null && !token.isEmpty());
        return votos;
    }

    @Override
    public String getDescricao() {
        return "Firebase (projeto " + projectId + ")";
    }

    private HttpResponse<String> enviar(HttpRequest req) throws IOException {
        try {
            return http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Envio interrompido", e);
        }
    }

    private String parametroChave(String separador) {
        return apiKey == null || apiKey.isBlank() ? "" : separador + "key=" + apiKey;
    }

    /** Monta o documento no formato que o Firestore espera. */
    static String paraJson(Voto voto) {
        return "{\"fields\":{"
                + "\"cargo\":{\"stringValue\":" + Json.texto(voto.getCargo()) + "},"
                + "\"tipo\":{\"stringValue\":\"" + voto.getTipo().name() + "\"},"
                + "\"numero\":{\"stringValue\":" + Json.texto(voto.getNumero()) + "},"
                + "\"dataHora\":{\"timestampValue\":\"" + voto.getDataHora() + "\"}"
                + "}}";
    }

    @SuppressWarnings("unchecked")
    static Voto deJson(Map<String, Object> documento) {
        String nome = (String) documento.get("name");
        String id = nome.substring(nome.lastIndexOf('/') + 1);
        Map<String, Object> campos = (Map<String, Object>) documento.get("fields");
        String cargo = valor(campos, "cargo", "stringValue");
        String tipo = valor(campos, "tipo", "stringValue");
        String numero = valor(campos, "numero", "stringValue");
        String dataHora = valor(campos, "dataHora", "timestampValue");
        return Voto.recriar(id, TipoVoto.valueOf(tipo), cargo, numero == null ? "" : numero, Instant.parse(dataHora));
    }

    @SuppressWarnings("unchecked")
    private static String valor(Map<String, Object> campos, String campo, String tipo) {
        Map<String, Object> c = (Map<String, Object>) campos.get(campo);
        return c == null ? null : (String) c.get(tipo);
    }

    private static String resumo(String corpo) {
        if (corpo == null) {
            return "";
        }
        String s = corpo.replaceAll("\\s+", " ");
        return s.length() > 200 ? s.substring(0, 200) + "..." : s;
    }
}
