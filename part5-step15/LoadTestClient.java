import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class LoadTestClient {

    public static void main(String[] args) throws InterruptedException {

        String host = (args.length > 0) ? args[0] : "localhost";
        int port    = (args.length > 1) ? Integer.parseInt(args[1]) : 8080;
        int n       = (args.length > 2) ? Integer.parseInt(args[2]) : 50;
        int m       = (args.length > 3) ? Integer.parseInt(args[3]) : 1000;

        Thread[] threads = new Thread[n];
        long start = System.nanoTime();

        for (int i = 0; i < n; i++) {
            final int id = i;
            threads[i] = new Thread(() -> runClient(host, port, m, id), "LoadClient-" + i);
            threads[i].start();
        }

        for (Thread t : threads) {
            t.join();
        }

        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("Done: " + n + " clients x " + m + " lines = "
            + ((long) n * m) + " lines expected, in " + ms + " ms");
    }

    private static void runClient(String host, int port, int m, int id) {

        try (Socket socket = new Socket(host, port)) {

            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                true);

            in.readLine();

            for (int j = 0; j < m; j++) {
                out.println("client " + id + " line " + j);
                if (in.readLine() == null) {
                    System.err.println("LoadClient-" + id + ": server closed the connection");
                    return;
                }
            }

        } catch (IOException e) {
            System.err.println("LoadClient-" + id + " error: " + e.getMessage());
        }
    }
}