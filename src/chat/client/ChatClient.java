package chat.client;
import java.io.*;
import java.net.*;


public class ChatClient {
    public static void main(String[] args) throws IOException {
        String hostName = args.length > 0 ? args[0] : "localhost";

        int portNumber = 2223;


        try (
            Socket clientSocket = new Socket(hostName, portNumber);
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in))
        ) {

            System.out.println("Connected to " + hostName + " Without any ecryption (TLS)");

            ServerListener serverListener = new ServerListener(clientSocket);
            serverListener.start();
            String userInput;
            while ((userInput = stdIn.readLine()) != null) {
               out.println(userInput);
            }
        } catch (UnknownHostException e) {
            System.err.println("Don't know about host " + hostName);
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Couldn't get I/O for the connection to " + hostName + " " + e.getMessage());
            System.exit(1);
        } 
    }
}