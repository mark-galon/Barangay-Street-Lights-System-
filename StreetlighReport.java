import java.sql.ResultSet;
import java.sql.SQLException;

public class StreetlighReport {
    private String streetlight_id;
    private String location;    
    private String reportedBy;
    private String dateReported;
    private String problem;
    private String status;

    public StreetlighReport(String streetlight_id, String location, String reportedBy, String dateReported, String problem, String status) {
        this.streetlight_id = streetlight_id;
        this.location = location;
        this.reportedBy = reportedBy;
        this.dateReported = dateReported;
        this.problem = problem;
        this.status = status;
    }

    // Factory to create from a JDBC ResultSet row
    public static StreetlighReport fromResultSet(ResultSet rs) throws SQLException {
        return new StreetlighReport(
                rs.getString("streetlight_id"),
                rs.getString("location"),
                rs.getString("reportedBy"),
                rs.getString("dateReported"),
                rs.getString("problem"),
                rs.getString("status")
        );
    }

    public String getStreetlight_id() {
        return streetlight_id;
    }

    public String getLocation() {
        return location;
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public String getDateReported() {
        return dateReported;
    }

    public String getProblem() {
        return problem;
    }

    public String getStatus() {
        return status;
    }

}