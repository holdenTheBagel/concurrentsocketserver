import java.io.*;
import java.net.*;
import java.util.*;

public class Server {
    private static final List<String> currentUsers = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws IOException {
        try
        (Scanner scanner = new Scanner(System.in)) 
        {
            System.out.println("Enter port to listen on:");
            int port = scanner.nextInt();
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Server listening on port " + port);
           
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                
                new Thread(() -> clientHandler(clientSocket)).start();
                
            }
        } catch (IOException e) {
            System.err.println("Error starting server: " + e.getMessage());
        } 
        
    }

    private static void clientHandler(Socket clientSocket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            
            String command = in.readLine();
            String clientAddress = clientSocket.getInetAddress().getHostAddress();
            currentUsers.add(clientAddress);
            ProcessBuilder processBuilder;

            if (command.equals("5")) {
                synchronized (currentUsers) {
                    String response = "Current Users: " + String.join(",", currentUsers);
                    out.println(response);
                }
                
            } else {
                processBuilder = new ProcessBuilder("java", "ServerHandler", command);            
                Process process = processBuilder.start();
                BufferedReader processOutput = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line;
                while ((line = processOutput.readLine()) != null) {
                    out.println(line);
                }
                process.waitFor();
            }
          
            currentUsers.remove(clientAddress);
            clientSocket.close();
            
        } catch (IOException | InterruptedException e) {
            System.err.println("Client error: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing client socket: " + e.getMessage());
            }
        }
    }

    
}
