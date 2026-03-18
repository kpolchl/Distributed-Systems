package pl.edu.agh.to.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.*;

public class Server {

    public static void main(String[] args) throws IOException, InterruptedException {

        int PORT = 12345;

        List<TCPConnection> tcpConnections = new CopyOnWriteArrayList<>();

        ServerSocket serverSocket = new ServerSocket(PORT);

        System.out.println("JAVA SERVER");
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        // UDP
        DatagramSocket udpSocket = new DatagramSocket(PORT);
        UDPConnection udpConnection = new UDPConnection(udpSocket);
        executor.execute(udpConnection);


        try {
            while (true) {

                // TCP
                Socket tcpClient = serverSocket.accept();

                TCPConnection connection = new TCPConnection(tcpClient, tcpConnections);
                tcpConnections.add(connection);
                executor.execute(connection);

            }
        } finally {
            executor.shutdown();
            serverSocket.close();
        }
    }
}
