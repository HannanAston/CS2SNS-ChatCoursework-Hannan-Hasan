package chat.server;
import java.net.*;

import java.io.*;

public class ChatServer {
    public static void main(String[] args) throws IOException {

        int portNumber = 2223;
        
        try (
            ServerSocket serverSocket = new ServerSocket(portNumber);
        ) {
            ClientRegistry clientRegistry = new ClientRegistry();
            System.out.println("Server started on port " + portNumber);
            while (true) {
                Socket clientSocket = serverSocket.accept(); 
                new ClientHandler(clientSocket, clientRegistry).start();   
            }

        } catch (IOException e) {
            System.out.println("Exception caught when trying to listen on port " + portNumber + " or listening for a connection");
            System.out.println(e.getMessage());
        }
    }
}
