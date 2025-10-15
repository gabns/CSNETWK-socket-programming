import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    private static final String SERVER_NAME = "CSNETWK Server";
    private static final int SERVERNUM = (int)(Math.random()*100)+1;//generate random num from 1 to 100
    private static final int PORTNUM = 65432;
    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = null;
        try{
            serverSocket = new ServerSocket(PORTNUM);
            System.out.println("Server started. Listening on port " + PORTNUM);
            while(true){
                System.out.println("Waiting for connection");
                Socket clientSocket = serverSocket.accept();
                System.out.println("Connected to : " + clientSocket.getInetAddress());
                try{
                    //create streams
                    DataInputStream in = new DataInputStream(clientSocket.getInputStream());
                    DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream());

                    //recieve message with format [namelength][name][int]
                    int nameLength = in.readInt();//get name length
                    byte[] name = new byte[nameLength];//get name bytes
                    in.readFully(name);//read name bytes
                    String client =  new String(name, "UTF-8");//get client name
                    int clientNum = in.readInt();//get client num

                    if(clientNum < 1 || clientNum > 100){//check if input is within bounds first
                        System.out.println("Client number out of bounds");
                        System.out.println("Shutting server down");
                        clientSocket.close();
                        break;
                    }

                    //display required information
                    System.out.println(client + ": " + clientNum);
                    System.out.println(SERVER_NAME + ": " + SERVERNUM);
                    System.out.println("Sum: " + (clientNum + SERVERNUM));

                    //send response
                    byte[] serverNameBytes = SERVER_NAME.getBytes("UTF-8");//get name bytes
                    out.writeInt(serverNameBytes.length);//write the length to bytes
                    out.write(serverNameBytes);//write the name itself into bytes
                    out.writeInt(SERVERNUM);//write the server nmber into bytes
                    out.flush();

                }catch(Exception e){
                    System.out.println("ERROR: " + e.getMessage());
                }finally{
                    clientSocket.close();
                }
            }
        }catch (IOException e){
            System.out.println("ERROR: " + e.getMessage());
        }finally{
            if(serverSocket != null && !serverSocket.isClosed()){
                try{
                    serverSocket.close();
                    System.out.println("Server socket closed");
                }catch (IOException e){
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
        }
    }
}
