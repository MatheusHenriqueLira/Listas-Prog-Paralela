// importações necessárias
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.IntStream;

public class ServidorParaleloHorario {

    private static final int PORTA = 5005;  // porta de escuta
    private static final int NUM_THREADS_CLIENTES = 16; // qtde de threads criadas no pool
    private static final int NUM_THREADS_CPU = Runtime.getRuntime().availableProcessors(); // obtém número de cores

    private static final long MAX_N = 50_000_000L; // N máximo
    private static final DateTimeFormatter FORMATADOR_HORARIO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SSS");

    public static void main(String[] args) {

        ExecutorService executorClientes = Executors.newFixedThreadPool(NUM_THREADS_CLIENTES); // cria o executor

        ForkJoinPool executorCPU = new ForkJoinPool(NUM_THREADS_CPU); // cria o pool de threads
        // informações de recursos
        System.out.println("Processadores disponíveis: " + Runtime.getRuntime().availableProcessors());
        System.out.println("Threads de atendimento: " + NUM_THREADS_CLIENTES);
        System.out.println("Threads de processamento: " + NUM_THREADS_CPU);

        try (ServerSocket servidor = new ServerSocket(PORTA)) { // cria o socket do servidor

            System.out.println("Servidor escutando na porta " + PORTA);
            // laço de escuta na porta
            while (true) {
                // cria o socket do cliente
                Socket cliente = servidor.accept();
                // submete o socket para a thread de atendimento do pool
                executorClientes.submit(
                        () -> atender(cliente, executorCPU));
            }
        // tratamento de exceções e parada organizada do servidor
        } catch (IOException e) {
            System.err.println(
                    "Erro no servidor: " + e.getMessage());
        } finally {
            executorClientes.shutdown();
            executorCPU.shutdown();
        }
    }

    // thread para atender solicitação do cliente
    private static void atender(Socket cliente, ForkJoinPool executorCPU) {
        try (
            Socket socket = cliente;
            // fluxo de entrada do cliente
            BufferedReader entrada =
                new BufferedReader(
                    new InputStreamReader(
                        socket.getInputStream(),
                        StandardCharsets.UTF_8));
            // fluxo de saída do servidor
            PrintWriter saida =
                new PrintWriter(
                    socket.getOutputStream(),
                    true,
                    StandardCharsets.UTF_8)
        ) {
            // seta timeout no socket
            socket.setSoTimeout(60_000);

            String linha;

            while ((linha = entrada.readLine()) != null) {
                // registra o horário exato de recebimento da mensagem
                String horarioRecebimento = LocalDateTime.now().format(FORMATADOR_HORARIO);
                System.out.println("[" + horarioRecebimento + "] "
                        + Thread.currentThread().getName()
                        + " recebeu mensagem: \"" + linha + "\"");

                long n;
                // captura o que foi digitado
                try {
                    n = Long.parseLong(linha.trim());
                } catch (NumberFormatException e) {
                    saida.println("ERRO;N invalido;" + horarioRecebimento);
                    continue;
                }
                // testa se N está dentro dos limites
                if (n < 1 || n > MAX_N) {
                    saida.println("ERRO;N fora do intervalo permitido;" + horarioRecebimento);
                    continue;
                }
                // captura início do processamento
                long inicio = System.nanoTime();
                // submete a tarefa a thread do pool
                long resultado = executorCPU.submit(() ->
                    IntStream.rangeClosed(1, (int) n)
                        .parallel()
                        .mapToLong(i -> (long) i * i)
                        .sum()
                ).get();
                // captura tempo do processamento
                long duracao = System.nanoTime() - inicio;
                // mensagem para o cliente (incluindo o horário de recebimento)
                saida.println("OK;" + resultado + ";" + duracao + ";" + horarioRecebimento);

                System.out.println("[" + horarioRecebimento + "] "
                        + Thread.currentThread().getName()
                        + " processou N=" + n + " em " + duracao + " ns");
            }
          // tratamento de exceção
        } catch (Exception e) {
            System.err.println(
                    "Erro no atendimento: "
                            + e.getMessage());
        }
    }
}
