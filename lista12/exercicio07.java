import java.io.BufferedInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorArquivoTCP {

    private static final int PORTA = 5000;
    private static final String CAMINHO_ARQUIVO = "arquivo_origem.bin";

    public static void main(String[] args) {
        File arquivo = new File(CAMINHO_ARQUIVO);

        if (!arquivo.exists() || !arquivo.isFile()) {
            System.err.println("Arquivo não encontrado: " + arquivo.getAbsolutePath());
            return;
        }

        try (ServerSocket serverSocket = new ServerSocket(PORTA)) {
            System.out.println("Servidor TCP aguardando conexões na porta " + PORTA + "...");

            while (true) {
                try (Socket clientSocket = serverSocket.accept();
                     DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream());
                     BufferedInputStream fileIn = new BufferedInputStream(new FileInputStream(arquivo))) {

                    System.out.println("Cliente conectado: " + clientSocket.getInetAddress());

                    long tamanhoArquivo = arquivo.length();

                    out.writeLong(tamanhoArquivo);
                    System.out.println("Cabeçalho enviado (tamanho): " + tamanhoArquivo + " bytes");

                    byte[] buffer = new byte[8192];
                    int bytesLidos;
                    long totalEnviado = 0;

                    while ((bytesLidos = fileIn.read(buffer)) != -1) {
                        out.write(buffer, 0, bytesLidos);
                        totalEnviado += bytesLidos;
                    }

                    out.flush();
                    System.out.println("Transferência concluída! Total enviado: " + totalEnviado + " bytes.\n");

                } catch (IOException e) {
                    System.err.println("Erro durante a transferência com o cliente: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao iniciar o servidor na porta " + PORTA + ": " + e.getMessage());
        }
    }
}

// =======================================================================================================================

import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ClienteArquivoTCP {

    private static final String HOST = "localhost";
    private static final int PORTA = 5000;
    private static final String ARQUIVO_DESTINO = "arquivo_recebido.bin";

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PORTA);
             DataInputStream in = new DataInputStream(socket.getInputStream());
             BufferedOutputStream fileOut = new BufferedOutputStream(new FileOutputStream(ARQUIVO_DESTINO))) {

            System.out.println("Conectado ao servidor " + HOST + ":" + PORTA);

            long tamanhoEsperado = in.readLong();
            System.out.println("Tamanho informado pelo cabeçalho: " + tamanhoEsperado + " bytes");

            byte[] buffer = new byte[8192];
            long totalRecebido = 0;

            while (totalRecebido < tamanhoEsperado) {
                long restante = tamanhoEsperado - totalRecebido;
                int bytesParaLer = (int) Math.min(buffer.length, restante);

                int bytesLidos = in.read(buffer, 0, bytesParaLer);
                if (bytesLidos == -1) {
                    throw new IOException("Conexão encerrada prematuramente antes de receber todo o arquivo.");
                }

                fileOut.write(buffer, 0, bytesLidos);
                totalRecebido += bytesLidos;
            }

            fileOut.flush();
            System.out.println("Arquivo salvo com sucesso (" + totalRecebido + " bytes) em: " + ARQUIVO_DESTINO);

        } catch (IOException e) {
            System.err.println("Erro no cliente: " + e.getMessage());
        }
    }
}
