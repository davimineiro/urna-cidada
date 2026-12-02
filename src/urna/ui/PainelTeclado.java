package urna.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Teclado numérico da urna com as teclas BRANCO, CORRIGE e CONFIRMA. */
public class PainelTeclado extends JPanel {

    /** Quem usa o teclado (a TelaUrna) recebe os cliques por aqui. */
    public interface Ouvinte {
        void numero(int digito);

        void branco();

        void corrige();

        void confirma();

        void abrirMesario();
    }

    private static final Color FUNDO = new Color(0x2C2C2E);

    public PainelTeclado(Ouvinte ouvinte) {
        super(new BorderLayout(0, 14));
        setBackground(FUNDO);
        setBorder(BorderFactory.createEmptyBorder(22, 22, 14, 22));
        setPreferredSize(new Dimension(320, 470));

        JLabel titulo = new JLabel("<html><center>URNA CIDADÃ<br><small>simulação educativa</small></center></html>",
                SwingConstants.CENTER);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(titulo, BorderLayout.NORTH);

        JPanel numeros = new JPanel(new GridLayout(4, 3, 10, 10));
        numeros.setOpaque(false);
        int[] ordem = {1, 2, 3, 4, 5, 6, 7, 8, 9, -1, 0, -1};
        for (int n : ordem) {
            if (n < 0) {
                JPanel vazio = new JPanel();
                vazio.setOpaque(false);
                numeros.add(vazio);
            } else {
                Tecla t = new Tecla(String.valueOf(n), new Color(0x111111), Color.WHITE, 26);
                t.addActionListener(e -> ouvinte.numero(n));
                numeros.add(t);
            }
        }
        add(numeros, BorderLayout.CENTER);

        JPanel baixo = new JPanel(new BorderLayout(0, 8));
        baixo.setOpaque(false);

        JPanel especiais = new JPanel(new GridLayout(1, 3, 8, 0));
        especiais.setOpaque(false);
        especiais.setPreferredSize(new Dimension(276, 56));
        Tecla branco = new Tecla("BRANCO", Color.WHITE, new Color(0x111111), 13);
        Tecla corrige = new Tecla("CORRIGE", new Color(0xF0802A), new Color(0x111111), 13);
        Tecla confirma = new Tecla("CONFIRMA", new Color(0x2E9E4F), new Color(0x111111), 13);
        branco.addActionListener(e -> ouvinte.branco());
        corrige.addActionListener(e -> ouvinte.corrige());
        confirma.addActionListener(e -> ouvinte.confirma());
        especiais.add(branco);
        especiais.add(corrige);
        especiais.add(confirma);
        baixo.add(especiais, BorderLayout.CENTER);

        JButton mesario = new JButton("Mesário");
        mesario.setFocusable(false);
        mesario.setFont(new Font("SansSerif", Font.PLAIN, 11));
        mesario.setForeground(new Color(0xAAAAAA));
        mesario.setContentAreaFilled(false);
        mesario.setBorderPainted(false);
        mesario.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        mesario.addActionListener(e -> ouvinte.abrirMesario());
        baixo.add(mesario, BorderLayout.SOUTH);

        add(baixo, BorderLayout.SOUTH);
    }

    /** Botão com cantos arredondados, parecido com as teclas da urna. */
    private static class Tecla extends JButton {

        private final Color cor;
        private final Color corTexto;

        Tecla(String texto, Color cor, Color corTexto, int tamanhoFonte) {
            super(texto);
            this.cor = cor;
            this.corTexto = corTexto;
            setFont(new Font("SansSerif", Font.BOLD, tamanhoFonte));
            setFocusable(false); // o foco fica na janela para o teclado do computador funcionar
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean apertada = getModel().isArmed() && getModel().isPressed();
            g2.setColor(apertada ? cor.darker() : cor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(corTexto);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            String t = getText();
            int x = (getWidth() - fm.stringWidth(t)) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(t, x, y + (apertada ? 1 : 0));
            g2.dispose();
        }
    }
}
