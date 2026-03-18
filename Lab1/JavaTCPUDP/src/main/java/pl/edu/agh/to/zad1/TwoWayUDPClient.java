package pl.edu.agh.to.zad1;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Arrays;

public class TwoWayUDPClient {

    public static void main(String args[]) throws Exception
    {
        System.out.println("JAVA UDP CLIENT");
        DatagramSocket socket = null;
        int portNumber = 9008;

        try{
            socket = new DatagramSocket();
            byte[] receiveBuffer = new byte[1024];

            try {
                InetAddress address = InetAddress.getByName("localhost");
                byte[] sendBuffer = "Ping Java Udp".getBytes();

                DatagramPacket sendPacket = new DatagramPacket(sendBuffer, sendBuffer.length, address, portNumber);
                socket.send(sendPacket);
            }
            catch(Exception e){
                e.printStackTrace();
            }

            while(true) {
                Arrays.fill(receiveBuffer, (byte)0);
                DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                socket.receive(receivePacket);
                String msg = new String(receivePacket.getData(),receivePacket.getOffset(),receivePacket.getLength());
                System.out.println("received msg: " + msg);

                try {
                    byte[] sendBuffer = "Ping".getBytes();

                    DatagramPacket sendPacket = new DatagramPacket(sendBuffer, sendBuffer.length, receivePacket.getAddress(), receivePacket.getPort());
                    socket.send(sendPacket);
                }
                catch(Exception e){
                    e.printStackTrace();
                }
            }
        }
        catch(Exception e){
            e.printStackTrace();
        }
        finally {
            if (socket != null) {
                socket.close();
            }
        }
    }
}
