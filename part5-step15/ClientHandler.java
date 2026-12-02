import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ClientHandler implements Runnable {

    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final AtomicInteger activeClients = new AtomicInteger(0);
    private static final AtomicInteger totalMessages = new AtomicInteger(0);

    private Socket clientSocket;
    private int clientId;
    private String clientIp;

    private BufferedReader reader;
    private PrintWriter writer;

    public ClientHandler(Socket clientSocket, int clientId) {
        this.clientSocket = clientSocket;
        this.clientId = clientId;
        this.clientIp = clientSocket.getInetAddress().getHostAddress();
    }

    @Override
    public void run() {

        activeClients.incrementAndGet();
        log("Client #" + clientId + " connected: " + clientIp + ":" + clientSocket.getPort()
            + " (served by " + Thread.currentThread().getName() + ")");

        ThreadPoolTCPServer.printThreadStats();

        try {
            reader = new BufferedReader(
                new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
            writer = new PrintWriter(
                new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8),
                true);

            writer.println("Welcome! You are client #" + clientId);

            String line;
            while ((line = reader.readLine()) != null) {

                if (line.equals("quit")) {
                    writer.println("Goodbye, client #" + clientId);
                    break;
                }

                totalMessages.incrementAndGet();
                System.out.println("#" + clientId + " [" + clientIp + "] " + line);
                writer.println("[" + clientIp + "] " + line);
            }

        } catch (IOException e) {
            System.err.println("Client " + clientId + " error: " + e.getMessage());

        } finally {
            cleanup();
        }
    }

    private void cleanup() {
        try {
            if (reader != null) reader.close();
        } catch (IOException e) {
        }
        if (writer != null) writer.close();

        try {
            if (clientSocket != null && !clientSocket.isClosed()) clientSocket.close();
        } catch (IOException e) {
            System.err.println("Client " + clientId + " close error: " + e.getMessage());
        }

        int active = activeClients.decrementAndGet();
        log("Client #" + clientId + " disconnected: " + clientIp
            + " (activeClients = " + active
            + ", totalMessages = " + totalMessages.get() + ")");
        ThreadPoolTCPServer.printThreadStats();
    }

    private void log(String message) {
        System.out.println(LocalDateTime.now().format(TIME_FORMAT) + " " + message);
    }
}