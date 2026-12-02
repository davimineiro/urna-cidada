package urna.eleicao;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import urna.modelo.CandidatoMajoritario;
import urna.modelo.CandidatoProporcional;
import urna.modelo.Cargo;
import urna.modelo.CargoMajoritario;
import urna.modelo.CargoProporcional;
import urna.modelo.Partido;

/**
 * Lê os partidos e candidatos dos arquivos CSV da pasta dados.
 * Assim dá para trocar os candidatos da oficina sem mexer no código.
 */
public final class CarregadorDados {

    private CarregadorDados() {
    }

    public static void carregar(Eleicao eleicao, Path arquivoPartidos, Path arquivoCandidatos) throws IOException {
        for (String[] campos : lerCsv(arquivoPartidos, 3)) {
            eleicao.adicionarPartido(new Partido(campos[0], campos[1], campos[2]));
        }

        for (String[] campos : lerCsv(arquivoCandidatos, 3)) {
            String tipo = campos[0].toUpperCase();
            String numero = campos[1];
            String nome = campos[2];
            Partido partido = eleicao.buscarPartido(numero.length() >= 2 ? numero.substring(0, 2) : numero);
            if (partido == null) {
                throw new IllegalArgumentException("Candidato " + numero + " é de um partido que não está em "
                        + arquivoPartidos.getFileName());
            }

            if (tipo.startsWith("PROP")) {
                CargoProporcional cargo = (CargoProporcional) cargoDoTipo(eleicao, CargoProporcional.class);
                eleicao.adicionarCandidato(new CandidatoProporcional(numero, nome, partido, cargo));
            } else if (tipo.startsWith("MAJ")) {
                CargoMajoritario cargo = (CargoMajoritario) cargoDoTipo(eleicao, CargoMajoritario.class);
                String vice = campos.length > 3 ? campos[3] : "";
                eleicao.adicionarCandidato(new CandidatoMajoritario(numero, nome, partido, cargo, vice));
            } else {
                throw new IllegalArgumentException("Tipo de cargo desconhecido no CSV: " + campos[0]
                        + " (use PROPORCIONAL ou MAJORITARIO)");
            }
        }
    }

    private static Cargo cargoDoTipo(Eleicao eleicao, Class<? extends Cargo> tipo) {
        for (Cargo cargo : eleicao.getCargos()) {
            if (tipo.isInstance(cargo)) return cargo;
        }
        throw new IllegalStateException("A eleição não tem cargo do tipo " + tipo.getSimpleName());
    }

    /** Lê um CSV separado por ponto e vírgula, ignorando linhas vazias e comentários (#). */
    private static List<String[]> lerCsv(Path arquivo, int camposMinimos) throws IOException {
        var linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        List<String[]> resultado = new java.util.ArrayList<>();
        int nLinha = 0;
        for (String linha : linhas) {
            nLinha++;
            var limpa = linha.replace("﻿", "").trim();
            if (limpa.isEmpty() || limpa.startsWith("#")) continue;
            String[] campos = limpa.split(";", -1);
            for (int i = 0; i < campos.length; i++) campos[i] = campos[i].trim();
            if (campos.length < camposMinimos) {
                throw new IllegalArgumentException(arquivo.getFileName() + ", linha " + nLinha
                        + ": esperava pelo menos " + camposMinimos + " campos");
            }
            resultado.add(campos);
        }
        return resultado;
    }
}
