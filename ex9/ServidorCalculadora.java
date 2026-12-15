import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServidorCalculadora {

    private static final int PORTA = 5006;
    private static final int NUM_THREADS_CLIENTES = 16;
    private static final String ARQUIVO_LOG = "operacoes_calculadora.log";
    private static final DateTimeFormatter FORMATADOR_HORARIO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SSS");
    private static final Object LOG_LOCK = new Object();

    public static void main(String[] args) {
        ExecutorService executorClientes = Executors.newFixedThreadPool(NUM_THREADS_CLIENTES);

        System.out.println("Servidor da Calculadora iniciado na porta " + PORTA);
        System.out.println("Formato esperado: OPERACAO;A;B (ex: SOMAR;10;5 ou +;10;5) ou SAIR");

        try (ServerSocket servidor = new ServerSocket(PORTA)) {
            while (true) {
                Socket cliente = servidor.accept();
                executorClientes.submit(() -> atender(cliente));
            }
        } catch (IOException e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        } finally {
            executorClientes.shutdown();
        }
    }

    private static void atender(Socket cliente) {
        String enderecoCliente = cliente.getRemoteSocketAddress().toString();
        registrar("CONEXAO", enderecoCliente, "Cliente conectado");

        try (
            Socket socket = cliente;
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter saida = new PrintWriter(
                    socket.getOutputStream(), true, StandardCharsets.UTF_8)
        ) {
            socket.setSoTimeout(60_000);

            String linha;
            // Aceita múltiplas operações na mesma conexão até o cliente encerrar ou enviar SAIR
            while ((linha = entrada.readLine()) != null) {
                String comando = linha.trim();
                if (comando.isEmpty()) {
                    continue;
                }
                if (comando.equalsIgnoreCase("SAIR")) {
                    saida.println("OK;Conexao encerrada");
                    registrar("DESCONEXAO", enderecoCliente, "Cliente solicitou SAIR");
                    break;
                }

                String resposta = processarOperacao(comando, enderecoCliente);
                saida.println(resposta);
            }
        } catch (Exception e) {
            registrar("ERRO", enderecoCliente, "Erro no atendimento: " + e.getMessage());
        }
    }

    private static String processarOperacao(String comando, String enderecoCliente) {
        String[] partes = comando.split(";");
        if (partes.length != 3) {
            registrar("OPERACAO_INVALIDA", enderecoCliente, "Comando: " + comando);
            return "ERRO;Formato invalido. Use OPERACAO;A;B";
        }

        String operacao = partes[0].trim().toUpperCase();
        double a;
        double b;
        try {
            a = Double.parseDouble(partes[1].trim());
            b = Double.parseDouble(partes[2].trim());
        } catch (NumberFormatException e) {
            registrar("OPERACAO_INVALIDA", enderecoCliente, "Operandos invalidos em: " + comando);
            return "ERRO;Operandos invalidos";
        }

        double resultado;
        switch (operacao) {
            case "SOMAR":
            case "+":
                resultado = a + b;
                break;
            case "SUBTRAIR":
            case "-":
                resultado = a - b;
                break;
            case "MULTIPLICAR":
            case "*":
                resultado = a * b;
                break;
            case "DIVIDIR":
            case "/":
                if (b == 0) {
                    registrar("ERRO_DIVISAO_ZERO", enderecoCliente, a + " / " + b);
                    return "ERRO;Divisao por zero";
                }
                resultado = a / b;
                break;
            default:
                registrar("OPERACAO_DESCONHECIDA", enderecoCliente, "Operacao: " + operacao);
                return "ERRO;Operacao desconhecida";
        }

        registrar("OPERACAO", enderecoCliente, operacao + "(" + a + ", " + b + ") = " + resultado);
        return "OK;" + resultado;
    }

    private static void registrar(String tipo, String cliente, String detalhe) {
        String horario = LocalDateTime.now().format(FORMATADOR_HORARIO);
        String linhaLog = String.format("[%s] [%s] [%s] (%s) %s",
                horario, Thread.currentThread().getName(), tipo, cliente, detalhe);

        synchronized (LOG_LOCK) {
            System.out.println(linhaLog);
            try (PrintWriter logWriter = new PrintWriter(
                    new FileWriter(ARQUIVO_LOG, StandardCharsets.UTF_8, true))) {
                logWriter.println(linhaLog);
            } catch (IOException e) {
                System.err.println("Falha ao gravar no arquivo de log: " + e.getMessage());
            }
        }
    }
}
