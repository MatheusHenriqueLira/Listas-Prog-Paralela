import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Lista 12 - Questão 5
 * Servidor TCP que envia uma mensagem inicial de boas-vindas assim que
 * a conexão de um cliente é aceita.
 */
public class ServidorBoasVindas {

    private static final int PORTA_PADRAO = 5000;

    public static void main(String[] args) {
        int porta = args.length > 0 ? Integer.parseInt(args[0]) : PORTA_PADRAO;

        try (ServerSocket servidor = new ServerSocket(porta)) {
            System.out.println("Servidor aguardando conexões na porta " + porta + "...");

            while (true) {
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado: " + cliente.getRemoteSocketAddress());
                new Thread(() -> atenderCliente(cliente)).start();
            }
        } catch (IOException e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        }
    }

    private static void atenderCliente(Socket cliente) {
        try (Socket socket = cliente;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

            // Envia a mensagem inicial de boas-vindas assim que a conexão é aceita
            out.println("Bem-vindo ao servidor! Conexão aceita com sucesso. Digite uma mensagem ou 'sair' para encerrar.");

            String mensagem;
            while ((mensagem = in.readLine()) != null) {
                System.out.println("[" + socket.getRemoteSocketAddress() + "] Recebido: " + mensagem);

                if (mensagem.equalsIgnoreCase("sair")) {
                    out.println("Conexão encerrada. Até logo!");
                    break;
                }

                out.println("Servidor recebeu: " + mensagem);
            }
        } catch (IOException e) {
            System.err.println("Erro na comunicação com o cliente: " + e.getMessage());
        } finally {
            System.out.println("Cliente desconectado: " + cliente.getRemoteSocketAddress());
        }
    }
}
