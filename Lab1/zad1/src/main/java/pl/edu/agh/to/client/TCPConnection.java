package pl.edu.agh.to.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;


public class TCPConnection implements Runnable {

    private final Socket tcpSocket;
    private final PrintWriter out;
    private final BufferedReader in;

    public TCPConnection(Socket tcpSocket) throws IOException {
        this.tcpSocket = tcpSocket;
        this.out = new PrintWriter(tcpSocket.getOutputStream(), true);
        this.in = new BufferedReader(new InputStreamReader(tcpSocket.getInputStream()));
    }

    @Override
    public void run(){

        try {
            String msg;
            while ((msg = in.readLine()) != null) {
                System.out.println(msg);
            }
        } catch (IOException e) {
            System.out.println(e);
        }

        System.out.println("Connected. Type 'exit' to quit.");
    }

    public void closeSocket(){
        try {
            tcpSocket.close();
        } catch (IOException ex) {}
    }

    public void sendMessage(String nickname, String message){
        if (message.isEmpty()) return;
        out.println(nickname + ": " + message);
    }

}
