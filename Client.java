import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Client {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter server address: ");
        String address = scanner.nextLine();

        System.out.print("Enter server port: ");
        int port = scanner.nextInt();
        scanner.nextLine();

        while (true) {
            System.out.println("\nSelect a command to send:");
            System.out.println("1. Get Date and Time");
            System.out.println("2. Get Server Uptime");
            System.out.println("3. Get Memory Usage");
            System.out.println("4. Get Netstat");
            System.out.println("5. Get Current Users");
            System.out.println("6. Get Running Processes");
            System.out.println("7. Exit");

            String command = scanner.nextLine();
            if (command.equals("7")) break;

            System.out.print("Enter number of clients to spawn: ");
            int numClients = scanner.nextInt();
            scanner.nextLine();

            ExecutorService executor = Executors.newFixedThreadPool(numClients);
            List<Future<Long>> results = new ArrayList<>();

            for (int i = 0; i < numClients; i++) {
                String cmd = command;
                results.add(executor.submit(() -> {
                    long startTime = System.currentTimeMillis();
                    try (
                            Socket socket = new Socket(InetAddress.getByName(address), port);
                            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
                    ) {
                        out.println(cmd);
                        out.flush();
                        String response;
                        while ((response = in.readLine()) != null) {
                            System.out.println(response);
                        }
                    } catch (IOException e) {
                        System.err.println("Client error: " + e.getMessage());
                        return 0L;
                    }
                    long endTime = System.currentTimeMillis();
                    return endTime - startTime;
                }));
            }

            long totalTime = 0;
            int successCount = 0;
            List<Long> times = new ArrayList<>();

            for (Future<Long> result : results) {
                try {
                    long t = result.get();
                    if (t > 0) {
                        times.add(t);
                        totalTime += t;
                        successCount++;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            executor.shutdown();

            if (successCount > 0) {
                System.out.println("Turn-around times (ms): " + times);
                System.out.println("Total Turn-around Time: " + totalTime + " ms");
                System.out.println("Average Turn-around Time: " + (totalTime / successCount) + " ms\n");
            } else {
                System.out.println("No successful client connections.\n");
            }
        }

        scanner.close();
    }
}
