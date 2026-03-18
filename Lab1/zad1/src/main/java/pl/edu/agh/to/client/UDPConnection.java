package pl.edu.agh.to.client;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Arrays;


public class UDPConnection implements Runnable {

    private final DatagramSocket udpSocket;

    public UDPConnection(DatagramSocket udpSocket) {
        this.udpSocket = udpSocket;
    }

    @Override
    public void run() {
        try{
            byte[] receiveBuffer = new byte[1024];
            while (true) {
                Arrays.fill(receiveBuffer, (byte) 0);
                DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                udpSocket.receive(receivePacket);

                String msg = new String(receivePacket.getData(), receivePacket.getOffset(), receivePacket.getLength());
                System.out.println(msg);
            }

        }
        catch(Exception e){
            e.printStackTrace();
        }
        finally {
            if (udpSocket != null) {
                udpSocket.close();
            }
        }
    }

    public void sendMessage(String msg, InetAddress address, int port) {
        try {
            byte[] sendBuffer = msg.getBytes();

            DatagramPacket sendPacket = new DatagramPacket(sendBuffer, sendBuffer.length, address, port);
            udpSocket.send(sendPacket);
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
}
