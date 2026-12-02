package urna.modelo;

/**
 * Cargo majoritário, como prefeito e presidente. O número do candidato é
 * o próprio número do partido, por isso tem sempre dois dígitos.
 */
public class CargoMajoritario extends Cargo {

    public CargoMajoritario(String nome) {
        super(nome, 2);
    }

    @Override
    public boolean aceitaVotoDeLegenda() {
        return false;
    }

    @Override
    public String getSistema() {
        return "majoritário";
    }
}
