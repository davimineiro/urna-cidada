package urna.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.Timer;

import urna.eleicao.Eleicao;
import urna.modelo.Candidato;
import urna.modelo.Cargo;
import urna.modelo.Partido;
import urna.persistencia.RepositorioVotos;
import urna.voto.TipoVoto;
import urna.voto.Voto;

/**
 * Janela principal. Controla a sequência da votação: um cargo de cada vez,
 * e no fim grava os votos do eleitor juntos e libera a urna para o próximo.
 */
public class TelaUrna extends JFrame implements PainelTeclado.Ouvinte {

    private static final int ESPERA_PROXIMO_ELEITOR_MS = 4000;

    private final Eleicao eleicao;
    private final RepositorioVotos repositorio;
    private final String senhaMesario;
    private final PainelTela tela = new PainelTela();
    private final Som som = new Som();

    private final List<Voto> votosDoEleitor = new ArrayList<>();
    private int indiceCargo;
    private String digitos = "";
    private Voto votoEmBranco;
    private boolean fim;

    public TelaUrna(Eleicao eleicao, RepositorioVotos repositorio, String senhaMesario) {
        super("Urna Cidadã - simulação educativa");
        this.eleicao = eleicao;
        this.repositorio = repositorio;
        this.senhaMesario = senhaMesario;

        JPanel corpo = new JPanel(new BorderLayout(18, 0));
        corpo.setBackground(new Color(0xC9C6BC));
        corpo.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        corpo.add(tela, BorderLayout.CENTER);
        corpo.add(new PainelTeclado(this), BorderLayout.EAST);
        setContentPane(corpo);

        configurarTecladoDoComputador();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
        atualizarTela();
    }

    private Cargo cargoAtual() {
        return eleicao.getCargos().get(indiceCargo);
    }

    @Override
    public void numero(int digito) {
        if (fim || votoEmBranco != null || digitos.length() >= cargoAtual().getQuantidadeDigitos()) {
            return;
        }
        digitos += digito;
        som.tecla();
        atualizarTela();
    }

    @Override
    public void branco() {
        if (fim) {
            return;
        }
        if (!digitos.isEmpty()) {
            // igual à urna real: para votar em branco, primeiro tem que apagar o que digitou
            som.erro();
            return;
        }
        votoEmBranco = eleicao.votoEmBranco(cargoAtual());
        som.tecla();
        atualizarTela();
    }

    @Override
    public void corrige() {
        if (fim) {
            return;
        }
        digitos = "";
        votoEmBranco = null;
        som.tecla();
        atualizarTela();
    }

    @Override
    public void confirma() {
        if (fim) {
            return;
        }
        Voto voto = votoEmBranco != null ? votoEmBranco : eleicao.montarVoto(cargoAtual(), digitos);
        if (voto == null) {
            som.erro();
            return;
        }
        votosDoEleitor.add(voto);
        indiceCargo++;
        digitos = "";
        votoEmBranco = null;

        if (indiceCargo < eleicao.getCargos().size()) {
            som.confirma();
            atualizarTela();
        } else {
            finalizarEleitor();
        }
    }

    private void finalizarEleitor() {
        fim = true;
        String aviso = "";
        try {
            repositorio.salvar(new ArrayList<>(votosDoEleitor));
        } catch (IOException e) {
            aviso = "Atenção mesário: o voto não foi gravado (" + e.getMessage() + ")";
        }
        tela.mostrarFim(aviso);
        som.fim();

        Timer proximo = new Timer(ESPERA_PROXIMO_ELEITOR_MS, e -> novoEleitor());
        proximo.setRepeats(false);
        proximo.start();
    }

    private void novoEleitor() {
        votosDoEleitor.clear();
        indiceCargo = 0;
        digitos = "";
        votoEmBranco = null;
        fim = false;
        atualizarTela();
    }

    private void atualizarTela() {
        Cargo cargo = cargoAtual();
        List<String> linhas = new ArrayList<>();
        boolean grande = false;
        Candidato candidato = null;

        Voto previa = votoEmBranco != null ? votoEmBranco : eleicao.montarVoto(cargo, digitos);
        boolean numeroCompleto = digitos.length() == cargo.getQuantidadeDigitos();

        if (votoEmBranco != null || numeroCompleto) {
            linhas.addAll(previa.getLinhasTela(eleicao));
            candidato = previa.getCandidato(eleicao);
            grande = previa.getTipo() == TipoVoto.BRANCO || previa.getTipo() == TipoVoto.NULO;
            if (previa.getTipo() == TipoVoto.LEGENDA) {
                linhas.add(0, "NÚMERO ERRADO");
            }
        } else if (cargo.aceitaVotoDeLegenda() && digitos.length() >= 2) {
            // a urna mostra o partido assim que os dois primeiros dígitos são digitados
            Partido partido = eleicao.buscarPartido(digitos.substring(0, 2));
            if (partido != null) {
                linhas.add("Partido: " + partido);
                if (digitos.length() == 2) {
                    linhas.add("Confirme agora para votar só na legenda");
                }
            }
        }

        boolean podeConfirmar = previa != null;
        tela.mostrarVotacao(cargo.getNome(), cargo.getQuantidadeDigitos(), digitos, linhas, grande,
                candidato, podeConfirmar);
    }

    @Override
    public void abrirMesario() {
        if (fim) {
            return;
        }
        JPasswordField campo = new JPasswordField(10);
        int ok = JOptionPane.showConfirmDialog(this, campo, "Senha do mesário",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        if (!senhaMesario.equals(new String(campo.getPassword()))) {
            JOptionPane.showMessageDialog(this, "Senha errada.", "Mesário", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new TelaApuracao(this, eleicao, repositorio).setVisible(true);
    }

    /** Permite votar pelo teclado: números, Enter (confirma), Backspace (corrige) e B (branco). */
    private void configurarTecladoDoComputador() {
        KeyEventDispatcher dispatcher = e -> {
            if (e.getID() != KeyEvent.KEY_PRESSED || !isActive()) {
                return false;
            }
            int codigo = e.getKeyCode();
            if (codigo >= KeyEvent.VK_0 && codigo <= KeyEvent.VK_9) {
                numero(codigo - KeyEvent.VK_0);
            } else if (codigo >= KeyEvent.VK_NUMPAD0 && codigo <= KeyEvent.VK_NUMPAD9) {
                numero(codigo - KeyEvent.VK_NUMPAD0);
            } else if (codigo == KeyEvent.VK_ENTER) {
                confirma();
            } else if (codigo == KeyEvent.VK_BACK_SPACE || codigo == KeyEvent.VK_DELETE) {
                corrige();
            } else if (codigo == KeyEvent.VK_B) {
                branco();
            } else {
                return false;
            }
            return true;
        };
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(dispatcher);
    }
}
