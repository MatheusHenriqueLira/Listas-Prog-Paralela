import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Lista 12 - Questão 5
 * Cliente TCP para testar o ServidorBoasVindas.
 * Exibe a mensagem inicial de boas-vindas recebida logo após a conexão
 * e permite enviar mensagens até digitar "sair".
 */
public class ClienteBoasVindas {

    private static final String HOST_PADRAO = "localhost";
    private static final int PORTA_PADRAO = 5000;

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : HOST_PADRAO;
        int porta = args.length > 1 ? Integer.parseInt(args[1]) : PORTA_PADRAO;

        try (Socket socket = new Socket(host, porta);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader teclado = new BufferedReader(
                     new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            // Recebe e exibe imediatamente a mensagem de boas-vindas enviada pelo servidor
            String mensagemBoasVindas = in.readLine();
            if (mensagemBoasVindas != null) {
                System.out.println("Servidor: " + mensagemBoasVindas);
            }

            String linha;
            while ((linha = teclado.readLine()) != null) {
                out.println(linha);
                String resposta = in.readLine();
                if (resposta == null) {
                    System.out.println("Conexão encerrada pelo servidor.");
                    break;
                }
                System.out.println("Servidor: " + resposta);
                if (linha.equalsIgnoreCase("sair")) {
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao conectar em " + host + ":" + porta + " - " + e.getMessage());
        }
    }
}
