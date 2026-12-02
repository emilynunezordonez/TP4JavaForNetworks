import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ConnectionThread extends Thread {

    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static int activeClients = 0;
    private static int totalMessages = 0;
    private static final Object lock = new Object();

    private Socket clientSocket;
    private int clientId;
    private String clientIp;

    private BufferedReader reader;
    private PrintWriter writer;

    public ConnectionThread(Socket clientSocket, int clientId) {
        this.clientSocket = clientSocket;
        this.clientId = clientId;
        this.clientIp = clientSocket.getInetAddress().getHostAddress();
        setName("ClientHandler-" + clientId);
    }

    @Override
    public void run() {

        synchronized (lock) {
            activeClients++;
        }
        log("Client #" + clientId + " connected: " + clientIp + ":" + clientSocket.getPort());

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

                synchronized (lock) {
                    totalMessages++;
                }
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

        int active;
        int total;
        synchronized (lock) {
            activeClients--;
            active = activeClients;
            total = totalMessages;
        }
        log("Client #" + clientId + " disconnected: " + clientIp
            + " (activeClients = " + active
            + ", totalMessages = " + total + ")");
    }

    private void log(String message) {
        System.out.println(LocalDateTime.now().format(TIME_FORMAT) + " " + message);
    }
}