package urna.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.JPanel;

import urna.modelo.Candidato;

/** A "tela de cristal líquido" da urna, desenhada à mão. */
public class PainelTela extends JPanel {

    private static final Color FUNDO = new Color(0xF2F1EC);
    private static final Color TEXTO = new Color(0x1E1E1E);
    private static final Color CINZA = new Color(0x777777);

    private String cargo = "";
    private int quantidadeDigitos;
    private String digitos = "";
    private List<String> linhas = List.of();
    private boolean mensagemGrande;
    private Candidato candidato;
    private boolean mostrarRodape;
    private boolean fim;
    private String aviso = "";

    public PainelTela() {
        setPreferredSize(new Dimension(660, 470));
        setBackground(FUNDO);
    }

    public void mostrarVotacao(String cargo, int quantidadeDigitos, String digitos, List<String> linhas,
                               boolean mensagemGrande, Candidato candidato, boolean mostrarRodape) {
        this.fim = false;
        this.cargo = cargo;
        this.quantidadeDigitos = quantidadeDigitos;
        this.digitos = digitos;
        this.linhas = linhas;
        this.mensagemGrande = mensagemGrande;
        this.candidato = candidato;
        this.mostrarRodape = mostrarRodape;
        repaint();
    }

    public void mostrarFim(String aviso) {
        this.fim = true;
        this.aviso = aviso == null ? "" : aviso;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        g2.setColor(FUNDO);
        g2.fillRect(0, 0, w, h);

        if (fim) {
            desenharFim(g2, w, h);
        } else {
            desenharVotacao(g2, w, h);
        }
        g2.dispose();
    }

    private void desenharFim(Graphics2D g2, int w, int h) {
        g2.setColor(TEXTO);
        g2.setFont(new Font("SansSerif", Font.BOLD, 150));
        centralizar(g2, "FIM", w, h / 2 + 40);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
        g2.setColor(CINZA);
        centralizar(g2, "Obrigado por participar da simulação", w, h / 2 + 100);
        if (!aviso.isEmpty()) {
            g2.setColor(new Color(0xB3261E));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
            centralizar(g2, aviso, w, h - 20);
        }
    }

    private void desenharVotacao(Graphics2D g2, int w, int h) {
        g2.setColor(TEXTO);
        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2.drawString("SEU VOTO PARA", 30, 40);

        g2.setFont(new Font("SansSerif", Font.BOLD, 30));
        g2.drawString(cargo.toUpperCase(), 30, 92);

        desenharQuadradinhos(g2);

        int y = 245;
        for (String linha : linhas) {
            if (mensagemGrande) {
                g2.setFont(new Font("SansSerif", Font.BOLD, 34));
                g2.drawString(linha, 30, y + 10);
                y += 50;
            } else {
                g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
                g2.drawString(linha, 30, y);
                y += 34;
            }
        }

        if (candidato != null) {
            desenharFoto(g2, w - 170, 30);
        }

        if (mostrarRodape) {
            int topo = h - 92;
            g2.setColor(TEXTO);
            g2.setStroke(new BasicStroke(2));
            g2.drawLine(0, topo, w, topo);
            g2.setFont(new Font("SansSerif", Font.BOLD, 15));
            g2.drawString("Aperte a tecla:", 30, topo + 26);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 15));
            g2.drawString("CONFIRMA para CONFIRMAR este voto", 70, topo + 52);
            g2.drawString("CORRIGE para REINICIAR este voto", 70, topo + 76);
        }
    }

    private void desenharQuadradinhos(Graphics2D g2) {
        int x = 30;
        int y = 120;
        int largura = 48;
        int altura = 62;
        g2.setFont(new Font("SansSerif", Font.BOLD, 38));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < quantidadeDigitos; i++) {
            boolean proximo = i == digitos.length();
            g2.setColor(Color.WHITE);
            g2.fillRect(x, y, largura, altura);
            g2.setColor(TEXTO);
            g2.setStroke(new BasicStroke(proximo ? 3f : 1.5f));
            g2.drawRect(x, y, largura, altura);
            if (i < digitos.length()) {
                String d = String.valueOf(digitos.charAt(i));
                g2.drawString(d, x + (largura - fm.stringWidth(d)) / 2, y + altura / 2 + fm.getAscent() / 2 - 6);
            }
            x += largura + 8;
        }
        g2.setStroke(new BasicStroke(1f));
    }

    /** Como os candidatos são fictícios, a "foto" é um círculo com as iniciais. */
    private void desenharFoto(Graphics2D g2, int x, int y) {
        int largura = 140;
        int altura = 170;
        g2.setColor(Color.WHITE);
        g2.fillRect(x, y, largura, altura);
        g2.setColor(TEXTO);
        g2.drawRect(x, y, largura, altura);

        int numero = Integer.parseInt(candidato.getPartido().getNumero());
        float matiz = (numero * 37 % 100) / 100f;
        g2.setColor(Color.getHSBColor(matiz, 0.45f, 0.80f));
        g2.fillOval(x + 25, y + 20, 90, 90);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 34));
        FontMetrics fm = g2.getFontMetrics();
        String ini = candidato.getIniciais();
        g2.drawString(ini, x + 25 + (90 - fm.stringWidth(ini)) / 2, y + 20 + 45 + fm.getAscent() / 2 - 6);

        g2.setColor(CINZA);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        fm = g2.getFontMetrics();
        String rotulo = candidato.getCargo().getNome();
        g2.drawString(rotulo, x + (largura - fm.stringWidth(rotulo)) / 2, y + altura - 22);
    }

    private static void centralizar(Graphics2D g2, String texto, int w, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, (w - fm.stringWidth(texto)) / 2, y);
    }
}
