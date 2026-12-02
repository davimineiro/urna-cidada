package urna.voto;

import java.time.Instant;
import java.util.List;

import urna.eleicao.Eleicao;
import urna.eleicao.ResultadoCargo;
import urna.modelo.Candidato;

/** Voto no número de um candidato que existe. */
public class VotoNominal extends Voto {

    public VotoNominal(String cargo, String numero) {
        super(cargo, numero);
    }

    VotoNominal(String id, String cargo, String numero, Instant dataHora) {
        super(id, cargo, numero, dataHora);
    }

    @Override
    public TipoVoto getTipo() {
        return TipoVoto.NOMINAL;
    }

    @Override
    public void contabilizar(ResultadoCargo resultado) {
        resultado.somarNominal(getNumero());
    }

    @Override
    public List<String> getLinhasTela(Eleicao eleicao) {
        Candidato candidato = getCandidato(eleicao);
        return candidato == null ? List.of() : candidato.getLinhasTela();
    }

    @Override
    public Candidato getCandidato(Eleicao eleicao) {
        return eleicao.buscarCandidato(getCargo(), getNumero());
    }
}
