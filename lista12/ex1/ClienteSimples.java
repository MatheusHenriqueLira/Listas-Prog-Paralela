import java.io.*;
import java.net.*;

/** Cliente de teste: lê do teclado, envia ao servidor e mostra a resposta. */
public class ClienteSimples {
    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "localhost";
        int porta = args.length > 1 ? Integer.parseInt(args[1]) : 5000;

        try (Socket socket = new Socket(host, porta);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {

            System.out.println("Conectado. Digite mensagens (\"sair\" para encerrar):");
            String linha;
            while ((linha = teclado.readLine()) != null) {
                out.println(linha);
                String resposta = in.readLine();
                if (resposta == null) break;
                System.out.println("Servidor: " + resposta);
                if (linha.equalsIgnoreCase("sair")) break;
            }
        }
    }
}
