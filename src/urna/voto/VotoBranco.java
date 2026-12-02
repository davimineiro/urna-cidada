package urna.voto;

import java.time.Instant;
import java.util.List;

import urna.eleicao.Eleicao;
import urna.eleicao.ResultadoCargo;

public class VotoBranco extends Voto {

    public VotoBranco(String cargo) {
        super(cargo, "");
    }

    VotoBranco(String id, String cargo, Instant dataHora) {
        super(id, cargo, "", dataHora);
    }

    @Override
    public TipoVoto getTipo() {
        return TipoVoto.BRANCO;
    }

    @Override
    public void contabilizar(ResultadoCargo resultado) {
        resultado.somarBranco();
    }

    @Override
    public List<String> getLinhasTela(Eleicao eleicao) {
        return List.of("VOTO EM BRANCO");
    }
}
