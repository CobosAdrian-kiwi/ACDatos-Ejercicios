package dam.acdat.ud3BasesRelacionales.practicaExamen;

import java.sql.*;

public class Prestamo_Correccion {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/biblioteca";
        String usu = "root";
        String pass = "Panda.161";

        int socioUsu = 1;
        int libroUsu = 1;

        try (Connection con = DriverManager.getConnection(url, usu, pass)) {
            realizarPrestamo(con, socioUsu, libroUsu);
        } catch (SQLException e) {
            System.err.println("Fallo en la operación: " + e.getMessage());
        }
    }

    public static void realizarPrestamo(Connection con, int idSocio, int idLibro) throws SQLException {
        boolean autoCommitOriginal = con.getAutoCommit();

        try {
            // 1. Iniciamos la transacción
            con.setAutoCommit(false);

            // 2. Comprobar que el socio existe y está activo
            String sqlSocio = "SELECT activo FROM socios WHERE id_socio = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlSocio)) {
                ps.setInt(1, idSocio);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("El socio introducido no existe.");
                    }
                    if (rs.getInt("activo") != 1) {
                        throw new SQLException("El socio introducido no está activo.");
                    }
                }
            }

            // 3. Comprobar que el libro existe y tiene ejemplares disponibles
            String sqlLibro = "SELECT ejemplares_disponibles FROM libros WHERE id_libro = ?";
            try (PreparedStatement ps1 = con.prepareStatement(sqlLibro)) {
                ps1.setInt(1, idLibro);
                try (ResultSet rs1 = ps1.executeQuery()) {
                    if (!rs1.next()) {
                        throw new SQLException("El libro introducido no existe.");
                    }
                    if (rs1.getInt("ejemplares_disponibles") <= 0) {
                        throw new SQLException("El libro introducido no tiene ejemplares disponibles.");
                    }
                }
            }

            // 4. Descontar 1 ejemplar (puedes restar directamente en SQL sin necesidad de variable previa)
            String sqlUpdate = "UPDATE libros SET ejemplares_disponibles = ejemplares_disponibles - 1 WHERE id_libro = ?";
            try (PreparedStatement ps2 = con.prepareStatement(sqlUpdate)) {
                ps2.setInt(1, idLibro);
                ps2.executeUpdate();
            }

            // 5. Insertar el préstamo y recuperar el ID generado
            String sqlInsert = "INSERT INTO prestamos (id_libro, id_socio, fecha_prestamo, fecha_devolucion_prevista, fecha_devolucion_real) " +
                    "VALUES (?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 15 DAY), NULL)";

            try (PreparedStatement ps3 = con.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                ps3.setInt(1, idLibro);
                ps3.setInt(2, idSocio);
                ps3.executeUpdate();

                // Recuperamos el id_prestamo generado
                try (ResultSet rsClaves = ps3.getGeneratedKeys()) {
                    if (rsClaves.next()) {
                        int idGenerado = rsClaves.getInt(1);
                        System.out.println("Préstamo registrado con ID: " + idGenerado);
                    }
                }
            }

            // 6. Todo ha ido bien: confirmamos la transacción
            con.commit();
            System.out.println("Préstamo completado y guardado en la BD.");

        } catch (SQLException e) {
            // Si algo falló (o lanzamos una excepción nosotros), deshacemos todo
            con.rollback();
            System.err.println("Se ha hecho ROLLBACK por error: " + e.getMessage());
            throw e;
        } finally {
            // Restauramos el autoCommit a su valor original
            con.setAutoCommit(autoCommitOriginal);
        }
    }
}
