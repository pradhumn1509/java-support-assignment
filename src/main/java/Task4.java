import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public class Task4 {

    public static class ReportDAO {

        private DataSource dataSource;

        public List<ReportEntry> fetchMonthlyReport(String accountId,
                                                      int month, int year)
                                                      throws SQLException {
            List<ReportEntry> entries = new ArrayList<>();

            // FIX: (Resource leak) Connection, PreparedStatement and ResultSet were
            //      never closed, exhausting the connection pool under sustained load.
            //      Use try-with-resources. Resources declared in a single try are
            //      closed in REVERSE order of declaration, so declaring
            //      Connection -> PreparedStatement -> ResultSet guarantees closure
            //      order ResultSet -> PreparedStatement -> Connection as required.
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM report_entries " +
                     "WHERE account_id = ? AND MONTH(entry_date) = ? " +
                     "AND YEAR(entry_date) = ?")) {

                ps.setString(1, accountId);
                ps.setInt(2, month);
                ps.setInt(3, year);

                // FIX: ResultSet also closed via try-with-resources (nested so it is
                //      closed first, before the PreparedStatement and Connection).
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        entries.add(mapRow(rs));
                    }
                }
            }
            return entries;
        }

        // Stub — ONLY to compile. Row mapping logic unchanged.
        private ReportEntry mapRow(ResultSet rs) throws SQLException {
            return new ReportEntry();
        }
    }

    // Minimal supporting stub type — ONLY to make this file compile.
    static class ReportEntry {
    }
}
