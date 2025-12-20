
import java.net.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class KnockKnockServer
{
    private static ArrayList<Client> clientState = new ArrayList<Client>();

    public static void main(String[] args) throws IOException
    {
        try (ServerSocket serverSocket4 = new ServerSocket(4444);
        ServerSocket serverSocket5 = new ServerSocket(4445))
        {
            //port 4445
            Thread registrationThread = new Thread(new Runnable() {
                @Override
                public void run()
                {
                    System.out.println("Server is listening on port 4445...");
                    while(true)
                    {
                        try
                        {
                            Socket clientSocket = serverSocket5.accept();
                            Protocolable protocol = new RuppinRegistrationProtocol(clientState);
                            ClientHandler handler = new ClientHandler(clientSocket , protocol);
                            new Thread(handler).start();
                        }
                        catch (IOException e)
                        {
                            e.printStackTrace();
                        }

                    }
                }
            });
            registrationThread.start();
            System.out.println("Server is listening on port 4444...");
            //port 4444
            while(true)
            {
                try {
                    Socket clientSocket = serverSocket4.accept();
                    Protocolable protocol = new KnockKnockProtocol();
                    ClientHandler handler = new ClientHandler(clientSocket, protocol);
                    Thread t = new Thread(handler);
                    t.start();
                } catch (IOException e) {
                    System.err.println("Accept failed.");
                }
            }
        }
        catch (IOException e) {
            System.err.println("Could not listen on ports");
            System.exit(1);
        }
    }
}