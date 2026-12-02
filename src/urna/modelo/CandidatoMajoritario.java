package urna.modelo;

import java.util.List;

/** Candidato a cargo majoritário. Diferente do proporcional, tem vice. */
public class CandidatoMajoritario extends Candidato {

    private final String vice;

    public CandidatoMajoritario(String numero, String nome, Partido partido, CargoMajoritario cargo, String vice) {
        super(numero, nome, partido, cargo);
        if (vice == null || vice.isBlank()) {
            throw new IllegalArgumentException("Candidato " + numero + " a " + cargo.getNome() + " sem vice");
        }
        this.vice = vice.trim();
    }

    public String getVice() {
        return vice;
    }

    @Override
    public List<String> getLinhasTela() {
        return List.of(
                "Nome: " + getNome(),
                "Partido: " + getPartido().getSigla() + " - " + getPartido().getNome(),
                "Vice-" + getCargo().getNome().toLowerCase() + ": " + vice);
    }
}
