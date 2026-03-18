package pl.edu.agh.to.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

public class TCPConnection implements Runnable {

    private final Socket clientSocket;
    private List<TCPConnection> connections;
    private final PrintWriter out;
    private final BufferedReader in;

    public TCPConnection(Socket clientSocket, List<TCPConnection> connections) throws IOException {
        this.clientSocket = clientSocket;
        this.connections = connections;
        this.out = new PrintWriter(clientSocket.getOutputStream(), true);
        this.in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
    }

    @Override
    public void run() {
        try {
            while (true) {

                String msg = in.readLine();
                System.out.println(msg);

                if (msg.equals("exit")) {
                    out.println("Closing connection");
                    clientSocket.close();
                    break;
                } else {
                    this.sendToAll(msg);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (clientSocket != null) {
                try {
                    connections.remove(this);

                    clientSocket.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    private void sendToAll(String msg) {
        for (TCPConnection connection : connections) {
            if (this != connection) {
                connection.sendMessage(msg);
            }
        }
    }

    private void sendMessage(String msg) {
        if (out != null) {
            out.println(msg);
        }
    }

}
