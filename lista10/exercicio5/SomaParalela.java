import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

public class SomaParalela {

    private static final int TAMANHO = 50_000_000;

    public static void main(String[] args) {
        // 1. Criar o vetor com 50 milhões de posições
        int[] vetor = new int[TAMANHO];

        // 2. Inicializar todas as posições com 1
        Arrays.fill(vetor, 1);

        long inicio = System.nanoTime();

        // 3 e 4. Dividir o vetor em quatro partes e criar quatro CompletableFuture
        // 5. Executar as quatro somas de forma assíncrona
        CompletableFuture<Long> tarefa1 = CompletableFuture.supplyAsync(() -> somarIntervalo(vetor, 0, 12_499_999, 1));
        CompletableFuture<Long> tarefa2 = CompletableFuture.supplyAsync(() -> somarIntervalo(vetor, 12_500_000, 24_999_999, 2));
        CompletableFuture<Long> tarefa3 = CompletableFuture.supplyAsync(() -> somarIntervalo(vetor, 25_000_000, 37_499_999, 3));
        CompletableFuture<Long> tarefa4 = CompletableFuture.supplyAsync(() -> somarIntervalo(vetor, 37_500_000, 49_999_999, 4));

        // 6. Utilizar allOf() para aguardar as tarefas
        CompletableFuture<Void> todasTarefas = CompletableFuture.allOf(tarefa1, tarefa2, tarefa3, tarefa4);
        todasTarefas.join();

        // 7. Utilizar join() para obter os resultados e 8. Somar os resultados parciais
        long resultado = tarefa1.join() + tarefa2.join() + tarefa3.join() + tarefa4.join();

        // 9. Medir o tempo total de execução
        long fim = System.nanoTime();
        double tempoMs = (fim - inicio) / 1_000_000.0;

        // 10. Exibir o resultado final
        System.out.println("Resultado = " + resultado);
        System.out.printf("Tempo total de execução: %.2f ms%n", tempoMs);
    }

    private static long somarIntervalo(int[] vetor, int inicio, int fim, int numeroTarefa) {
        // 11. Exibir o nome da thread responsável por cada tarefa
        System.out.println("Tarefa " + numeroTarefa + " executada na thread: " + Thread.currentThread().getName());
        long soma = 0;
        for (int i = inicio; i <= fim; i++) {
            soma += vetor[i];
        }
        return soma;
    }
}
