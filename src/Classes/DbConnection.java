package Classes;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DbConnection {

    private Connection conn;
    private PreparedStatement prepState;
    private ResultSet rSet;

    public DbConnection(String dbloc) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            conn = DriverManager.getConnection(
                    "jdbc:mysql://127.0.0.1:3306/sportsdb",
                    "root",
                    "rahulkailu10");

            System.out.println("Connection Established.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public ResultSet runSelect(String sql) {
        try {
            prepState = conn.prepareStatement(sql);
            rSet = prepState.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rSet;
    }

    public void runDML(String sql) {
        try {
            prepState = conn.prepareStatement(sql);
            prepState.executeUpdate();
            System.out.println("Record Updated Successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}