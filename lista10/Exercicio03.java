import java.util.concurrent.CompletableFuture;


public class Exercicio03 {

    private static double calcularMedia(double[] notas) {
        double soma = 0.0;
        for (double nota : notas) {
            soma += nota;
        }
        return soma / notas.length;
    }

    private static void simularProcessamento(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) {
        double[] notasProvas = {7.0, 8.0};
        double[] notasTrabalhos = {8.5, 9.5};

        CompletableFuture<Double> futuroMediaProvas = CompletableFuture.supplyAsync(() -> {
            simularProcessamento(200);
            String thread = Thread.currentThread().getName();
            double media = calcularMedia(notasProvas);
            System.out.println("Operação: Média das provas | Thread: " + thread + " | Resultado: " + media);
            return media;
        });

        CompletableFuture<Double> futuroMediaTrabalhos = CompletableFuture.supplyAsync(() -> {
            simularProcessamento(200);
            String thread = Thread.currentThread().getName();
            double media = calcularMedia(notasTrabalhos);
            System.out.println("Operação: Média dos trabalhos | Thread: " + thread + " | Resultado: " + media);
            return media;
        });
        CompletableFuture<Double> futuroMediaFinal = futuroMediaProvas.thenCombine(
                futuroMediaTrabalhos,
                (mediaProvas, mediaTrabalhos) -> {
                    String thread = Thread.currentThread().getName();
                    double mediaFinal = (mediaProvas + mediaTrabalhos) / 2.0;
                    System.out.println("Operação: Combinação (Média final) | Thread: " + thread);
                    return mediaFinal;
                }
        );

        double mediaFinal = futuroMediaFinal.join();
        double mediaProvas = futuroMediaProvas.join();
        double mediaTrabalhos = futuroMediaTrabalhos.join();

        System.out.println();
        System.out.println("Média das provas: " + mediaProvas);
        System.out.println("Média dos trabalhos: " + mediaTrabalhos);
        System.out.println("Média final: " + mediaFinal);
    }
}
