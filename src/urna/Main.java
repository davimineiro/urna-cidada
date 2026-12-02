package urna;

import java.nio.file.Path;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import urna.eleicao.CarregadorDados;
import urna.eleicao.Eleicao;
import urna.modelo.Cargo;
import urna.modelo.CargoMajoritario;
import urna.modelo.CargoProporcional;
import urna.persistencia.RepositorioArquivo;
import urna.persistencia.RepositorioFirebase;
import urna.persistencia.RepositorioSincronizado;
import urna.persistencia.RepositorioVotos;
import urna.ui.TelaUrna;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignorada) {
            // se não der, fica com o visual padrão do Java
        }

        try {
            Configuracao cfg = Configuracao.carregar(Path.of("config.properties"));

            // ordem da urna real: primeiro o cargo proporcional, depois o majoritário
            List<Cargo> cargos = List.of(
                    new CargoProporcional(cfg.getNomeCargoProporcional(), cfg.getDigitosCargoProporcional()),
                    new CargoMajoritario(cfg.getNomeCargoMajoritario()));

            var eleicao = new Eleicao(cfg.getSessao(), cargos);
            CarregadorDados.carregar(eleicao, Path.of("dados", "partidos.csv"), Path.of("dados", "candidatos.csv"));

            RepositorioVotos repositorio = criarRepositorio(cfg);
            SwingUtilities.invokeLater(() -> new TelaUrna(eleicao, repositorio, cfg.getSenhaMesario()).setVisible(true));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Não foi possível abrir a urna:\n" + e.getMessage(),
                    "Urna Cidadã", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private static RepositorioVotos criarRepositorio(Configuracao cfg) {
        String sessao = cfg.getSessao();
        var local = new RepositorioArquivo(Path.of("dados", "votos-" + sessao + ".csv"));
        if (!cfg.isFirebaseConfigurado()) {
            return local;
        }
        var pendentes = new RepositorioArquivo(Path.of("dados", "pendentes-" + sessao + ".csv"));
        var firebase = new RepositorioFirebase(cfg.getFirebaseProjectId(), cfg.getFirebaseApiKey(), sessao);
        return new RepositorioSincronizado(local, pendentes, firebase);
    }
}
