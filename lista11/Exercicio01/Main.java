import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

/**
 * Lista 11 - Exercício 01 (Questão 3):
 * Processa os números de 1 a 20 utilizando stream() (sequencial) e parallelStream() (paralelo),
 * comparando threads utilizadas, quantidade de threads distintas, ordem de processamento
 * e tempo total de execução com Thread.sleep(100).
 */
public class Main {

    record Resultado(
            String versao,
            Set<String> threadsUtilizadas,
            List<Integer> ordemProcessamento,
            long tempoMs
    ) {}

    public static void main(String[] args) {
        List<Integer> numeros = IntStream.rangeClosed(1, 20).boxed().toList();

        System.out.println("=== Versão A – Sequencial (stream) ===");
        Resultado seq = executar(numeros, false);

        System.out.println("\n=== Versão B – Paralela (parallelStream) ===");
        Resultado par = executar(numeros, true);

        System.out.println("\n=== Comparação Final ===");
        exibirResumo(seq);
        exibirResumo(par);
        System.out.printf("Ganho de tempo (Sequencial / Paralela): %.2fx%n",
                par.tempoMs() > 0 ? (double) seq.tempoMs() / par.tempoMs() : 0.0);
    }

    private static Resultado executar(List<Integer> numeros, boolean paralelo) {
        Set<String> threads = ConcurrentHashMap.newKeySet();
        List<Integer> ordem = Collections.synchronizedList(new ArrayList<>());

        long inicio = System.nanoTime();
        var stream = paralelo ? numeros.parallelStream() : numeros.stream();

        stream.forEach(numero -> {
            String nomeThread = Thread.currentThread().getName();
            threads.add(nomeThread);
            ordem.add(numero);
            System.out.println("Thread: " + nomeThread + " - Número: " + numero);

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        long tempoMs = (System.nanoTime() - inicio) / 1_000_000;
        String nomeVersao = paralelo ? "Versão B (Paralela - parallelStream)" : "Versão A (Sequencial - stream)";
        return new Resultado(nomeVersao, threads, ordem, tempoMs);
    }

    private static void exibirResumo(Resultado r) {
        System.out.println("\n" + r.versao() + ":");
        System.out.println("1/2. Threads utilizadas: " + r.threadsUtilizadas());
        System.out.println("3. Ordem de processamento: " + r.ordemProcessamento());
        System.out.println("4. Quantidade de threads diferentes: " + r.threadsUtilizadas().size());
        System.out.println("Tempo total de execução: " + r.tempoMs() + " ms");
    }
}
