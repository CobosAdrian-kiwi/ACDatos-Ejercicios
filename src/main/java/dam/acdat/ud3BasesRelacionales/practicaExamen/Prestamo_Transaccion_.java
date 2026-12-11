package dam.acdat.ud3BasesRelacionales.practicaExamen;

import java.sql.*;

public class Prestamo_Transaccion_ {
    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/bd";
        String usu = "root";
        String pass = "Panda.161";

        int socioUsu = 1;
        int libroUsu = 1;

        try (Connection con = DriverManager.getConnection(url, usu, pass)){

            con.setAutoCommit(false);

            String sql = "SELECT activo from socio where id_socio = ?";

            try (PreparedStatement ps = con.prepareStatement(sql)){
                ps.setInt(1, socioUsu);
                try (ResultSet rs = ps.executeQuery()){
                    if (rs.getInt("activo") == 1){

                        String sql1 = "SELECT ejemplares_disponibles from libros where id_libro = ?";

                        try(PreparedStatement ps1 = con.prepareStatement(sql1)){
                            ps1.setInt(1, libroUsu);
                            try (ResultSet rs1 = ps.executeQuery()){
                                if (rs1.getInt("ejemplares_disponibles") > 0){
                                    int ejemplaresPrev = rs1.getInt("ejemplares_disponibles");

                                    String sql2 = "UPDATE libros SET ejemplares_disponobles = ? where id_libro = ?";

                                    try (PreparedStatement ps2 = con.prepareStatement(sql2)){
                                        ps2.setInt(1, ejemplaresPrev - 1);
                                        ps2.setInt(2, libroUsu);

                                        ps2.executeUpdate();
                                    }

                                    //String sql3 = "INSERT INTO prestamos ()"

//                                    try (PreparedStatement ps3 = con.prepareStatement(sql3)){
//
//                                    }

                                }else {
                                    System.err.println("El libro introducido no tiene ejemplares disponibles");
                                }
                            }
                        }

                    }else {
                        System.err.println("El socio introducido no está activo");
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }
}
