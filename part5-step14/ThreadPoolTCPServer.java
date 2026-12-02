import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ThreadPoolTCPServer {

    private static final int POOL_SIZE = 3;
    private static final int SHUTDOWN_WAIT_SECONDS = 60;

    private int port;
    private volatile boolean running;
    private volatile ServerSocket serverSocket;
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

        try (ServerSocket ss = new ServerSocket(port)) {

            serverSocket = ss;
            running = true;
            System.out.println("Thread pool server started on port " + port
                               + " (pool of " + POOL_SIZE + " threads)");
            System.out.println("Type 'stop' to shut the server down gracefully.");

            startConsoleThread();

            while (running) {
                Socket clientSocket = ss.accept();
                int clientId = ++nextClientId;
                threadPool.execute(new ClientHandler(clientSocket, clientId));
            }

        } catch (SocketException e) {
            if (running) {
                System.err.println("Server error: " + e.getMessage());
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());

        } finally {
            running = false;
            shutdownPool(threadPool);
        }
    }

    private void startConsoleThread() {
        Thread console = new Thread(() -> {
            try (BufferedReader in = new BufferedReader(
                    new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = in.readLine()) != null) {
                    if (line.trim().equals("stop")) {
                        stop();
                        return;
                    }
                }
            } catch (IOException e) {
            }
        }, "ConsoleReader");
        console.setDaemon(true);
        console.start();
    }

    private void stop() {
        System.out.println("Shutdown requested: no new connections accepted.");
        running = false;
        try {
            serverSocket.close();
        } catch (IOException e) {
            System.err.println("Error while closing the server socket: " + e.getMessage());
        }
    }

    private void shutdownPool(ExecutorService threadPool) {
        threadPool.shutdown();
        System.out.println("Waiting for the current clients to finish (max "
                           + SHUTDOWN_WAIT_SECONDS + " s)...");
        try {
            if (threadPool.awaitTermination(SHUTDOWN_WAIT_SECONDS, TimeUnit.SECONDS)) {
                System.out.println("All clients are finished.");
            } else {
                System.out.println("Timeout: some clients are still connected, closing anyway.");
                threadPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            threadPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
        System.out.println("Server stopped.");
        System.exit(0);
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