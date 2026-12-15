import java.io.*;
import java.net.*;
import java.time.Duration;
import java.time.Instant;

/**
 * Servidor TCP com protocolo textual simples (uma linha por comando):
 *   LOGIN <usuario>  -> autentica o cliente
 *   ECHO <texto>     -> devolve o texto (exige LOGIN)
 *   STATUS           -> informa usuário, tempo de conexão e nº de comandos
 *   SAIR             -> encerra a conexão
 */
public class ServidorProtocolo {

    private static final int PORTA = 6000;

    public static void main(String[] args) throws IOException {
        try (ServerSocket servidor = new ServerSocket(PORTA)) {
            System.out.println("Servidor de protocolo na porta " + PORTA + "...");
            while (true) {
                Socket cliente = servidor.accept();
                new Thread(() -> atender(cliente)).start();
            }
        }
    }

    private static void atender(Socket cliente) {
        Instant inicio = Instant.now();
        String usuario = null;
        int comandos = 0;

        try (Socket c = cliente;
             BufferedReader in = new BufferedReader(new InputStreamReader(c.getInputStream()));
             PrintWriter out = new PrintWriter(c.getOutputStream(), true)) {

            out.println("OK Bem-vindo. Comandos: LOGIN <usuario>, ECHO <texto>, STATUS, SAIR");

            String linha;
            while ((linha = in.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty()) continue;

                String[] partes = linha.split("\\s+", 2);
                String comando = partes[0].toUpperCase();
                String argumento = partes.length > 1 ? partes[1] : "";
                comandos++;

                switch (comando) {
                    case "LOGIN":
                        if (argumento.isEmpty()) {
                            out.println("ERRO Uso: LOGIN <usuario>");
                        } else if (usuario != null) {
                            out.println("ERRO Já autenticado como " + usuario);
                        } else {
                            usuario = argumento;
                            out.println("OK Login realizado: " + usuario);
                        }
                        break;

                    case "ECHO":
                        if (usuario == null) {
                            out.println("ERRO Faça LOGIN primeiro");
                        } else {
                            out.println("OK " + argumento);
                        }
                        break;

                    case "STATUS":
                        long segundos = Duration.between(inicio, Instant.now()).getSeconds();
                        out.println("OK usuario=" + (usuario == null ? "(nao autenticado)" : usuario)
                                + " conectado_ha=" + segundos + "s comandos=" + comandos);
                        break;

                    case "SAIR":
                        out.println("OK Até logo");
                        System.out.println("Cliente " + (usuario == null ? "anônimo" : usuario) + " saiu.");
                        return;

                    default:
                        out.println("ERRO Comando desconhecido: " + comando);
                }
            }
        } catch (IOException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}
