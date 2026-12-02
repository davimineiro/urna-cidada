package urna.modelo;

/**
 * Cargo em disputa. Abstrata porque a regra muda se é proporcional ou majoritario.
 */
public abstract class Cargo {

    private final String nome;
    private final int quantidadeDigitos;

    protected Cargo(String nome, int quantidadeDigitos) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Cargo sem nome");
        }
        if (quantidadeDigitos < 2) {
            throw new IllegalArgumentException("O número de um candidato tem pelo menos 2 dígitos");
        }
        this.nome = nome.trim();
        this.quantidadeDigitos = quantidadeDigitos;
    }

    public String getNome() {
        return nome;
    }

    public int getQuantidadeDigitos() {
        return quantidadeDigitos;
    }

    /** No sistema proporcional o eleitor pode votar só no partido (voto de legenda). */
    public abstract boolean aceitaVotoDeLegenda();

    // aparece no boletim
    public abstract String getSistema();

    @Override
    public String toString() {
        return nome;
    }
}
