package urna.voto;

import java.time.Instant;
import java.util.List;

import urna.eleicao.Eleicao;
import urna.eleicao.ResultadoCargo;

/** Número que não pertence a nenhum candidato nem partido. */
public class VotoNulo extends Voto {


    public VotoNulo(String cargo, String numeroDigitado) {
        super(cargo, numeroDigitado);
    }

    VotoNulo(String id, String cargo, String numeroDigitado, Instant dataHora) {
        super(id, cargo, numeroDigitado, dataHora);
    }

    @Override
    public TipoVoto getTipo() {
        return TipoVoto.NULO;
    }

    @Override
    public void contabilizar(ResultadoCargo resultado) {
        resultado.somarNulo();
    }

    @Override
    public List<String> getLinhasTela(Eleicao eleicao) {
        return List.of("NÚMERO ERRADO", "VOTO NULO");
    }
}
