package pl.edu.agh.to;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class JavaUdpServer {

    public static void main(String args[])
    {
        System.out.println("JAVA UDP SERVER");
        DatagramSocket socket = null;
        int portNumber = 9008;

        try{
            socket = new DatagramSocket(portNumber);
            byte[] receiveBuffer = new byte[1024];

            while(true) {
                Arrays.fill(receiveBuffer, (byte)0);

                DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                socket.receive(receivePacket);


                int nb = ByteBuffer.wrap(receiveBuffer).order(ByteOrder.LITTLE_ENDIAN).getInt();
//                receiveBuffer = ByteBuffer.allocate(4).putInt(nb).array();
//                String msg = new String(receivePacket.getData(),receivePacket.getOffset(),receivePacket.getLength());
//                System.out.println("received msg: " + msg);
                System.out.println("received" + nb);
                Thread.sleep(1000);

                try {
                    byte[] sendBuffer = ByteBuffer.allocate(4).putInt(nb+1).array();;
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
