import java.io.*;
import java.net.*;

/**
 * Servidor TCP que devolve a mensagem recebida em letras maiúsculas.
 * Uma thread por cliente. Digite "sair" no cliente para encerrar a conexão.
 */
public class ServidorMaiusculas {

    private static final int PORTA = 5000;

    public static void main(String[] args) throws IOException {
        try (ServerSocket servidor = new ServerSocket(PORTA)) {
            System.out.println("Servidor aguardando conexões na porta " + PORTA + "...");
            while (true) {
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado: " + cliente.getRemoteSocketAddress());
                new Thread(() -> atender(cliente)).start();
            }
        }
    }

    private static void atender(Socket cliente) {
        try (Socket c = cliente;
             BufferedReader in = new BufferedReader(new InputStreamReader(c.getInputStream()));
             PrintWriter out = new PrintWriter(c.getOutputStream(), true)) {

            String mensagem;
            while ((mensagem = in.readLine()) != null) {
                if (mensagem.equalsIgnoreCase("sair")) {
                    out.println("TCHAU!");
                    break;
                }
                System.out.println("Recebido: " + mensagem);
                out.println(mensagem.toUpperCase());
            }
        } catch (IOException e) {
            System.out.println("Erro com cliente: " + e.getMessage());
        }
        System.out.println("Cliente desconectado.");
    }
}
