import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Lista 11 - Questão 3
 * Comparação entre stream() (sequencial) e parallelStream() (paralelo)
 * no processamento dos números de 1 até 20, incluindo o desafio adicional
 * com Thread.sleep(100).
 */
public class Exercicio03 {

    private static void simularPausa() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) {
        List<Integer> numeros = IntStream.rangeClosed(1, 20)
                .boxed()
                .collect(Collectors.toList());

        // =========================================================
        // Versão A - Sequencial (stream)
        // =========================================================
        System.out.println("=== Versão A - Sequencial (stream) ===");
        Set<String> threadsSequencial = ConcurrentHashMap.newKeySet();
        List<Integer> ordemSequencial = Collections.synchronizedList(new ArrayList<>());

        long inicioSeq = System.currentTimeMillis();
        numeros.stream().forEach(numero -> {
            String nomeThread = Thread.currentThread().getName();
            threadsSequencial.add(nomeThread);
            ordemSequencial.add(numero);
            System.out.println("Thread: " + nomeThread + " - Número: " + numero);
            simularPausa();
        });
        long tempoSequencial = System.currentTimeMillis() - inicioSeq;

        // =========================================================
        // Versão B - Paralela (parallelStream)
        // =========================================================
        System.out.println("\n=== Versão B - Paralela (parallelStream) ===");
        Set<String> threadsParalela = ConcurrentHashMap.newKeySet();
        List<Integer> ordemParalela = Collections.synchronizedList(new ArrayList<>());

        long inicioPar = System.currentTimeMillis();
        numeros.parallelStream().forEach(numero -> {
            String nomeThread = Thread.currentThread().getName();
            threadsParalela.add(nomeThread);
            ordemParalela.add(numero);
            System.out.println("Thread: " + nomeThread + " - Número: " + numero);
            simularPausa();
        });
        long tempoParalelo = System.currentTimeMillis() - inicioPar;

        // =========================================================
        // Comparação dos resultados
        // =========================================================
        System.out.println("\n=== Comparação dos Resultados ===");
        System.out.println("1. Threads utilizadas na versão sequencial: " + threadsSequencial);
        System.out.println("2. Threads utilizadas na versão paralela  : " + threadsParalela);
        System.out.println("3. Ordem de processamento (sequencial)    : " + ordemSequencial);
        System.out.println("   Ordem de processamento (paralela)      : " + ordemParalela);
        System.out.println("4. Quantidade de threads distintas (seq.) : " + threadsSequencial.size());
        System.out.println("   Quantidade de threads distintas (par.) : " + threadsParalela.size());

        System.out.println("\n=== Desafio Adicional (com Thread.sleep(100)) ===");
        System.out.println("Tempo total sequencial: " + tempoSequencial + " ms");
        System.out.println("Tempo total paralelo  : " + tempoParalelo + " ms");
        if (tempoParalelo > 0) {
            double speedup = (double) tempoSequencial / tempoParalelo;
            System.out.printf("Speedup aproximado    : %.2fx%n", speedup);
        }

        // Observação: no parallelStream(), os elementos são divididos entre múltiplas threads
        // do ForkJoinPool.commonPool, portanto a ordem de saída com forEach() não garante
        // a mesma ordem da sequência original (1..20).
    }
}
