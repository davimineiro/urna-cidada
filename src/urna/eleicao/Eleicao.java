package urna.eleicao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import urna.modelo.Candidato;
import urna.modelo.Cargo;
import urna.modelo.Partido;
import urna.voto.Voto;
import urna.voto.VotoBranco;
import urna.voto.VotoLegenda;
import urna.voto.VotoNominal;
import urna.voto.VotoNulo;

/**
 * Guarda os cargos, partidos e candidatos de uma sessão de votação e decide
 * que voto corresponde aos números digitados, do mesmo jeito que a urna real.
 */
public class Eleicao {
    private final String sessao;
    private final List<Cargo> cargos;
    private final Map<String, Partido> partidos = new LinkedHashMap<>();
    private final Map<String, Candidato> candidatos = new LinkedHashMap<>();

    public Eleicao(String sessao, List<Cargo> cargos) {
        if (cargos == null || cargos.isEmpty()) {
            throw new IllegalArgumentException("A eleição precisa de pelo menos um cargo");
        }
        this.sessao = sessao;
        this.cargos = List.copyOf(cargos);
    }

    public String getSessao() {
        return sessao;
    }

    /** Cargos na ordem em que aparecem para o eleitor. */
    public List<Cargo> getCargos() {
        return cargos;
    }

    public Cargo buscarCargo(String nome) {
        for (Cargo cargo : cargos) {
            if (cargo.getNome().equalsIgnoreCase(nome)) return cargo;
        }
        return null;
    }

    public void adicionarPartido(Partido partido) {
        if (partidos.containsKey(partido.getNumero())) {
            throw new IllegalArgumentException("Já existe partido com o número " + partido.getNumero());
        }
        partidos.put(partido.getNumero(), partido);
    }

    public void adicionarCandidato(Candidato candidato) {
        if (!cargos.contains(candidato.getCargo())) {
            throw new IllegalArgumentException("Cargo " + candidato.getCargo() + " não faz parte desta eleição");
        }
        String chave = chave(candidato.getCargo().getNome(), candidato.getNumero());
        if (candidatos.containsKey(chave)) {
            throw new IllegalArgumentException("Número " + candidato.getNumero() + " repetido para "
                    + candidato.getCargo().getNome());
        }
        candidatos.put(chave, candidato);
    }

    public Partido buscarPartido(String numero) {
        return partidos.get(numero);
    }

    public List<Partido> getPartidos() {
        return Collections.unmodifiableList(new ArrayList<>(partidos.values()));
    }

    public Candidato buscarCandidato(String cargo, String numero) {
        return candidatos.get(chave(cargo, numero));
    }

    public List<Candidato> getCandidatos(Cargo cargo) {
        List<Candidato> lista = new ArrayList<>();
        for (var c : candidatos.values())
            if (c.getCargo().equals(cargo)) lista.add(c);
        return lista;
    }

    /**
     * Transforma os dígitos em voto. Devolve null enquanto o eleitor ainda
     * não digitou o suficiente para poder confirmar.
     */
    public Voto montarVoto(Cargo cargo, String digitos) {
        String cargoNome = cargo.getNome();
        if (digitos.length() == cargo.getQuantidadeDigitos()) {
            if (buscarCandidato(cargoNome, digitos) != null) {
                return new VotoNominal(cargoNome, digitos);
            }
            String numeroPartido = digitos.substring(0, 2);
            if (cargo.aceitaVotoDeLegenda() && buscarPartido(numeroPartido) != null) {
                // candidato não existe, mas o partido sim: o voto vai para a legenda
                return new VotoLegenda(cargoNome, numeroPartido);
            }
            return new VotoNulo(cargoNome, digitos);
        }

        // no proporcional dá para confirmar só com os dois dígitos do partido
        if (cargo.aceitaVotoDeLegenda() && digitos.length() == 2 && buscarPartido(digitos) != null) {
            return new VotoLegenda(cargoNome, digitos);
        }
        return null;
    }

    public Voto votoEmBranco(Cargo cargo) {
        return new VotoBranco(cargo.getNome());
    }

    private static String chave(String cargo, String numero) {
        return cargo.toLowerCase() + "|" + numero;
    }
}
