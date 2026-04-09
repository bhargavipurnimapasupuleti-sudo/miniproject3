import java.sql.*;

public class TestDB {
    public static void main(String[] args) {
        try {
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/atm_db",
                "root",
                "Saigoutham@122177"
            );

            System.out.println("Connected Successfully ✅");

        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}