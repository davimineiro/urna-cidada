package urna.modelo;

/**
 * Partido fictício usado na simulação. O número do partido tem sempre
 * dois dígitos e é o começo do número de todos os seus candidatos.
 */
public class Partido {

    private final String numero;
    private final String sigla;
    private final String nome;

    public Partido(String numero, String sigla, String nome) {
        if (numero == null || !numero.matches("\\d{2}")) {
            throw new IllegalArgumentException("Número de partido inválido: " + numero);
        }
        if (sigla == null || sigla.isBlank() || nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Partido " + numero + " sem sigla ou nome");
        }
        this.numero = numero;
        this.sigla = sigla.trim();
        this.nome = nome.trim();
    }

    public String getNumero() {
        return numero;
    }

    public String getSigla() {
        return sigla;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public String toString() {
        return sigla + " - " + nome;
    }
}
