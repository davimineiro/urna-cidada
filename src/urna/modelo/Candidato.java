package urna.modelo;

import java.util.List;

/**
 * Candidato fictício. Cada tipo de candidato decide o que aparece na tela
 * da urna quando o eleitor digita o número dele.
 */
public abstract class Candidato {

    private final String numero;
    private final String nome;
    private final Partido partido;
    private final Cargo cargo;

    protected Candidato(String numero, String nome, Partido partido, Cargo cargo) {
        if (cargo == null || partido == null) {
            throw new IllegalArgumentException("Candidato precisa de cargo e partido");
        }
        if (numero == null || !numero.matches("\\d+") || numero.length() != cargo.getQuantidadeDigitos()) {
            throw new IllegalArgumentException("Número " + numero + " não serve para " + cargo.getNome()
                    + " (precisa de " + cargo.getQuantidadeDigitos() + " dígitos)");
        }
        if (!numero.startsWith(partido.getNumero())) {
            throw new IllegalArgumentException("O número " + numero + " deveria começar com "
                    + partido.getNumero() + ", que é o número do partido");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Candidato " + numero + " sem nome");
        }
        this.numero = numero;
        this.nome = nome.trim();
        this.partido = partido;
        this.cargo = cargo;
    }

    public String getNumero() {
        return numero;
    }

    public String getNome() {
        return nome;
    }

    public Partido getPartido() {
        return partido;
    }

    public Cargo getCargo() {
        return cargo;
    }

    /** Iniciais usadas no lugar da foto. */
    public String getIniciais() {
        String[] partes = nome.split("\\s+");
        String iniciais = partes[0].substring(0, 1);
        if (partes.length > 1) {
            iniciais += partes[partes.length - 1].substring(0, 1);
        }
        return iniciais.toUpperCase();
    }

    /** Linhas mostradas na tela da urna para este candidato. */
    public abstract List<String> getLinhasTela();

    @Override
    public String toString() {
        return numero + " " + nome + " (" + partido.getSigla() + ")";
    }
}
