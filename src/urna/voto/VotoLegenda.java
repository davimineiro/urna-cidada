package urna.voto;

import java.time.Instant;
import java.util.List;

import urna.eleicao.Eleicao;
import urna.eleicao.ResultadoCargo;
import urna.modelo.Partido;

/**
 * Voto só no partido. Acontece no cargo proporcional quando o eleitor digita
 * o número do partido e confirma, ou quando digita um candidato que não
 * existe dentro de um partido que existe.
 */
public class VotoLegenda extends Voto {


    public VotoLegenda(String cargo, String numeroPartido) {
        super(cargo, numeroPartido);
    }

    VotoLegenda(String id, String cargo, String numeroPartido, Instant dataHora) {
        super(id, cargo, numeroPartido, dataHora);
    }

    @Override
    public TipoVoto getTipo() {
        return TipoVoto.LEGENDA;
    }

    @Override
    public void contabilizar(ResultadoCargo resultado) {
        resultado.somarLegenda(getNumero());
    }

    @Override
    public List<String> getLinhasTela(Eleicao eleicao) {
        Partido partido = eleicao.buscarPartido(getNumero());
        String nomePartido = partido == null ? getNumero() : partido.toString();
        return List.of("VOTO DE LEGENDA", "Partido: " + nomePartido);
    }
}
