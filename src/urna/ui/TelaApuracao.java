package urna.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;

import urna.eleicao.Apuracao;
import urna.eleicao.Eleicao;
import urna.persistencia.RepositorioSincronizado;
import urna.persistencia.RepositorioVotos;
import urna.voto.Voto;

/** Janela do mesário com o boletim de urna. */
public class TelaApuracao extends JDialog {

    private final Eleicao eleicao;
    private final RepositorioVotos repositorio;
    private final JTextArea boletim = new JTextArea();
    private final JLabel situacao = new JLabel(" ");
    private final JButton atualizar = new JButton("Atualizar");

    public TelaApuracao(Frame dono, Eleicao eleicao, RepositorioVotos repositorio) {
        super(dono, "Boletim de urna", true);
        this.eleicao = eleicao;
        this.repositorio = repositorio;

        boletim.setEditable(false);
        boletim.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        boletim.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        add(new JScrollPane(boletim), BorderLayout.CENTER);

        JButton fechar = new JButton("Fechar");
        atualizar.addActionListener(e -> carregar());
        fechar.addActionListener(e -> dispose());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(atualizar);
        botoes.add(fechar);

        JPanel sul = new JPanel(new BorderLayout());
        situacao.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        sul.add(situacao, BorderLayout.CENTER);
        sul.add(botoes, BorderLayout.EAST);
        add(sul, BorderLayout.SOUTH);

        setSize(640, 620);
        setLocationRelativeTo(dono);
        carregar();
    }

    /** Lê os votos fora da thread da tela, porque o Firebase pode demorar. */
    private void carregar() {
        atualizar.setEnabled(false);
        boletim.setText("Carregando votos...");
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                List<Voto> votos = repositorio.listarTodos();
                return new Apuracao(eleicao, votos).gerarBoletim(repositorio.getDescricao());
            }

            @Override
            protected void done() {
                try {
                    boletim.setText(get());
                    boletim.setCaretPosition(0);
                } catch (Exception e) {
                    boletim.setText("Erro ao ler os votos: " + e.getMessage());
                }
                if (repositorio instanceof RepositorioSincronizado) {
                    situacao.setText("Envio para o Firebase: " + ((RepositorioSincronizado) repositorio).getSituacao());
                } else {
                    situacao.setText("Firebase não configurado, votos só neste computador.");
                }
                atualizar.setEnabled(true);
            }
        }.execute();
    }
}
