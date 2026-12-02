package urna.eleicao;

import java.util.HashMap;
import java.util.Map;

import urna.modelo.Cargo;

/** Contagem de um cargo. */
public class ResultadoCargo {


    private final Cargo cargo;
    private final Map<String, Integer> votosCandidato = new HashMap<>();
    private final Map<String, Integer> votosLegenda = new HashMap<>();
    private int brancos;
    private int nulos;

    public ResultadoCargo(Cargo cargo) {
        this.cargo = cargo;
    }

    public Cargo getCargo() {
        return cargo;
    }

    public void somarNominal(String numeroCandidato) {
        votosCandidato.merge(numeroCandidato, 1, Integer::sum);
    }

    public void somarLegenda(String numeroPartido) {
        votosLegenda.merge(numeroPartido, 1, Integer::sum);
    }

    public void somarBranco() {
        brancos++;
    }

    public void somarNulo() {
        nulos++;
    }

    public int getVotosCandidato(String numero) {
        return votosCandidato.getOrDefault(numero, 0);
    }

    public int getVotosLegenda(String numeroPartido) {
        return votosLegenda.getOrDefault(numeroPartido, 0);
    }

    /** Votos do partido: os dados aos seus candidatos mais os de legenda. */
    public int getVotosPartido(String numeroPartido) {
        int total = getVotosLegenda(numeroPartido);
        for (var e : votosCandidato.entrySet()) {
            if (e.getKey().startsWith(numeroPartido)) total += e.getValue();
        }
        return total;
    }

    public int getBrancos() {
        return brancos;
    }

    public int getNulos() {
        return nulos;
    }

    // validos = nominal + legenda (branco e nulo nao entram)
    public int getValidos() {
        int total = 0;
        for (int v : votosCandidato.values()) total += v;
        for (int v : votosLegenda.values())   total += v;
        return total;
    }

    public int getTotal() {
        return getValidos() + brancos + nulos;
    }
}
