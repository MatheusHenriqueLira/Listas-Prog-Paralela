import java.io.*;
import java.net.*;

/** Cliente interativo para testar o protocolo (LOGIN, ECHO, STATUS, SAIR). */
public class ClienteProtocolo {
    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "localhost";
        int porta = args.length > 1 ? Integer.parseInt(args[1]) : 6000;

        try (Socket socket = new Socket(host, porta);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {

            System.out.println(in.readLine()); // mensagem de boas-vindas
            String linha;
            while ((linha = teclado.readLine()) != null) {
                out.println(linha);
                String resposta = in.readLine();
                if (resposta == null) break;
                System.out.println(resposta);
                if (linha.trim().equalsIgnoreCase("SAIR")) break;
            }
        }
    }
}
