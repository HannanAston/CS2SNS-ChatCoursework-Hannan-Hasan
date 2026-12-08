package chat.client;
import java.io.*;
import java.net.*;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

public class ChatClient {
    public static void main(String[] args) throws IOException {
        String hostName = args.length > 0 ? args[0] : "localhost";

        //Tells java which trust store to look for and specifies its password.
        System.setProperty("javax.net.ssl.trustStore", "certs/truststore.p12");
        System.setProperty("javax.net.ssl.trustStorePassword", "SNSproj123");

        int portNumber = 2223;

        SSLSocketFactory sslClientSocketFactory = (SSLSocketFactory) SSLSocketFactory.getDefault();

        //Creates a client socket and attemps connect to specified host on fixed port number 2223
        try (
            SSLSocket clientSocket = (SSLSocket) sslClientSocketFactory.createSocket(hostName, portNumber);
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in))
        ) {

            clientSocket.startHandshake(); //Attemps TLS handshake. Certificates, encryption keys and versions!
            System.out.println("Connected using " + clientSocket.getSession().getProtocol());

            ServerListener serverListener = new ServerListener(clientSocket); //Creates server litener obejct for each client that handles incomings from server.
            serverListener.start();
            String userInput;
            while ((userInput = stdIn.readLine()) != null) { //Sends any input from client to server as long as its not null.
               out.println(userInput);
            }
        } catch (UnknownHostException e) { //Cleanly catches and prints errors realted to hostnames.
            System.err.println("Don't know about host " + hostName);
            System.exit(1);
        } catch (IOException e) { //Cleanly catches and prints any other errors.
            System.err.println("Couldn't get I/O for the connection to " + hostName + " " + e.getMessage());
            System.exit(1);
        } 
    }
}