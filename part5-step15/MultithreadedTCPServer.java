import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class MultithreadedTCPServer {

    private int port;
    private boolean running;
    private int nextClientId = 0;

    public MultithreadedTCPServer(int port) {
        this.port = port;
        this.running = false;
    }

    public MultithreadedTCPServer() {
        this(8080);
    }

    public void launch() {

        try (ServerSocket serverSocket = new ServerSocket(port, 500)) {

            running = true;
            System.out.println("Multithreaded server started on port " + port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                int clientId = ++nextClientId;
                new ConnectionThread(clientSocket, clientId).start();
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());

        } finally {
            running = false;
        }
    }

    static void printThreadStats() {
        Runtime runtime = Runtime.getRuntime();
        System.out.println("=== Thread statistics ===");
        System.out.println("Active threads: " + Thread.activeCount());
        System.out.println("Memory used: "
            + (runtime.totalMemory() - runtime.freeMemory()) / 1024 + " KB");
    }

    @Override
    public String toString() {
        return "MultithreadedTCPServer [port=" + port +
               ", running=" + running + "]";
    }

    public static void main(String[] args) {

        MultithreadedTCPServer server;

        if (args.length > 0) {
            server = new MultithreadedTCPServer(Integer.parseInt(args[0]));
        } else {
            server = new MultithreadedTCPServer();
        }

        System.out.println(server);
        server.launch();
    }
}