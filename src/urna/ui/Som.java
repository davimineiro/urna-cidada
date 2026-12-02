package urna.ui;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Bipes da urna, gerados na hora (não precisa de arquivo de som).
 * Se o PC nao tiver saida de audio so não toca.
 */
public class Som {

    private static final float TAXA = 22050f;

    private final ExecutorService fila = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "som-urna");
        t.setDaemon(true);
        return t;
    });

    public void tecla() {
        tocar(new int[][] {{1300, 70}});
    }

    public void confirma() {
        tocar(new int[][] {{1000, 100}, {0, 50}, {1000, 100}});
    }

    public void erro() {
        tocar(new int[][] {{330, 220}});
    }

    /** O "pi pi pi pi piiii" do fim da votação. */
    public void fim() {
        tocar(new int[][] {{1000, 110}, {0, 60}, {1000, 110}, {0, 60}, {1000, 110}, {0, 60},
                {1000, 110}, {0, 60}, {1000, 600}});
    }

    /** Cada nota é {frequência em Hz, duração em ms}. Frequência 0 é silêncio. */
    private void tocar(int[][] notas) {
        fila.submit(() -> {
            AudioFormat formato = new AudioFormat(TAXA, 8, 1, true, false);
            try (SourceDataLine linha = AudioSystem.getSourceDataLine(formato)) {
                linha.open(formato);
                linha.start();
                for (int[] nota : notas) {
                    linha.write(gerar(nota[0], nota[1]), 0, amostras(nota[1]));
                }
                linha.drain();
            } catch (Exception semAudio) {
                // sem placa de som ou dispositivo ocupado
            }
        });
    }

    private static int amostras(int ms) {
        return (int) (TAXA * ms / 1000);
    }

    private static byte[] gerar(int frequencia, int ms) {
        byte[] buffer = new byte[amostras(ms)];
        if (frequencia == 0) {
            return buffer;
        }
        for (int i = 0; i < buffer.length; i++) {
            double angulo = 2 * Math.PI * frequencia * i / TAXA;
            buffer[i] = (byte) (Math.sin(angulo) * 50);
        }
        return buffer;
    }
}
