import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Lista 12 - Exercício 03:
 * Cliente TCP que envia dez mensagens automaticamente ao servidor e exibe as respostas.
 *
 * Uso opcional: java Cliente [host] [porta]
 * Padrão: localhost 5000
 */
public class Cliente {
    private static final int TOTAL_MENSAGENS = 10;

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int porta = args.length > 1 ? Integer.parseInt(args[1]) : 5000;

        try (Socket socket = new Socket(host, porta);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            System.out.println("Conectado a " + host + ":" + porta + ". Enviando " + TOTAL_MENSAGENS + " mensagens...");

            for (int i = 1; i <= TOTAL_MENSAGENS; i++) {
                String mensagem = "Mensagem automatica " + i;
                out.println(mensagem);
                System.out.println("Enviado: " + mensagem);

                String resposta = in.readLine();
                if (resposta == null) {
                    System.out.println("Servidor encerrou a conexão.");
                    break;
                }
                System.out.println("Servidor: " + resposta);
            }

            out.println("sair");
            String despedida = in.readLine();
            if (despedida != null) {
                System.out.println("Servidor: " + despedida);
            }
        } catch (IOException e) {
            System.err.println("Erro na comunicação com " + host + ":" + porta + " - " + e.getMessage());
            System.exit(1);
        }
    }
}
