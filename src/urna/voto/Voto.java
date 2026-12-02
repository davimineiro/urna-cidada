package urna.voto;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import urna.eleicao.Eleicao;
import urna.eleicao.ResultadoCargo;
import urna.modelo.Candidato;

/**
 * Voto registrado na urna. Nada do eleitor, so cargo, numero e hora.
 * Cada tipo sabe se contar na apuração e o que mostra na tela.
 * O id é pra nao duplicar quando reenvia pro Firebase depois de cair a net.
 */
public abstract class Voto {

    private final String id;
    private final String cargo;
    private final String numero;
    private final Instant dataHora;

    protected Voto(String id, String cargo, String numero, Instant dataHora) {
        this.id = id;
        this.cargo = cargo;
        this.numero = numero == null ? "" : numero;
        this.dataHora = dataHora.truncatedTo(ChronoUnit.MILLIS);
    }

    protected Voto(String cargo, String numero) {
        this(UUID.randomUUID().toString(), cargo, numero, Instant.now());
    }

    public String getId() {
        return id;
    }

    public String getCargo() {
        return cargo;
    }

    public String getNumero() {
        return numero;
    }

    public Instant getDataHora() {
        return dataHora;
    }

    public abstract TipoVoto getTipo();

    public abstract void contabilizar(ResultadoCargo resultado);

    /** O que a urna mostra antes do eleitor apertar CONFIRMA. */
    public abstract List<String> getLinhasTela(Eleicao eleicao);

    /** Candidato que recebe o voto, quando houver. */
    public Candidato getCandidato(Eleicao eleicao) {
        return null;
    }

    /** Recria um voto lido do arquivo ou do Firebase. */
    public static Voto recriar(String id, TipoVoto tipo, String cargo, String numero, Instant dataHora) {
        switch (tipo) {
            case NOMINAL:
                return new VotoNominal(id, cargo, numero, dataHora);
            case LEGENDA:
                return new VotoLegenda(id, cargo, numero, dataHora);
            case BRANCO:
                return new VotoBranco(id, cargo, dataHora);
            case NULO:
                return new VotoNulo(id, cargo, numero, dataHora);
            default:
                throw new IllegalArgumentException("Tipo de voto desconhecido: " + tipo);
        }
    }
}
