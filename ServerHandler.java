import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class ServerHandler {

    public static void main(String[] args) throws IOException {
        LocalDateTime start = LocalDateTime.now();
        
        String command = args[0];
        String response;
            
            switch (command) {
                        case "1": 
                            LocalDateTime now = LocalDateTime.now();
                            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                            response = now.format(formatter);
                            break;
                        case "2":
                            LocalDateTime current = LocalDateTime.now();
                            Duration duration = Duration.between(start, current);
                            long hours = duration.toHours();
                            long minutes = duration.toMinutesPart();
                            long seconds = duration.toSecondsPart();
                            response = String.format("Server uptime: %d hours, %d minutes, %d seconds", hours, minutes, seconds);
                            break;
                        case "3":
                            Runtime runtime = Runtime.getRuntime();
                            long freeMemory = runtime.freeMemory();
                            long totalMemory = runtime.totalMemory();
                            long usedMemory = totalMemory - freeMemory;
                            response = String.format("Memory Used: %d MB out of %d MB total", usedMemory / (1024 * 1024), totalMemory / (1024 * 1024));
                            break;
                        case "4":
                            response = executeShellCommand("netstat -a");
                            break;
                        
                        case "6":
                            response = executeShellCommand("ps aux");
                            break;
                        default: response = "Invalid command.";
                    }
           System.out.println(response);  

    }

    private static String executeShellCommand(String command) {
        StringBuilder output = new StringBuilder();
        try {
            ProcessBuilder processBuilder = new ProcessBuilder("/bin/sh", "-c", command);
            Process process = processBuilder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
            process.waitFor();
        } catch (IOException | InterruptedException e) {
            output.append("Error executing command: ").append(e.getMessage());
        }
        return output.toString();
    }
    
}
