package pl.edu.agh.to.server;

import java.net.*;
import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

public class UDPConnection implements Runnable {

    private final DatagramSocket udpSocket;
    private final Set<SocketAddress> activeClients = new CopyOnWriteArraySet<>();

    public UDPConnection(DatagramSocket udpSocket) {
        this.udpSocket = udpSocket;
    }

    @Override
    public void run() {
        try {
            byte[] receiveBuffer = new byte[1024];

            while (true) {

                // receive
                Arrays.fill(receiveBuffer, (byte) 0);
                DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                udpSocket.receive(receivePacket);

                activeClients.add(new InetSocketAddress(receivePacket.getAddress(), receivePacket.getPort()));

                // send message
                String msg = new String(receivePacket.getData(), receivePacket.getOffset(), receivePacket.getLength());
                if (msg.equals("hello") || msg.isEmpty()) {
                    continue;
                }
                sendToAll(msg, receivePacket.getAddress(), receivePacket.getPort());
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (udpSocket != null) {
                udpSocket.close();
            }
        }
    }

    private void sendToAll(String msg, InetAddress address, int port) {
        for (SocketAddress socketAddress : activeClients) {
            if (!socketAddress.equals(new InetSocketAddress(address, port))) {

                InetSocketAddress inetSocketAddress = (InetSocketAddress) socketAddress;

                sendMessage(msg, inetSocketAddress.getAddress(), inetSocketAddress.getPort());
            }
        }
    }

    private void sendMessage(String msg, InetAddress address, int port) {
        try {
            byte[] sendBuffer = msg.getBytes();

            DatagramPacket sendPacket = new DatagramPacket(sendBuffer, sendBuffer.length, address, port);
            udpSocket.send(sendPacket);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
