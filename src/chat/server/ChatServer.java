package chat.server;
import java.net.*;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

import java.io.*;

public class ChatServer {
    public static void main(String[] args) throws IOException {

        //Tells java which certificate to use and its password
        System.setProperty("javax.net.ssl.keyStore", "certs/server.p12");
        System.setProperty("javax.net.ssl.keyStorePassword", "SNSproj123");

        SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

        int portNumber = 2223;
        
        //Creates a server socket which listens in a loop on port 2223, and hands off each connection to the client handler!
        try (
            SSLServerSocket serverSocket = (SSLServerSocket) factory.createServerSocket(portNumber);
        ) {
            ClientRegistry clientRegistry = new ClientRegistry();
            Users users = new Users("Storage/users.txt"); //Creates one users object and hands the same one to every client.
            System.out.println("Server started on port " + portNumber);
            while (true) {
                Socket clientSocket = serverSocket.accept(); 
                new ClientHandler(clientSocket, clientRegistry, users).start();   
            }

        } catch (IOException e) { //Catches any errors specifically due to input, out streams and prints it cleanly.
            System.out.println("Exception caught when trying to listen on port " + portNumber + " or listening for a connection");
            System.out.println(e.getMessage());
        }
    }
}
