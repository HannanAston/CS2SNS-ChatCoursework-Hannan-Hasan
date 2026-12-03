package chat.client;
import java.io.*;
import java.net.*;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

public class ChatClient {
    public static void main(String[] args) throws IOException {
        String hostName = "localhost";

        System.setProperty("javax.net.ssl.trustStore", "certs/truststore.p12");
        System.setProperty("javax.net.ssl.trustStorePassword", "SNSproj123");

        int portNumber = 2223;

        SSLSocketFactory SSLClientSocketFactory = (SSLSocketFactory) SSLSocketFactory.getDefault();

        try (
            SSLSocket clientSocket = (SSLSocket) SSLClientSocketFactory.createSocket(hostName, portNumber);
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in))
        ) {

            clientSocket.startHandshake();
            System.out.println("Connected using " + clientSocket.getSession().getProtocol());

            ServerListener serverListener = new ServerListener(clientSocket);
            serverListener.start();
            String userInput;
            while ((userInput = stdIn.readLine()) != null) {
               out.println(userInput);
               if (userInput.equals("QUIT")) {
                   break;
                   }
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