import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable
{
    private Socket clientSocket ;
    private Protocolable p;
    public ClientHandler (Socket socket, Protocolable p)
    {
        this.clientSocket = socket;
        this.p = p;
    }

    @Override
    public void run()
    {
        try (PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream())))
        {
            String inputLine;
            String outputLine = p.processInput(null); //protocol is starting
            if (outputLine != null)
            {
                out.println(outputLine);
            }
            while ((inputLine = in.readLine()) != null)
            {
                outputLine = p.processInput(inputLine);
                out.println(outputLine);
                if(outputLine.equals("Bye.") || outputLine.equals("Registration complete") ||
                        outputLine.equals("User's info is up to date. Bye!"))
                {
                    break;
                }
            }
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }
}
