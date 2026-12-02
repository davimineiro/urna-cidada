package urna;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import urna.eleicao.Apuracao;
import urna.eleicao.CarregadorDados;
import urna.eleicao.Eleicao;
import urna.eleicao.ResultadoCargo;
import urna.modelo.Cargo;
import urna.modelo.CargoMajoritario;
import urna.modelo.CargoProporcional;
import urna.persistencia.Json;
import urna.persistencia.RepositorioArquivo;
import urna.persistencia.RepositorioFirebase;
import urna.voto.TipoVoto;
import urna.voto.Voto;

/**
 * Testes das regras da urna. Sem JUnit pra nao precisar baixar nada,
 * roda com testar.bat e se algum falhar aparece FALHOU.
 */
public class TesteUrna {

    private static int passou;
    private static int falhou;

    private static final Cargo VEREADOR = new CargoProporcional("Vereador", 5);
    private static final Cargo PREFEITO = new CargoMajoritario("Prefeito");

    public static void main(String[] args) throws Exception {
        Eleicao e = new Eleicao("teste", List.of(VEREADOR, PREFEITO));
        CarregadorDados.carregar(e, Path.of("dados", "partidos.csv"), Path.of("dados", "candidatos.csv"));

        // regras de voto
        verificar("vereador existente vira voto nominal",
                e.montarVoto(VEREADOR, "91001").getTipo() == TipoVoto.NOMINAL);
        verificar("só os 2 dígitos do partido vira voto de legenda",
                e.montarVoto(VEREADOR, "92").getTipo() == TipoVoto.LEGENDA);
        verificar("candidato inexistente de partido existente vai para a legenda",
                tipoENumero(e.montarVoto(VEREADOR, "92999"), TipoVoto.LEGENDA, "92"));
        verificar("partido inexistente vira voto nulo",
                e.montarVoto(VEREADOR, "12345").getTipo() == TipoVoto.NULO);
        verificar("número incompleto ainda não pode ser confirmado",
                e.montarVoto(VEREADOR, "910") == null);
        verificar("2 dígitos de partido inexistente não confirma",
                e.montarVoto(VEREADOR, "12") == null);
        verificar("prefeito existente vira voto nominal",
                e.montarVoto(PREFEITO, "95").getTipo() == TipoVoto.NOMINAL);
        verificar("prefeito inexistente vira nulo (não tem legenda no majoritário)",
                e.montarVoto(PREFEITO, "12").getTipo() == TipoVoto.NULO);
        verificar("prefeito com 1 dígito ainda não confirma",
                e.montarVoto(PREFEITO, "9") == null);
        verificar("voto em branco", e.votoEmBranco(PREFEITO).getTipo() == TipoVoto.BRANCO);
        verificar("prefeito mostra o vice na tela",
                e.montarVoto(PREFEITO, "91").getLinhasTela(e).toString().contains("Vice-prefeito: Caio Pixel"));

        // apuracao
        List<Voto> votos = new ArrayList<>();
        votos.add(e.montarVoto(VEREADOR, "91001"));
        votos.add(e.montarVoto(VEREADOR, "91001"));
        votos.add(e.montarVoto(VEREADOR, "91002"));
        votos.add(e.montarVoto(VEREADOR, "91"));      // legenda PTEC
        votos.add(e.montarVoto(VEREADOR, "12345"));   // nulo
        votos.add(e.votoEmBranco(VEREADOR));
        votos.add(e.montarVoto(PREFEITO, "91"));
        votos.add(e.montarVoto(PREFEITO, "91"));
        votos.add(e.montarVoto(PREFEITO, "92"));
        votos.add(e.montarVoto(PREFEITO, "00"));      // nulo

        Apuracao ap = new Apuracao(e, votos);
        ResultadoCargo ver = ap.getResultado(VEREADOR);
        ResultadoCargo pre = ap.getResultado(PREFEITO);
        verificar("Gabi Código tem 2 votos", ver.getVotosCandidato("91001") == 2);
        verificar("PTEC tem 4 votos (3 nominais + 1 legenda)", ver.getVotosPartido("91") == 4);
        verificar("vereador: 4 válidos, 1 branco, 1 nulo",
                ver.getValidos() == 4 && ver.getBrancos() == 1 && ver.getNulos() == 1 && ver.getTotal() == 6);
        verificar("prefeito: 3 válidos e 1 nulo", pre.getValidos() == 3 && pre.getNulos() == 1);
        String boletim = ap.gerarBoletim("teste");
        verificar("boletim aponta vitória em 1º turno com 66,7%",
                boletim.contains("Ana Bytes teria 66,7%") && boletim.contains("primeiro turno"));
        verificar("zerésima: boletim sem votos sai zerado",
                new Apuracao(e, List.of()).getResultado(PREFEITO).getTotal() == 0);

        // arquivo local
        Path temp = Files.createTempFile("votos", ".csv");
        Files.delete(temp);
        RepositorioArquivo arquivo = new RepositorioArquivo(temp);
        arquivo.salvar(votos.subList(0, 3));
        arquivo.salvar(votos.subList(3, votos.size()));
        List<Voto> lidos = arquivo.listarTodos();
        verificar("arquivo devolve os 10 votos", lidos.size() == 10);
        verificar("arquivo preserva id e tipo",
                lidos.get(3).getId().equals(votos.get(3).getId()) && lidos.get(3).getTipo() == TipoVoto.LEGENDA);
        arquivo.limpar();

        // formato do firebase
        Voto v = e.montarVoto(PREFEITO, "93");
        @SuppressWarnings("unchecked")
        Map<String, Object> doc = (Map<String, Object>) Json.ler(
                "{\"name\":\"projects/x/databases/(default)/documents/eleicoes/teste/votos/" + v.getId() + "\","
                + "\"fields\":"
                + jsonCampos(v) + "}");
        Voto volta = recriarDoFirebase(doc);
        verificar("voto vai e volta do formato do Firestore igual",
                volta.getId().equals(v.getId()) && volta.getNumero().equals("93")
                        && volta.getTipo() == TipoVoto.NOMINAL && volta.getDataHora().equals(v.getDataHora()));
        verificar("JSON com acento e aspas",
                "João \"Zé\"".equals(Json.ler(Json.texto("João \"Zé\""))));

        System.out.println();
        System.out.println(passou + " testes passaram, " + falhou + " falharam.");
        if (falhou > 0) {
            System.exit(1);
        }
    }

    private static boolean tipoENumero(Voto v, TipoVoto tipo, String numero) {
        return v != null && v.getTipo() == tipo && v.getNumero().equals(numero);
    }

    /** Pega só o objeto "fields" do JSON que a urna mandaria ao Firestore. */
    private static String jsonCampos(Voto v) throws Exception {
        java.lang.reflect.Method m = RepositorioFirebase.class.getDeclaredMethod("paraJson", Voto.class);
        m.setAccessible(true);
        String json = (String) m.invoke(null, v);
        return json.substring("{\"fields\":".length(), json.length() - 1);
    }

    private static Voto recriarDoFirebase(Map<String, Object> doc) throws Exception {
        java.lang.reflect.Method m = RepositorioFirebase.class.getDeclaredMethod("deJson", Map.class);
        m.setAccessible(true);
        return (Voto) m.invoke(null, doc);
    }

    private static void verificar(String descricao, boolean ok) {
        if (ok) {
            passou++;
            System.out.println("ok      " + descricao);
        } else {
            falhou++;
            System.out.println("FALHOU  " + descricao);
        }
    }
}
