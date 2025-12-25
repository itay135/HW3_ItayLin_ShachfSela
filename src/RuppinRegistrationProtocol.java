import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class RuppinRegistrationProtocol implements Protocolable
{
    // registration states
    private static final int waiting = 0;
    private static final int ASK_name = 1;
    private static final int ASK_pass = 2;
    private static final int ASK_type = 3;
    private static final int ASK_years = 4;
    //login states
    private static final int login_name = 10;
    private static final int login_pass = 11;
    private static final int ASK_update = 12;
    // update states
    private static final int update_name = 20;
    private static final int update_pass = 21;
    private static final int update_years = 22;


    private static final int finished = 99;

    private int status = 0;

    private String tempName;
    private String tempPass;
    private String tempType;

    private Client connectedClient = null;
    private ArrayList<Client> clients;
    public RuppinRegistrationProtocol(ArrayList<Client> clients)
    {
        this.clients = clients;
    }

    @Override
    public String processInput(String msg)
    {
        String output = null;
        if(status == waiting)
        {
            output = "Do you want to register(yes/no)";
            status = -1;
            return output;
        }
        switch(status)
        {
            case -1:
                if (msg.equalsIgnoreCase("yes"))
                {
                    output = "Enter a username for registration";
                    status = ASK_name;
                }
                else if (msg.equalsIgnoreCase("no"))
                {
                    output = "Please enter your username to log in";
                    status = login_name;
                }
                else
                {
                    output = "Invalid input , please try again";
                }
                break;
            // registration
            case ASK_name:
            {
                if(IsTaken(msg))
                {
                    output = "Username is already taken. Please try again";
                }
                else
                {
                    this.tempName = msg;
                    output = "Username confirmed. Enter your password for registration";
                    status = ASK_pass;
                }
                break;
            }

            case ASK_pass:
            {
                if (Client.checkPassword(msg))
                {
                    this.tempPass = msg;
                    output = "Password confirmed. Please enter your academic status(student / teacher / other)";
                    status = ASK_type;
                }
                else
                {
                    output = "Weak password. Please try again";
                }
                break;
            }
            case ASK_type:
            {
                if (IsValidType(msg))
                {
                    this.tempType = msg;
                    output = "How many years have you been in Ruppin?";
                    status = ASK_years;
                }
                else
                {
                    output = "Invalid input , please try again";
                }
                break;
            }
            case ASK_years:
            {
                try
                {
                    int years =  Integer.parseInt(msg);
                    if (years<0) throw new NumberFormatException();

                    Client newClient = new Client(tempName , tempPass , tempType , years);
                    synchronized (clients)
                    {
                        if (IsTaken(newClient.getUserName())) //checking if username still available
                        {
                            output = "Your username has been taken. Please try again";
                            status = waiting;
                        }
                        else
                        {
                            clients.add(newClient);
                            saveBackupSnapshot();
                            output = "Registration complete";
                            status = finished;
                        }
                    }

                }
                catch (NumberFormatException e)
                {
                    output = "Invalid input , please try again";
                }
                break;
            }
            //Login
            case login_name:
            {
                Client found = findClient(msg);
                if (found != null)
                {
                    this.connectedClient = found;
                    output = "User found. please enter your password";
                    status = login_pass;
                }
                else
                {
                    if(msg.equalsIgnoreCase("exit"))
                    {
                        output = "Bye.";
                        status = finished;
                    }
                    else
                    {
                        output = "User not  found. Please try again or exit";
                    }
                }
                break;
            }
            case login_pass:
            {
                if(connectedClient.getPassword().equals(msg))
                {
                    output = "Welcome back" + connectedClient.getUserName() + "." + "Last time you defined yourself as " +
                    connectedClient.getAcademicStatus() + " for "  + connectedClient.getYears() + " years." +
                            ".Do you want to update your details?(yes/no)";
                    status = ASK_update;
                }
                else
                {
                    output = "Wrong PassWord. Please try again";
                }
                break;
            }
            case ASK_update:
            {
                if (msg.equalsIgnoreCase("yes"))
                {
                    output ="please enter a new username or type 'no' to keep current; ";
                    status = update_name;
                }
                else
                {
                    output = "Bye.";
                    status = finished;
                }
                break;
            }
            case update_name:
            {
                if(msg.equalsIgnoreCase("no"))
                {
                    output = "username unchanged. Enter a new password or type 'no' to keep current;";
                    status = update_pass;
                }
                else if (IsTaken(msg) && !connectedClient.getUserName().equals(msg))
                    {
                        output = "Username is already taken. Please try again";
                    }
                else
                {
                    synchronized (clients)
                    {
                        connectedClient.setUserName(msg);
                    }
                    output = "Username confirmed. Enter new password or type 'no' to keep current";
                    status = update_pass;
                }
                break;
            }
            case update_pass:
            {
                if (msg.equalsIgnoreCase("no"))
                {
                    output = "Password unchanged. Enter a new year or type 'no' to keep current";
                    status = update_years;
                }
                else if(Client.checkPassword(msg))
                {
                    synchronized (clients)
                    {
                        connectedClient.setPassword(msg);
                    }
                    output = "Password confirmed.Enter a new year or type 'no' to keep current";
                    status = update_years;
                }
                else
                {
                    output = "Weak Password. Please try again";
                }
                break;
            }
            case update_years:
            {
                if (msg.equalsIgnoreCase("no"))
                {
                    output = "User's info is up to date. Bye!";
                    status = finished;
                }
                else
                {
                    try
                    {
                        int years =  Integer.parseInt(msg);
                        if (years<0) throw new NumberFormatException();
                        synchronized (clients)
                        {
                            connectedClient.setYears(years);
                        }
                        output = "User's info is up to date. Bye!";
                        status = finished;
                    }
                    catch (NumberFormatException e)
                    {
                       output = "Invalid input. Please try again";
                    }
                }
                break;
            }
        }

        return output;
    }
    private void saveBackupSnapshot() {
        if (!clients.isEmpty() && clients.size() % 3 == 0) {

            String timeStamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
            String fileName = "backup_" + timeStamp + ".csv";

            try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
                writer.println("Username,Password,Status,Years");

                for (Client c : clients) {
                    String line = c.getUserName() + "," +
                            c.getPassword() + "," +
                            c.getAcademicStatus() + "," +
                            c.getYears();
                    writer.println(line);
                }
                System.out.println("System Backup: Successfully created " + fileName);

            } catch (IOException e) {
                System.err.println("System Backup Failed: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private Client findClient(String username)
    {
        synchronized (clients)
        {
            for (Client client : this.clients)
            {
                if (client.getUserName().equals(username))
                {
                    return client;
                }
            }
            return null;
        }

    }
    private boolean IsTaken(String username)
    {
        return (findClient(username) != null);
    }
    private boolean IsValidType(String type)
    {
        return (type.equalsIgnoreCase("student") || type.equalsIgnoreCase("teacher") || type.equalsIgnoreCase("other"));
    }
}
