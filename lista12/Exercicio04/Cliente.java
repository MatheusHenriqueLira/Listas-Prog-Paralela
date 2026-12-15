import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;

/**
 * Lista 12 - Questão 4:
 * Cliente TCP modificado para receber o endereço IP e a porta por argumentos da linha de comando.
 *
 * Uso: java Cliente <endereco_ip> <porta>
 * Exemplo: java Cliente 127.0.0.1 5000
 */
public class Cliente {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Uso: java Cliente <endereco_ip> <porta>");
            System.exit(1);
        }

        String ip = args[0];
        int porta;

        try {
            porta = Integer.parseInt(args[1]);
            if (porta < 1 || porta > 65535) {
                System.err.println("Erro: a porta deve estar entre 1 e 65535.");
                System.exit(1);
                return;
            }
        } catch (NumberFormatException e) {
            System.err.println("Erro: porta inválida (" + args[1] + "). Informe um número inteiro.");
            System.exit(1);
            return;
        }

        try (Socket socket = new Socket(ip, porta);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {

            System.out.println("Conectado a " + ip + ":" + porta + ". Digite mensagens (\"sair\" para encerrar):");
            String linha;
            while ((linha = teclado.readLine()) != null) {
                out.println(linha);
                String resposta = in.readLine();
                if (resposta == null) {
                    break;
                }
                System.out.println("Servidor: " + resposta);
                if (linha.equalsIgnoreCase("sair")) {
                    break;
                }
            }
        } catch (UnknownHostException e) {
            System.err.println("Host desconhecido: " + ip);
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Erro de comunicação com " + ip + ":" + porta + " - " + e.getMessage());
            System.exit(1);
        }
    }
}
