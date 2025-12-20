import java.net.*;
import java.io.*;
public class Client
{
    private String  userName;
    private String  password;
    private String AcademicStatus;
    private int Years;

    public String  getUserName() {
        return userName;
    }
    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getAcademicStatus() {
        return AcademicStatus;
    }
    public void setAcademicStatus(String AcademicStatus) {
        this.AcademicStatus = AcademicStatus;
    }
    public int getYears() {
        return Years;
    }
    public void setYears(int Years) {
        this.Years = Years;
    }
    public Client(String userName, String password, String AcademicStatus, int Years) {
        setUserName(userName);
        setPassword(password);
        setAcademicStatus(AcademicStatus);
        setYears(Years);
    }
    public static boolean checkPassword(String password){
        if (password == null || password.length()<9){
            return false;
        }

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;

        for (char c: password.toCharArray()){
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }
        return hasUpper && hasLower && hasDigit;
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (o == null || this.getClass() != o.getClass()) return false;
        Client client = (Client) o;
        return this.userName.equals(client.userName);
    }


}
