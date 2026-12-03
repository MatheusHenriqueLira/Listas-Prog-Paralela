import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.IntStream;

public class CustomForkJoinPoolDemo {

    record ResultadoExecucao(
            String nomeVersao,
            String poolUtilizado,
            int qtdThreads,
            long tempoMs,
            Set<String> threadsObservadas
    ) {}

    public static void main(String[] args) throws Exception {
        List<Integer> numbers = IntStream.rangeClosed(1, 100_000)
                .boxed()
                .toList();

        // VERSÃO 1: parallelStream() usando o ForkJoinPool.commonPool()
        System.out.println("=== Executando Versão 1 (commonPool) ===");
        ResultadoExecucao v1 = executarNoCommonPool(numbers);

        // VERSÃO 2: parallelStream() submetido a um ForkJoinPool(4)
        System.out.println("\n=== Executando Versão 2 (ForkJoinPool próprio com 4 threads) ===");
        ResultadoExecucao v2 = executarNoPoolProprio("Versão 2", numbers, 4);

        // TABELA COMPARATIVA (Versão 1 vs Versão 2)
        System.out.println("\n=== COMPARAÇÃO: VERSÃO 1 vs VERSÃO 2 ===");
        System.out.printf("%-22s | %-30s | %-30s%n", "Característica", "Versão 1", "Versão 2");
        System.out.println("-".repeat(88));
        System.out.printf("%-22s | %-30s | %-30s%n", "Tipo de Stream", "Paralela", "Paralela");
        System.out.printf("%-22s | %-30s | %-30s%n", "Pool utilizado", v1.poolUtilizado(), v2.poolUtilizado());
        System.out.printf("%-22s | %-30d | %-30d%n", "Número de threads", v1.qtdThreads(), v2.qtdThreads());
        System.out.printf("%-22s | %-30s | %-30s%n", "Tempo de execução", v1.tempoMs() + " ms", v2.tempoMs() + " ms");
        System.out.println("Threads observadas (V1): " + v1.threadsObservadas());
        System.out.println("Threads observadas (V2): " + v2.threadsObservadas());

        System.out.println("\n=== DESAFIO ADICIONAL: ESCALABILIDADE DO POOL ===");
        int[] tamanhosPool = {2, 4, 8};

        for (int tamanho : tamanhosPool) {
            ResultadoExecucao res = executarNoPoolProprio("Pool(" + tamanho + ")", numbers, tamanho);
            System.out.printf(
                    "ForkJoinPool(%d) -> Tempo: %5d ms | Threads distintas: %d (%s)%n",
                    tamanho,
                    res.tempoMs(),
                    res.qtdThreads(),
                    res.threadsObservadas()
            );
        }
    }

    private static ResultadoExecucao executarNoCommonPool(List<Integer> numbers) {
        Set<String> threads = ConcurrentHashMap.newKeySet();
        long inicio = System.currentTimeMillis();

        numbers.parallelStream().forEach(numero -> {
            String nomeThread = Thread.currentThread().getName();
            threads.add(nomeThread);

            if (numero % 25_000 == 0) {
                System.out.println("Thread: " + nomeThread + " | Número: " + numero);
            }

            processamentoPesado(numero);
        });

        long tempoTotal = System.currentTimeMillis() - inicio;
        return new ResultadoExecucao(
                "Versão 1",
                "ForkJoinPool.commonPool",
                threads.size(),
                tempoTotal,
                threads
        );
    }

    private static ResultadoExecucao executarNoPoolProprio(String label, List<Integer> numbers, int numThreads)
            throws Exception {
        Set<String> threads = ConcurrentHashMap.newKeySet();
        ForkJoinPool customPool = new ForkJoinPool(numThreads);

        long inicio = System.currentTimeMillis();
        try {

            customPool.submit(() ->
                numbers.parallelStream().forEach(numero -> {
                    String nomeThread = Thread.currentThread().getName();
                    threads.add(nomeThread);

                    if (numero % 25_000 == 0) {
                        System.out.println("Thread: " + nomeThread + " | Número: " + numero);
                    }

                    processamentoPesado(numero);
                })
            ).get(); 
        } finally {
            customPool.shutdown();
        }

        long tempoTotal = System.currentTimeMillis() - inicio;
        return new ResultadoExecucao(
                label,
                "ForkJoinPool(" + numThreads + ")",
                threads.size(),
                tempoTotal,
                threads
        );
    }

    private static long processamentoPesado(int numero) {
        long resultado = 0;
        for (int i = 0; i < 10_000; i++) {
            resultado += Math.sqrt((long) numero * i + 1);
        }
        return resultado;
    }
}
