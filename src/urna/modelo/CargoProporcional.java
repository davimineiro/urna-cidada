package urna.modelo;

/** Cargo proporcional, como vereador e deputado. Aceita voto de legenda. */
public class CargoProporcional extends Cargo {

    public CargoProporcional(String nome, int quantidadeDigitos) {
        super(nome, quantidadeDigitos);
        if (quantidadeDigitos < 4) {
            throw new IllegalArgumentException("Cargo proporcional usa 4 ou 5 dígitos");
        }
    }

    @Override
    public boolean aceitaVotoDeLegenda() {
        return true;
    }

    @Override
    public String getSistema() {
        return "proporcional";
    }
}
