package pl.edu.agh.to.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Client {

    public static void main(String[] args) throws IOException {

        // configuration
        System.out.println("JAVA CLIENT");
        String hostName = "localhost";
        int portNumber = 12345;
        int multicastPort = 5000;
        String group = "225.4.5.6";
        String nickname = null;
        String userInput = null;

        BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("Enter your name: ");
        nickname = stdIn.readLine();

        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

        //TCP
        Socket tcpSocket = new Socket(hostName, portNumber);
        TCPConnection tcpConnection = new TCPConnection(tcpSocket);
        executor.execute(tcpConnection);

        //UDP
        DatagramSocket udpSocket = new DatagramSocket();
        UDPConnection udpConnection = new UDPConnection(udpSocket);
        executor.execute(udpConnection);
        // hello message
        udpConnection.sendMessage("hello", InetAddress.getByName(hostName), portNumber);

        //UDP multicast
        MulticastSocket multicastSocket = new MulticastSocket(multicastPort);
        MulticastListener multicastListener = new MulticastListener(group , multicastPort);
        executor.execute(multicastListener);

        // input
        while (true) {
            userInput = stdIn.readLine();

            if (userInput == null || "exit".equalsIgnoreCase(userInput)) {
                tcpConnection.closeSocket();

            } else if (userInput.equalsIgnoreCase("U")) {

                System.out.println("Enter message to send: ");
                userInput = stdIn.readLine();
                udpConnection.sendMessage(userInput, InetAddress.getByName(hostName), portNumber);

            }
            else if  (userInput.equalsIgnoreCase("M")) {
                System.out.println("Enter message to send: ");
                userInput = stdIn.readLine();
                byte[] buf = userInput.getBytes();
                DatagramPacket pack = new DatagramPacket(buf, buf.length, InetAddress.getByName(group), multicastPort);
                multicastSocket.send(pack);
            }
            else {
                tcpConnection.sendMessage(nickname, userInput);
            }
        }
    }
}

