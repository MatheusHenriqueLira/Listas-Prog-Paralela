import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProcessamentoArquivos {

    // Simula o processamento de um arquivo
    private static String processarArquivo(int id) {
        String thread = Thread.currentThread().getName();
        System.out.println("Iniciando arquivo " + id + "... [Thread: " + thread + "]");
        try {
            Thread.sleep(1000 + id * 500L); // tempo diferente para cada arquivo
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "Arquivo " + id + ": Processado [Thread: " + thread + "]";
    }

    public static void main(String[] args) {
        // Pool com 4 threads para garantir que os 4 arquivos rodem ao mesmo tempo
        ExecutorService executor = Executors.newFixedThreadPool(4);

        List<CompletableFuture<String>> futuros = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            final int id = i;
            futuros.add(CompletableFuture.supplyAsync(() -> processarArquivo(id), executor));
        }

        // Aguarda a conclusão de todas as tarefas
        CompletableFuture<Void> todos =
                CompletableFuture.allOf(futuros.toArray(new CompletableFuture[0]));
        todos.join();

        System.out.println("\nTodos os arquivos foram processados.");

        // Resultados individuais (join() não bloqueia mais: tudo já terminou)
        for (CompletableFuture<String> f : futuros) {
            System.out.println(f.join());
        }

        executor.shutdown();
    }
}
