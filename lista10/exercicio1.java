import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class Questao1CompletableFuture {

    public static void main(String[] args) {
        int a = 10;
        int b = 5;

        CompletableFuture<Integer> futuroSoma = CompletableFuture.supplyAsync(() -> {
            simularTrabalho();
            System.out.println("Operação: Soma | Thread: " + Thread.currentThread().getName());
            return a + b;
        });

        CompletableFuture<Integer> futuroSubtracao = CompletableFuture.supplyAsync(() -> {
            simularTrabalho();
            System.out.println("Operação: Subtração | Thread: " + Thread.currentThread().getName());
            return a - b;
        });

        CompletableFuture<Integer> futuroMultiplicacao = CompletableFuture.supplyAsync(() -> {
            simularTrabalho();
            System.out.println("Operação: Multiplicação | Thread: " + Thread.currentThread().getName());
            return a * b;
        });

        CompletableFuture<Void> todasTarefas = CompletableFuture.allOf(
                futuroSoma, futuroSubtracao, futuroMultiplicacao
        );
        todasTarefas.join();

        System.out.println("Soma = " + futuroSoma.join());
        System.out.println("Subtração = " + futuroSubtracao.join());
        System.out.println("Multiplicação = " + futuroMultiplicacao.join());
    }

    private static void simularTrabalho() {
        try {
            TimeUnit.MILLISECONDS.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
