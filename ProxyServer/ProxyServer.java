import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class ProxyServer {

    public static void main(String[] args) {
        int androidPort = 7777; // Port for Android client
        String mx7ServerIP = "192.168.1.34";
        int mx7ServerPort = 5555; // Port for Mx7 server

        try {
            ServerSocket serverSocket = new ServerSocket(androidPort);
            System.out.println("Proxy server is listening on port " + androidPort);

            while (true) {
                Socket androidSocket = serverSocket.accept();
                System.out.println("Android client connected");

                // Connect to the Mx7 server
                Socket mx7Socket = new Socket(mx7ServerIP, mx7ServerPort);
                System.out.println("Connected to Mx7 server");

                // Start threads to handle bidirectional communication
                Thread androidToMx7Thread = new Thread(() -> handleAndroidToMx7(androidSocket, mx7Socket));
                Thread mx7ToAndroidThread = new Thread(() -> handleMx7ToAndroid(androidSocket, mx7Socket));

                androidToMx7Thread.start();
                mx7ToAndroidThread.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleAndroidToMx7(Socket androidSocket, Socket mx7Socket) {
        try {
            InputStream androidInput = androidSocket.getInputStream();
            OutputStream mx7Output = mx7Socket.getOutputStream();

            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = androidInput.read(buffer)) != -1) {
                mx7Output.write(buffer, 0, bytesRead);
            }

            androidSocket.close();
            mx7Socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleMx7ToAndroid(Socket androidSocket, Socket mx7Socket) {
        try {
            InputStream mx7Input = mx7Socket.getInputStream();
            OutputStream androidOutput = androidSocket.getOutputStream();

            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = mx7Input.read(buffer)) != -1) {
                androidOutput.write(buffer, 0, bytesRead);
            }

            androidSocket.close();
            mx7Socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
