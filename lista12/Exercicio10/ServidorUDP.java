import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

/**
 * Lista 12 - Exercício 10:
 * Servidor UDP que recebe medições de sensores contendo:
 * identificador, valor e timestamp (formato esperado: "identificador;valor;timestamp").
 *
 * Uso opcional: java ServidorUDP [porta]
 * Padrão: 9876
 */
public class ServidorUDP {
    private static final int PORTA_PADRAO = 9876;
    private static final int TAMANHO_BUFFER = 1024;

    public static void main(String[] args) {
        int porta = args.length > 0 ? Integer.parseInt(args[0]) : PORTA_PADRAO;

        try (DatagramSocket socket = new DatagramSocket(porta)) {
            System.out.println("Servidor UDP de sensores aguardando medições na porta " + porta + "...");
            byte[] buffer = new byte[TAMANHO_BUFFER];

            while (true) {
                DatagramPacket pacote = new DatagramPacket(buffer, buffer.length);
                socket.receive(pacote);

                String mensagem = new String(
                        pacote.getData(),
                        0,
                        pacote.getLength(),
                        StandardCharsets.UTF_8
                ).trim();

                processarMedicao(mensagem, pacote);
                enviarConfirmacao(socket, pacote, "RECEBIDO");
            }
        } catch (IOException e) {
            System.err.println("Erro no servidor UDP: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void processarMedicao(String mensagem, DatagramPacket pacote) {
        String[] partes = mensagem.split(";");
        if (partes.length != 3) {
            System.out.printf("Pacote inválido de %s:%d -> \"%s\" (esperado: id;valor;timestamp)%n",
                    pacote.getAddress().getHostAddress(), pacote.getPort(), mensagem);
            return;
        }

        String identificador = partes[0].trim();
        String valorTexto = partes[1].trim();
        String timestamp = partes[2].trim();

        try {
            double valor = Double.parseDouble(valorTexto);
            System.out.printf("Medição recebida de %s:%d | Sensor: %s | Valor: %.2f | Timestamp: %s%n",
                    pacote.getAddress().getHostAddress(),
                    pacote.getPort(),
                    identificador,
                    valor,
                    timestamp);
        } catch (NumberFormatException e) {
            System.out.printf("Valor numérico inválido de %s:%d -> \"%s\"%n",
                    pacote.getAddress().getHostAddress(), pacote.getPort(), mensagem);
        }
    }

    private static void enviarConfirmacao(DatagramSocket socket, DatagramPacket origem, String resposta)
            throws IOException {
        byte[] dados = resposta.getBytes(StandardCharsets.UTF_8);
        DatagramPacket ack = new DatagramPacket(
                dados,
                dados.length,
                origem.getAddress(),
                origem.getPort()
        );
        socket.send(ack);
    }
}
