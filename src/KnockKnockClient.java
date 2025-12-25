
import java.io.*;
import java.net.*;

public class KnockKnockClient {
	public static void main(String[] args) throws IOException {

		Socket kkSocket = null;
		PrintWriter out = null;
		BufferedReader in = null;
		BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));
		int port = 4444;
		while (true)
		{
			try
			{
				System.out.println("Enter port number(4444 for jokes or 4445 for registration)");
				port = Integer.parseInt(stdIn.readLine());
				if (port!=4444 && port!=4445) throw new NumberFormatException();
				break;
			}
			catch (NumberFormatException e)
			{
				System.err.println("Port number must be 4444 or 4445.Please try again");
			}
		}
		try
		{

			kkSocket = new Socket("127.0.0.1", port);
			out = new PrintWriter(kkSocket.getOutputStream(), true);
			in = new BufferedReader(new InputStreamReader(kkSocket.getInputStream()));
		} catch (UnknownHostException e) {
			System.err.println("Don't know about host: your host.");
			System.exit(1);
		} catch (IOException e) {
			System.err.println("Couldn't get I/O for the connection to: your host.");
			System.exit(1);
		} catch (NumberFormatException e) {

			System.exit(1);
		}


		String fromServer;
		String fromUser;

		while ((fromServer = in.readLine()) != null) {
			System.out.println("Server: " + fromServer);
			if (fromServer.equals("Bye.") || fromServer.equals("Registration complete") ||
					fromServer.equals("User's info is up to date. Bye!"))
			{
				break;
			}

			fromUser = stdIn.readLine();
			if (fromUser != null) {
				System.out.println("Client: " + fromUser);
				out.println(fromUser);
			}
		}

		out.close();
		in.close();
		stdIn.close();
		kkSocket.close();
	}
}
