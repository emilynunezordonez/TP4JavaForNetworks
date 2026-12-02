import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadPoolTCPServer {

    private static final int POOL_SIZE = 3;

    private int port;
    private boolean running;
    private int nextClientId = 0;

    public ThreadPoolTCPServer(int port) {
        this.port = port;
        this.running = false;
    }

    public ThreadPoolTCPServer() {
        this(8080);
    }

    public void launch() {

        ExecutorService threadPool = Executors.newFixedThreadPool(POOL_SIZE);

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            running = true;
            System.out.println("Thread pool server started on port " + port
                               + " (pool of " + POOL_SIZE + " threads)");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                int clientId = ++nextClientId;
                threadPool.execute(new ClientHandler(clientSocket, clientId));
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());

        } finally {
            running = false;
            threadPool.shutdownNow();
        }
    }

    @Override
    public String toString() {
        return "ThreadPoolTCPServer [port=" + port +
               ", running=" + running + "]";
    }

    public static void main(String[] args) {

        ThreadPoolTCPServer server;

        if (args.length > 0) {
            server = new ThreadPoolTCPServer(Integer.parseInt(args[0]));
        } else {
            server = new ThreadPoolTCPServer();
        }

        System.out.println(server);
        server.launch();
    }
}