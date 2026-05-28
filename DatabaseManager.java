import java.sql.*;

public class DatabaseManager {
    private String url = "jdbc:mysql://localhost:3306/bsms";
    private String dbUser = "root";
    private String dbPassword = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); 
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, dbUser, dbPassword);
    }

    // method to check if admin credentials are valid
    public boolean authenticateAdmin(String username, String password) {
        String query = "SELECT * FROM user WHERE username = ? AND password = ?";

        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, username);
            pst.setString(2, password);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // method to insert a new streetlight report
    public boolean addReport(String streetlight_id, String location, String reportedBy, String problem) {
        String query = "INSERT INTO reports (streetlight_id, location, reportedBy, problem, status) VALUES (?, ?, ?, ?, 'Pending')";
        
        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, streetlight_id);
            pst.setString(2, location);
            pst.setString(3, reportedBy);
            pst.setString(4, problem);
            pst.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // method to fetch and display all streetlight reports
    public void viewReports() {
        String query = "SELECT * FROM reports ORDER BY dateReported DESC";

        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {
            printReportHeader();
            while (rs.next()) {
             StreetlighReport rpt = StreetlighReport.fromResultSet(rs);
                printReportRow(rpt);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // method to search reports by typing streetlights id
    public void searchReport(String keyword) {
        String query = "SELECT * FROM reports WHERE streetlight_id LIKE ?";

        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, "%" + keyword + "%");
            try (ResultSet rs = pst.executeQuery()) {
                printReportHeader();
                while (rs.next()) {
                    StreetlighReport rpt = StreetlighReport.fromResultSet(rs);
                    printReportRow(rpt);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // method to update the maintenance status of a report
    public boolean updateStatus(String streetlight_id, String status) {
        String query = "UPDATE reports SET status = ? WHERE streetlight_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, status);
            pst.setString(2, streetlight_id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    // method to fetch reports for the reports summary
    public void generateReport() {
        String query = "SELECT status, COUNT(*) AS total FROM reports GROUP BY status";

        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {
            System.out.println("\n===--- MAINTENANCE REPORT SUMMARY ---===");
            System.out.println("=".repeat(40));
            System.out.printf("%-20s %-10s%n", "Status", "Total");
            System.out.println("=".repeat(40));
            while (rs.next()) {
                System.out.printf("%-20s %-10d%n",
                        rs.getString("status"),
                        rs.getInt("total"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // Method for deleting a report by streetlight ID
    public void deleteReport(String streetlight_id) {
        String query = "DELETE FROM reports WHERE streetlight_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, streetlight_id);
            if (pst.executeUpdate() > 0) {
                System.out.println("SL ID "+streetlight_id + " has been deleted.");
            } else {
                System.out.println("No ID found for " + streetlight_id);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Methods to print report in a formatted manner
    private void printReportHeader() {
        System.out.println("=".repeat(110));
        System.out.printf("%-15s %-30s %-30s %-15s %-20s%n",
        "ID  ", "Location  ", "Problem  ", "Status  ", "Date Reported ");
        System.out.println("=".repeat(110));    
    }   
    private void printReportRow(StreetlighReport rpt) {
        System.out.printf("%-15s %-30s %-30s %-15s %-20s%n",
                rpt.getStreetlight_id(),
                rpt.getLocation(),
                rpt.getProblem(),
                rpt.getStatus(),
                rpt.getDateReported());
    }
}
