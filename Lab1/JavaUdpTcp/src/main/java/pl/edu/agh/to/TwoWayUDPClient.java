package pl.edu.agh.to;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Arrays;

import static java.lang.Thread.sleep;

public class TwoWayUDPClient {

    public static void main(String args[]) throws Exception
    {
        System.out.println("JAVA UDP CLIENT");
        DatagramSocket socket = null;
        int clientPortNumber = 9008;
        int serverPortNumber = 9009;

        try{
            socket = new DatagramSocket(clientPortNumber);
            byte[] receiveBuffer = new byte[1024];

            try {
                InetAddress address = InetAddress.getByName("localhost");
                byte[] sendBuffer = "Ping Client Java Udp".getBytes();

                DatagramPacket sendPacket = new DatagramPacket(sendBuffer, sendBuffer.length, address, serverPortNumber);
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
                sleep(1000);

                try {
                    byte[] sendBuffer = "Ping Server Java Udp".getBytes();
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
