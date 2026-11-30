import java.sql.*;

public class Serveur {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/cfa";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    public static void main(String[] args) {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection connection = DriverManager.getConnection(
                    DB_URL, DB_USER, DB_PASSWORD)) {

                System.out.println("Database connected successfully!");

                String insertSQL = "INSERT INTO stagiaire (nom, prenom, specialite, section, groupe) VALUES (?, ?, ?, ?, ?)";

                try (PreparedStatement ps = connection.prepareStatement(insertSQL)) {

                    ps.setString(1, "Benali");
                    ps.setString(2, "Ahmed");
                    ps.setString(3, "Informatique");
                    ps.setString(4, "Sec_01");
                    ps.setString(5, "G1");

                    ps.executeUpdate();
                }

                String selectSQL = "SELECT * FROM stagiaire WHERE id = ?";

                try (PreparedStatement ps = connection.prepareStatement(selectSQL)) {

                    ps.setInt(1, 1);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {
                            System.out.println(
                                    rs.getInt("id") + " | " +
                                    rs.getString("nom") + " | " +
                                    rs.getString("prenom") + " | " +
                                    rs.getString("specialite") + " | " +
                                    rs.getString("section") + " | " +
                                    rs.getString("groupe")
                            );
                        }
                    }
                }

                String updateSQL = "UPDATE stagiaire SET specialite = ?, groupe = ? WHERE id = ?";

                try (PreparedStatement ps = connection.prepareStatement(updateSQL)) {

                    ps.setString(1, "Reseaux");
                    ps.setString(2, "G2");
                    ps.setInt(3, 1);

                    ps.executeUpdate();
                }

                String deleteSQL = "DELETE FROM stagiaire WHERE id = ?";

                try (PreparedStatement ps = connection.prepareStatement(deleteSQL)) {

                    ps.setInt(1, 1);

                    ps.executeUpdate();
                }

                System.out.println("CRUD operations completed successfully.");

            }

        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
