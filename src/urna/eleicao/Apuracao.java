package urna.eleicao;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import urna.modelo.Candidato;
import urna.modelo.Cargo;
import urna.modelo.Partido;
import urna.voto.Voto;

/**
 * Conta os votos e monta o boletim de urna. Se nenhum voto foi registrado
 * ainda, o boletim sai zerado, que é a "zerésima" da urna real.
 */
public class Apuracao {
    private final Eleicao eleicao;
    private final Map<String, ResultadoCargo> resultados = new LinkedHashMap<>();

    public Apuracao(Eleicao eleicao, List<Voto> votos) {
        this.eleicao = eleicao;
        for (Cargo cargo : eleicao.getCargos()) {
            resultados.put(cargo.getNome().toLowerCase(), new ResultadoCargo(cargo));
        }
        for (Voto voto : votos) {
            var res = resultados.get(voto.getCargo().toLowerCase());
            if (res != null) voto.contabilizar(res);
        }
    }

    public ResultadoCargo getResultado(Cargo cargo) {
        return resultados.get(cargo.getNome().toLowerCase());
    }

    public String gerarBoletim(String origemDosVotos) {
        var sb = new StringBuilder();
        String agora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        sb.append("BOLETIM DE URNA - URNA CIDADÃ (simulação educativa)\n");
        sb.append("Sessão: ").append(eleicao.getSessao()).append('\n');
        sb.append("Votos lidos de: ").append(origemDosVotos).append('\n');
        sb.append("Emitido em: ").append(agora).append('\n');

        for (var r : resultados.values()) {
            sb.append('\n'); escreverCargo(sb, r);
        }
        return sb.toString();
    }

    private void escreverCargo(StringBuilder sb, ResultadoCargo r) {
        Cargo cargo = r.getCargo();
        sb.append("==== ").append(cargo.getNome().toUpperCase())
          .append(" (").append(cargo.getSistema()).append(") ====\n");

        List<Candidato> cands = new ArrayList<>(eleicao.getCandidatos(cargo));
        cands.sort(Comparator.comparingInt((Candidato c) -> r.getVotosCandidato(c.getNumero())).reversed()
                .thenComparing(Candidato::getNumero));
        for (Candidato c : cands) {
            sb.append(linha(c.getNumero() + "  " + c.getNome() + " (" + c.getPartido().getSigla() + ")",
                    r.getVotosCandidato(c.getNumero())));
        }

        if (cargo.aceitaVotoDeLegenda()) {
            sb.append("\nVotos por partido (candidatos + legenda):\n");
            for (Partido p : eleicao.getPartidos()) {
                int legenda = r.getVotosLegenda(p.getNumero());
                sb.append(linha(p.getNumero() + "  " + p.getSigla() + "  (legenda: " + legenda + ")",
                        r.getVotosPartido(p.getNumero())));
            }
        }


        sb.append('\n');
        sb.append(linha("Votos válidos", r.getValidos()));
        sb.append(linha("Brancos", r.getBrancos()));
        sb.append(linha("Nulos", r.getNulos()));
        sb.append(linha("Total de votos", r.getTotal()));

        if (!cargo.aceitaVotoDeLegenda() && r.getValidos() > 0) {
            sb.append('\n').append(situacaoMajoritaria(r, cands)).append('\n');
        }
    }

    /**
     * Na eleição majoritária de cidade grande, ganha no primeiro turno quem
     * passa de 50% dos votos válidos. Se ninguém passa, os dois primeiros
     * vão para o segundo turno.
     */
    private String situacaoMajoritaria(ResultadoCargo r, List<Candidato> ordenados) {
        Candidato primeiro = ordenados.get(0);
        int votosPrimeiro = r.getVotosCandidato(primeiro.getNumero());
        double percentual = 100.0 * votosPrimeiro / r.getValidos();
        String pct = String.format(Locale.forLanguageTag("pt-BR"), "%.1f%%", percentual);

        if (votosPrimeiro * 2 > r.getValidos()) {
            return "Situação: " + primeiro.getNome() + " teria " + pct
                    + " dos votos válidos e venceria no primeiro turno.";
        }
        if (ordenados.size() < 2) {
            return "Situação: ninguém passou de 50% dos votos válidos.";
        }
        Candidato segundo = ordenados.get(1);
        return "Situação: ninguém passou de 50% dos votos válidos (o mais votado tem " + pct + ").\n"
                + "Haveria segundo turno entre " + primeiro.getNome() + " e " + segundo.getNome() + ".";
    }

    private static String linha(String texto, int votos) {
        StringBuilder sb = new StringBuilder(texto);
        sb.append(' ');
        while (sb.length() < 46) sb.append('.');
        sb.append(String.format(" %4d%n", votos));
        return sb.toString();
    }
}
