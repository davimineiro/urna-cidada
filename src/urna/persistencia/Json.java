package urna.persistencia;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON bem basico, so o que precisa pra ler as respostas do Firestore.
 * Fiz na mão pra nao depender de lib externa.
 *
 * Objetos viram Map, listas viram List, números viram Double.
 */
public final class Json {

    private final String texto;
    private int pos;

    private Json(String texto) {
        this.texto = texto;
    }

    public static Object ler(String texto) {
        Json leitor = new Json(texto);
        leitor.pularEspacos();
        Object valor = leitor.lerValor();
        leitor.pularEspacos();
        if (leitor.pos != texto.length()) {
            throw leitor.erro("sobrou texto depois do JSON");
        }
        return valor;
    }

    /** Coloca aspas e escapa o texto para usar dentro de um JSON. */
    public static String texto(String valor) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : valor.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.append('"').toString();
    }

    private Object lerValor() {
        if (pos >= texto.length()) {
            throw erro("JSON terminou antes do esperado");
        }
        char c = texto.charAt(pos);
        switch (c) {
            case '{': return lerObjeto();
            case '[': return lerLista();
            case '"': return lerTexto();
            case 't': esperar("true"); return Boolean.TRUE;
            case 'f': esperar("false"); return Boolean.FALSE;
            case 'n': esperar("null"); return null;
            default: return lerNumero();
        }
    }

    private Map<String, Object> lerObjeto() {
        Map<String, Object> mapa = new LinkedHashMap<>();
        pos++; // {
        pularEspacos();
        if (olhar() == '}') {
            pos++;
            return mapa;
        }
        while (true) {
            pularEspacos();
            String chave = lerTexto();
            pularEspacos();
            consumir(':');
            pularEspacos();
            mapa.put(chave, lerValor());
            pularEspacos();
            if (olhar() == ',') {
                pos++;
            } else {
                consumir('}');
                return mapa;
            }
        }
    }

    private List<Object> lerLista() {
        List<Object> lista = new ArrayList<>();
        pos++; // [
        pularEspacos();
        if (olhar() == ']') {
            pos++;
            return lista;
        }
        while (true) {
            pularEspacos();
            lista.add(lerValor());
            pularEspacos();
            if (olhar() == ',') {
                pos++;
            } else {
                consumir(']');
                return lista;
            }
        }
    }

    private String lerTexto() {
        consumir('"');
        StringBuilder sb = new StringBuilder();
        while (pos < texto.length()) {
            char c = texto.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            }
            if (c != '\\') {
                sb.append(c);
                continue;
            }
            char esc = texto.charAt(pos++);
            switch (esc) {
                case 'n': sb.append('\n'); break;
                case 't': sb.append('\t'); break;
                case 'r': sb.append('\r'); break;
                case 'b': sb.append('\b'); break;
                case 'f': sb.append('\f'); break;
                case 'u':
                    sb.append((char) Integer.parseInt(texto.substring(pos, pos + 4), 16));
                    pos += 4;
                    break;
                default: sb.append(esc); // \" \\ \/
            }
        }
        throw erro("texto sem aspas de fechamento");
    }

    private Double lerNumero() {
        int inicio = pos;
        while (pos < texto.length() && "+-0123456789.eE".indexOf(texto.charAt(pos)) >= 0) {
            pos++;
        }
        if (inicio == pos) {
            throw erro("caractere inesperado '" + texto.charAt(pos) + "'");
        }
        return Double.parseDouble(texto.substring(inicio, pos));
    }

    private void esperar(String palavra) {
        if (!texto.startsWith(palavra, pos)) {
            throw erro("esperava " + palavra);
        }
        pos += palavra.length();
    }

    private void consumir(char c) {
        if (olhar() != c) {
            throw erro("esperava '" + c + "'");
        }
        pos++;
    }

    private char olhar() {
        return pos < texto.length() ? texto.charAt(pos) : '\0';
    }

    private void pularEspacos() {
        while (pos < texto.length() && Character.isWhitespace(texto.charAt(pos))) {
            pos++;
        }
    }

    private IllegalArgumentException erro(String msg) {
        return new IllegalArgumentException("JSON inválido na posição " + pos + ": " + msg);
    }
}
