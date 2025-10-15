
import java.io.*;
import java.net.*;
import java.nio.channels.ScatteringByteChannel;
import java.util.Scanner;

public class Client {
    private static final String CLIENT_NAME = "CSNETWK Client";
    private static final String HOST = "localhost";
    private static final int PORT = 65432;

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        int clientnum = 0;

        while(true) {
            try{
                System.out.print("Enter an integer between 1 and 100: ");
                clientnum = scanner.nextInt();
                if(clientnum < 1 || clientnum > 100) {
                    System.out.println("Please enter a number between 1 and 100");
                    continue;
                }
                break;
            } catch(Exception e) {
                System.out.println("Invalid input(non-integer)");
                scanner.nextLine();//clear buffer
            }
        }
        Socket socket = null;//clear socket(ensure new socket creation)

        try {//create socket and connect
            socket = new Socket(HOST, PORT);
            System.out.println("Connected to " + HOST + ":" + PORT);

            //create input and output streams
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            //send message with format: [name_length][name][integer]
            byte[] clientNameBytes = CLIENT_NAME.getBytes("UTF-8");
            out.writeInt(clientNameBytes.length);
            out.write(clientNameBytes);
            out.writeInt(clientnum);
            out.flush();

            System.out.println("SENT: " + CLIENT_NAME + ", " + clientnum);

            //recieve response
            int nameLength = in.readInt();
            byte[] nameBytes = new byte[nameLength];
            in.readFully(nameBytes);
            String serverName = new String(nameBytes, "UTF-8");
            int servernum = in.readInt();

            //Display response
            System.out.println("----RESPONSE----");
            System.out.println("CLIENT: " + Client.CLIENT_NAME + " SERVER: " + serverName);
            System.out.println("CLIENT NUM: " + clientnum + " SERVER NUM: " + servernum);
            System.out.println("SUM: " + (clientnum + servernum));
        } catch(ConnectException e) {
            System.out.println("ERROR: Connection not established(Server may not be running)");
        }catch(IOException e) {
            System.out.println("ERROR: Client error" + e.getMessage());
        }finally {
            if(socket != null &&  !socket.isClosed()) {
                try {
                    socket.close();
                    System.out.println("Client Socket closed");
                }catch(IOException e){
                    System.out.println("ERROR: closing socket" + e.getMessage());
                }
            }
            scanner.close();
        }
    }
}
