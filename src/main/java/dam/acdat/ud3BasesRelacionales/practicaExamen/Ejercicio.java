package dam.acdat.ud3BasesRelacionales.practicaExamen;

import java.sql.*;

public class Ejercicio {
    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/biblioteca";
        String usu = "root";
        String pass = "Panda.161";

        try (Connection con = DriverManager.getConnection(url, usu, pass)) {

            String sql1 = "ALTER TABLE socios ADD COLUMN penalizado TINYINT(1) NOT NULL default 0";
            String sql2 = "UPDATE socios set penalizado = 1 where id_socio = ?";
            String sql3 = "SELECT * from socios where id_socio = ?";

            try (PreparedStatement ps1 = con.prepareStatement(sql1)){
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = con.prepareStatement(sql2)){
                ps2.setInt(1, 1);
                ps2.executeUpdate();
                ps2.setInt(1, 2);
                ps2.executeUpdate();
            }
            try (PreparedStatement ps3 = con.prepareStatement(sql3)){
                ps3.setInt(1, 1);

                try (ResultSet rs = ps3.executeQuery()){
                    while (rs.next()){
                        System.out.println(rs.getInt("id_socio") + " " + rs.getString("penalizado"));
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }
}
