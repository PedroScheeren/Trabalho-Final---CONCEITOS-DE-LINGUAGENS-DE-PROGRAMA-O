// Contador de linhas, palavras e caracteres - versão Java (try-with-resources)
// Uso: java -cp java/build Contador [--trace] arquivo1 [arquivo2 ...]

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

public class Contador {

    record Contagem(long linhas, long palavras, long caracteres) {
        Contagem somar(Contagem o) {
            return new Contagem(linhas + o.linhas, palavras + o.palavras,
                                caracteres + o.caracteres);
        }
    }

    static class ErroAbertura extends IOException {
        ErroAbertura(String nome, Throwable causa) { super(nome, causa); }
    }

    static class ErroLeitura extends IOException {
        ErroLeitura(String nome, Throwable causa) { super(nome, causa); }
    }

    static class ErroMarcador extends Exception {
        final long linha;
        ErroMarcador(String nome, long linha) { super(nome); this.linha = linha; }
    }

    static class ArquivoTexto implements AutoCloseable {
        private final BufferedReader leitor;
        private final String nome;
        private final boolean trace;

        ArquivoTexto(String nome, boolean trace) throws ErroAbertura {
            this.nome = nome;
            this.trace = trace;
            try {
                leitor = Files.newBufferedReader(Path.of(nome), StandardCharsets.UTF_8);
            } catch (IOException | InvalidPathException e) {
                throw new ErroAbertura(nome, e);
            }
            if (trace)
                System.out.println("[trace] recurso adquirido: " + nome);
        }

        String proximaLinha() throws ErroLeitura {
            try {
                return leitor.readLine();
            } catch (IOException e) {
                throw new ErroLeitura(nome, e);
            }
        }

        // chamado automaticamente no fim do try-with-resources
        @Override
        public void close() throws IOException {
            try {
                leitor.close();
            } finally {
                if (trace)
                    System.out.println("[trace] recurso liberado: " + nome);
            }
        }
    }

    static final Pattern ESPACOS = Pattern.compile("\\s+");

    static long contarPalavras(String linha) {
        return ESPACOS.splitAsStream(linha).filter(p -> !p.isEmpty()).count();
    }

    static long contarCaracteres(String linha) {
        return linha.codePointCount(0, linha.length());  // emoji conta como 1
    }

    static Contagem processar(String nome, boolean trace) throws IOException, ErroMarcador {
        try (ArquivoTexto arquivo = new ArquivoTexto(nome, trace)) {
            long linhas = 0, palavras = 0, caracteres = 0, numeroLinha = 0;
            String linha;
            while ((linha = arquivo.proximaLinha()) != null) {
                numeroLinha++;
                if (linha.contains("#ERRO#"))
                    throw new ErroMarcador(nome, numeroLinha);
                linhas++;
                palavras += contarPalavras(linha);
                caracteres += contarCaracteres(linha);
            }
            return new Contagem(linhas, palavras, caracteres);
        }  // close() roda aqui, saindo normal ou por exceção
    }

    static void imprimirContagem(Contagem c) {
        System.out.println("  linhas: " + c.linhas());
        System.out.println("  palavras: " + c.palavras());
        System.out.println("  caracteres: " + c.caracteres());
    }

    public static void main(String[] args) {
        List<String> nomes = List.of(args);

        boolean trace = false;
        if (!nomes.isEmpty() && nomes.get(0).equals("--trace")) {
            trace = true;
            nomes = nomes.subList(1, nomes.size());
        }
        if (nomes.isEmpty()) {
            System.out.println("uso: contador [--trace] <arquivo1> [arquivo2 ...]");
            System.exit(2);
        }

        Contagem totais = new Contagem(0, 0, 0);
        int sucessos = 0, erros = 0;

        for (String nome : nomes) {
            try {
                Contagem c = processar(nome, trace);
                System.out.println("arquivo: " + nome);
                imprimirContagem(c);
                totais = totais.somar(c);
                sucessos++;
            } catch (ErroAbertura e) {
                erros++;
                System.out.println("ERRO [abertura] " + nome
                        + ": nao foi possivel abrir o arquivo");
            } catch (ErroMarcador e) {
                erros++;
                System.out.println("ERRO [marcador] " + nome
                        + ": sequencia #ERRO# encontrada na linha " + e.linha
                        + "; processamento interrompido");
            } catch (IOException e) {
                // ErroLeitura ou falha no close()
                erros++;
                System.out.println("ERRO [leitura] " + nome + ": falha durante a leitura");
            }
        }

        System.out.println("== totais ==");
        System.out.println("  arquivos com sucesso: " + sucessos);
        System.out.println("  arquivos com erro: " + erros);
        imprimirContagem(totais);

        System.out.flush();
        System.exit(erros == 0 ? 0 : 1);
    }
}
