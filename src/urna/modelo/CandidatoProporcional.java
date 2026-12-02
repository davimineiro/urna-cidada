package urna.modelo;

import java.util.List;

public class CandidatoProporcional extends Candidato {

    public CandidatoProporcional(String numero, String nome, Partido partido, CargoProporcional cargo) {
        super(numero, nome, partido, cargo);
    }

    @Override
    public List<String> getLinhasTela() {
        return List.of(
                "Nome: " + getNome(),
                "Partido: " + getPartido().getSigla() + " - " + getPartido().getNome());
    }
}
