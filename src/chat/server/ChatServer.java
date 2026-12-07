package chat.server;
import java.net.*;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

import java.io.*;

public class ChatServer {
    public static void main(String[] args) throws IOException {

        System.setProperty("javax.net.ssl.keyStore", "certs/server.p12");
        System.setProperty("javax.net.ssl.keyStorePassword", "SNSproj123");

        SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

        int portNumber = 2223;
        
        try (
            SSLServerSocket serverSocket = (SSLServerSocket) factory.createServerSocket(portNumber);
        ) {
            ClientRegistry clientRegistry = new ClientRegistry();
            Users users = new Users("Storage/users.txt");
            System.out.println("Server started on port " + portNumber);
            while (true) {
                Socket clientSocket = serverSocket.accept(); 
                new ClientHandler(clientSocket, clientRegistry, users).start();   
            }

        } catch (IOException e) {
            System.out.println("Exception caught when trying to listen on port " + portNumber + " or listening for a connection");
            System.out.println(e.getMessage());
        }
    }
}
