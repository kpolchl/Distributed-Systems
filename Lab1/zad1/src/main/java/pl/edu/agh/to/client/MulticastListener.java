package pl.edu.agh.to.client;

import java.io.IOException;
import java.net.*;

public class MulticastListener implements Runnable {

    private final String group;
    private final int port;

    public MulticastListener(String group, int port) {
        this.group = group;
        this.port = port;
    }

    @Override
    public void run() {
        try (MulticastSocket socket = new MulticastSocket(port)) {
            InetAddress groupAddress = InetAddress.getByName(group);
            NetworkInterface networkInterface = NetworkInterface.getByInetAddress(InetAddress.getLocalHost());
            InetSocketAddress socketAddress = new InetSocketAddress(groupAddress, port);

            socket.joinGroup(socketAddress, networkInterface);

            byte[] buf = new byte[1024];

            while (!Thread.currentThread().isInterrupted()) {
                DatagramPacket pack = new DatagramPacket(buf, buf.length);
                socket.receive(pack);
                System.out.write(pack.getData(), 0, pack.getLength());
            }

            socket.leaveGroup(socketAddress, networkInterface);
        } catch (IOException e) {
            System.err.println("MulticastListener error: " + e.getMessage());
        }
    }
}