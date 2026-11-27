package dam.acdat.ud3BasesRelacionales.boletin5Practicar;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class bol6 {

    private static final String URL = "jdbc:mysql://localhost:3306/biblioteca";
    private static final String USUARIO = "root";
    private static final String PASSWORD = "TU_PASSWORD";

    // =========================================================================
    // EJERCICIO 1: Registrar un préstamo (Transacción)
    // =========================================================================
    public static void registrarPrestamo(Connection conexion, int idLibro, int idSocio) throws SQLException {
        String sqlSocio = "SELECT activo FROM socios WHERE id_socio = ?";
        String sqlLibro = "SELECT ejemplares_disponibles FROM libros WHERE id_libro = ?";
        String sqlUpdateLibro = "UPDATE libros SET ejemplares_disponibles = ejemplares_disponibles - 1 WHERE id_libro = ?";
        String sqlInsertPrestamo = "INSERT INTO prestamos (id_libro, id_socio, fecha_prestamo, fecha_devolucion_prevista) "
                + "VALUES (?, ?, ?, ?)";

        try {
            // 1. INICIO DE LA TRANSACCIÓN: desactivamos el autocommit
            conexion.setAutoCommit(false);

            // 2. Comprobar que el socio existe y está activo
            try (PreparedStatement psSocio = conexion.prepareStatement(sqlSocio)) {
                psSocio.setInt(1, idSocio);
                try (ResultSet rs = psSocio.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("El socio con ID " + idSocio + " no existe.");
                    }
                    if (!rs.getBoolean("activo")) {
                        throw new SQLException("El socio con ID " + idSocio + " está dado de baja.");
                    }
                }
            }

            // 3. Verificar que el libro existe y tiene ejemplares disponibles
            try (PreparedStatement psLibro = conexion.prepareStatement(sqlLibro)) {
                psLibro.setInt(1, idLibro);
                try (ResultSet rs = psLibro.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("El libro con ID " + idLibro + " no existe.");
                    }
                    int disponibles = rs.getInt("ejemplares_disponibles");
                    if (disponibles <= 0) {
                        throw new SQLException("No quedan ejemplares disponibles del libro ID " + idLibro + ".");
                    }
                }
            }

            // 4. Primera modificación: restar 1 ejemplar disponible
            try (PreparedStatement psUpdate = conexion.prepareStatement(sqlUpdateLibro)) {
                psUpdate.setInt(1, idLibro);
                psUpdate.executeUpdate();
            }

            // 5. Segunda modificación: insertar el préstamo (21 días de plazo)
            LocalDate hoy = LocalDate.now();
            LocalDate devolucionPrevista = hoy.plusDays(21);

            try (PreparedStatement psInsert = conexion.prepareStatement(sqlInsertPrestamo)) {
                psInsert.setInt(1, idLibro);
                psInsert.setInt(2, idSocio);
                psInsert.setDate(3, Date.valueOf(hoy));
                psInsert.setDate(4, Date.valueOf(devolucionPrevista));
                psInsert.executeUpdate();
            }

            // 6. CONFIRMAR CAMBIOS: si llegamos aquí sin errores, guardamos todo
            conexion.commit();
            System.out.println("Préstamo registrado correctamente. Devolución prevista: " + devolucionPrevista);

        } catch (SQLException e) {
            // 7. DESHACER CAMBIOS: si algo falló, volvemos al estado anterior
            conexion.rollback();
            System.out.println("Error en el préstamo. Se ha realizado ROLLBACK: " + e.getMessage());
            throw e; // Relanzamos la excepción según indica la firma del método
        } finally {
            // 8. RESTAURAR: devolvemos la conexión a su comportamiento normal
            conexion.setAutoCommit(true);
        }
    }

    // =========================================================================
    // EJERCICIO 2: Registrar una devolución (Transacción)
    // =========================================================================
    public static void registrarDevolucion(Connection conexion, int idPrestamo) throws SQLException {
        String sqlBuscarPrestamo = "SELECT id_libro, fecha_devolucion_real FROM prestamos WHERE id_prestamo = ?";
        String sqlUpdatePrestamo = "UPDATE prestamos SET fecha_devolucion_real = ? WHERE id_prestamo = ?";
        String sqlUpdateLibro = "UPDATE libros SET ejemplares_disponibles = ejemplares_disponibles + 1 WHERE id_libro = ?";

        try {
            conexion.setAutoCommit(false);

            int idLibro;

            // 1. Comprobar que el préstamo existe y NO ha sido devuelto todavía
            try (PreparedStatement psBuscar = conexion.prepareStatement(sqlBuscarPrestamo)) {
                psBuscar.setInt(1, idPrestamo);
                try (ResultSet rs = psBuscar.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("El préstamo con ID " + idPrestamo + " no existe.");
                    }
                    if (rs.getDate("fecha_devolucion_real") != null) {
                        throw new SQLException("El préstamo con ID " + idPrestamo + " ya fue devuelto anteriormente.");
                    }
                    idLibro = rs.getInt("id_libro");
                }
            }

            // 2. Actualizar la fecha de devolución real con la fecha de hoy
            try (PreparedStatement psUpdatePrestamo = conexion.prepareStatement(sqlUpdatePrestamo)) {
                psUpdatePrestamo.setDate(1, Date.valueOf(LocalDate.now()));
                psUpdatePrestamo.setInt(2, idPrestamo);
                psUpdatePrestamo.executeUpdate();
            }

            // 3. Incrementar en 1 los ejemplares disponibles del libro
            try (PreparedStatement psUpdateLibro = conexion.prepareStatement(sqlUpdateLibro)) {
                psUpdateLibro.setInt(1, idLibro);
                psUpdateLibro.executeUpdate();
            }

            // 4. Confirmar ambas operaciones juntas
            conexion.commit();
            System.out.println("Devolución registrada correctamente para el préstamo ID " + idPrestamo);

        } catch (SQLException e) {
            conexion.rollback();
            System.out.println("Error en la devolución. Se ha realizado ROLLBACK: " + e.getMessage());
            throw e;
        } finally {
            conexion.setAutoCommit(true);
        }
    }

    // =========================================================================
    // EJERCICIO 3 (Prueba controlada de ROLLBACK)
    // =========================================================================
    public static void pruebaRollbackControlado(Connection conexion, int idLibro) throws SQLException {
        String sqlUpdateLibro = "UPDATE libros SET ejemplares_disponibles = ejemplares_disponibles - 1 WHERE id_libro = ?";

        try {
            conexion.setAutoCommit(false);

            // Modificamos las existencias del libro
            try (PreparedStatement ps = conexion.prepareStatement(sqlUpdateLibro)) {
                ps.setInt(1, idLibro);
                ps.executeUpdate();
                System.out.println("Existencias descontadas temporalmente (aún sin commit)...");
            }

            // Provocamos un error controlado ANTES del commit()
            if (true) {
                throw new SQLException("Fallo simulado antes de confirmar la transacción.");
            }

            conexion.commit(); // Nunca se llega a ejecutar

        } catch (SQLException e) {
            conexion.rollback();
            System.out.println("Rollback ejecutado por fallo simulado. Las existencias vuelven a su valor original.");
        } finally {
            conexion.setAutoCommit(true);
        }
    }

    // =========================================================================
    // MAIN DE PRUEBAS
    // =========================================================================
    public static void main(String[] args) {
        try (Connection conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD)) {

            // Ejemplo 1: Préstamo válido
            try {
                registrarPrestamo(conexion, 1, 1);
            } catch (SQLException e) {
                // Ya se imprimió el mensaje en el método
            }

            // Ejemplo 2: Devolución válida (cambia el ID por uno real de tu BD)
            try {
                registrarDevolucion(conexion, 1);
            } catch (SQLException e) {
                // Ya se imprimió el mensaje en el método
            }

            // Ejemplo 3: Prueba controlada de rollback
            pruebaRollbackControlado(conexion, 1);

        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}