package urna.persistencia;

import java.io.IOException;
import java.util.List;

import urna.voto.Voto;

/**
 * Onde os votos ficam guardados. A urna só conhece esta interface, então
 * dá para trocar arquivo local por Firebase sem mexer na tela.
 */
public interface RepositorioVotos {

    /** Grava os votos de um eleitor (um por cargo) de uma vez. */
    void salvar(List<Voto> votos) throws IOException;

    List<Voto> listarTodos() throws IOException;

    /** Nome curto que aparece no boletim, por exemplo "Firebase" ou "arquivo local". */
    String getDescricao();
}
