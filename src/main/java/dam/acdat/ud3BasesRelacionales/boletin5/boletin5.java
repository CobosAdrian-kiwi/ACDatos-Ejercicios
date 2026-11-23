package dam.acdat.ud3BasesRelacionales.boletin5;

import dam.acdat.ud3BasesRelacionales.Libro;
import dam.acdat.ud3BasesRelacionales.Socio;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class boletin5 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BibliotecaDAO dao = new BibliotecaDAO();
        int opcion = -1;

        do {
            System.out.println();
            System.out.println("========== GESTIÓN DE BIBLIOTECA ==========");
            System.out.println("1. Listar todos los libros");
            System.out.println("2. Buscar libros por título");
            System.out.println("3. Consultar libros de una editorial");
            System.out.println("4. Registrar un nuevo libro");
            System.out.println("5. Actualizar ejemplares de un libro");
            System.out.println("6. Eliminar un libro");
            System.out.println("7. Registrar un nuevo socio");
            System.out.println("8. Buscar socios por apellido");
            System.out.println("9. Dar de baja a un socio");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opción: ");

            String entrada = scanner.nextLine().trim();
            try {
                opcion = Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Introduce un número válido.");
                continue;
            }

            switch (opcion) {
                case 1 -> {
                    ArrayList<Libro> libros = dao.listarLibros();
                    if (libros.isEmpty()) {
                        System.out.println("No hay libros registrados.");
                    } else {
                        for (Libro l : libros) {
                            System.out.println(l);
                        }
                    }
                }
                case 2 -> {
                    System.out.print("Introduce el título a buscar: ");
                    String texto = scanner.nextLine().trim();
                    ArrayList<Libro> encontrados = dao.buscarLibrosPorTitulo(texto);
                    if (encontrados.isEmpty()) {
                        System.out.println("No se encontraron libros que contengan '" + texto + "'.");
                    } else {
                        System.out.println("Resultados encontrados:");
                        for (Libro l : encontrados) {
                            System.out.println(l.getId() + " - " + l.getTitulo() + " (" + l.getAnioPublicacion() + ")");
                        }
                    }
                }
                case 3 -> {
                    int idEditorial = leerEntero(scanner, "Introduce el ID de la editorial: ");
                    dao.librosPorEditorial(idEditorial);
                }
                case 4 -> {
                    System.out.print("Título: ");
                    String titulo = scanner.nextLine().trim();
                    System.out.print("ISBN: ");
                    String isbn = scanner.nextLine().trim();
                    int anio = leerEntero(scanner, "Año de publicación: ");
                    int idEditorial = leerEntero(scanner, "ID de la editorial: ");
                    int totales = leerEntero(scanner, "Número de ejemplares totales: ");

                    Libro nuevoLibro = new Libro(0, titulo, isbn, anio, totales, totales, idEditorial);
                    dao.insertarLibro(nuevoLibro);
                }
                case 5 -> {
                    int idLibro = leerEntero(scanner, "ID del libro: ");
                    int nuevosTotales = leerEntero(scanner, "Nuevo número de ejemplares totales: ");
                    dao.actualizarEjemplares(idLibro, nuevosTotales);
                }
                case 6 -> {
                    int idLibro = leerEntero(scanner, "ID del libro a eliminar: ");
                    dao.eliminarLibro(idLibro, scanner);
                }
                case 7 -> {
                    System.out.print("Nombre: ");
                    String nombre = scanner.nextLine().trim();
                    System.out.print("Apellidos: ");
                    String apellidos = scanner.nextLine().trim();
                    System.out.print("Correo electrónico: ");
                    String email = scanner.nextLine().trim();
                    System.out.print("Teléfono: ");
                    String telefono = scanner.nextLine().trim();

                    Socio nuevoSocio = new Socio(0, nombre, apellidos, email, telefono, LocalDate.now(), true);
                    dao.insertarSocio(nuevoSocio);
                }
                case 8 -> {
                    System.out.print("Introduce el apellido o fragmento a buscar: ");
                    String apellido = scanner.nextLine().trim();
                    ArrayList<Socio> socios = dao.buscarSocios(apellido);
                    if (socios.isEmpty()) {
                        System.out.println("No se encontraron socios con '" + apellido + "'.");
                    } else {
                        for (Socio s : socios) {
                            System.out.println(s.getId() + " - " + s.getNombre() + " " + s.getApellidos()
                                    + " | " + s.getEmail() + " | " + (s.isActivo() ? "Activo" : "De baja"));
                        }
                    }
                }
                case 9 -> {
                    int idSocio = leerEntero(scanner, "ID del socio a dar de baja: ");
                    dao.darDeBajaSocio(idSocio);
                }
                case 0 -> System.out.println("Saliendo de la aplicación...");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);

        scanner.close();
    }

    private static int leerEntero(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("Por favor, introduce un número entero válido.");
            }
        }
    }
}


class ConexionBD {
    static String url = "jdbc:mysql://localhost:3306/biblioteca";
    static String usuario = "root";
    static String pass = "usuario2026";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, usuario, pass);
    }
}

class BibliotecaDAO {

    // Ejercicio 1: Listar todos los libros
    public ArrayList<Libro> listarLibros() {
        ArrayList<Libro> libros = new ArrayList<>();
        String sql = "SELECT id_libro, titulo, isbn, anio_publicacion, ejemplares_disponibles FROM libros";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while(rs.next()){
                int id = rs.getInt("id_libro");
                String titulo = rs.getString("titulo");
                String isbn = rs.getString("isbn");
                int anio_publicacion = rs.getInt("anio_publicacion");
                int disponibles = rs.getInt("ejemplares_disponibles");

                Libro libro = new Libro(id, titulo, isbn, anio_publicacion, disponibles);
                libros.add(libro);
            }
            for (Libro libro : libros) {
                System.out.println(libro.toString());
            }

        } catch (SQLException e) {
            System.out.println("Error al listar los libros: " + e.getMessage());
        }

        return libros;
    }

    // Ejercicio 2: Buscar libros por título
    public ArrayList<Libro> buscarLibrosPorTitulo(String texto) {
        ArrayList<Libro> resultados = new ArrayList<>();
        String sql = "SELECT id_libro, titulo, isbn, anio_publicacion, ejemplares_disponibles " +
                "FROM libros WHERE titulo LIKE ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + texto + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultados.add(new Libro(
                            rs.getInt("id_libro"),
                            rs.getString("titulo"),
                            rs.getString("isbn"),
                            rs.getInt("anio_publicacion"),
                            rs.getInt("ejemplares_disponibles")));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar libros por título: " + e.getMessage());
        }

        return resultados;
    }

    // Ejercicio 3: Consultar libros de una editorial
    public void librosPorEditorial(int idEditorial) {
        String sql = "SELECT e.nombre AS nombre_editorial, l.titulo, l.anio_publicacion " +
                "FROM editoriales e " +
                "INNER JOIN libros l ON e.id_editorial = l.id_editorial " +
                "WHERE e.id_editorial = ?";

        List<String> lineasLibros = new ArrayList<>();
        String nombreEditorial = null;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idEditorial);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (nombreEditorial == null) {
                        nombreEditorial = rs.getString("nombre_editorial");
                    }
                    String titulo = rs.getString("titulo");
                    int anio = rs.getInt("anio_publicacion");
                    lineasLibros.add("- " + titulo + " (" + anio + ")");
                }
            }

            if (lineasLibros.isEmpty()) {
                System.out.println("La editorial con ID " + idEditorial + " no tiene libros (o no existe).");
            } else {
                System.out.println("Editorial: " + nombreEditorial);
                for (String linea : lineasLibros) {
                    System.out.println(linea);
                }
                System.out.println("Total de libros: " + lineasLibros.size());
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar libros por editorial: " + e.getMessage());
        }
    }

    // Ejercicio 4: Registrar un nuevo libro
    public void insertarLibro(Libro libro) {
        String sql = "INSERT INTO libros (titulo, isbn, anio_publicacion, id_editorial, ejemplares_totales, ejemplares_disponibles) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getIsbn());
            ps.setInt(3, libro.getAnioPublicacion());
            ps.setInt(4, libro.getEditorial());
            ps.setInt(5, libro.getEjemplares());
            ps.setInt(6, libro.getEjemplares());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        int idGenerado = claves.getInt(1);
                        libro.setId(idGenerado);   // ajusta al nombre real del setter en tu clase Libro
                        System.out.println("Libro registrado con ID: " + idGenerado);
                    }
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                System.out.println("Error: ya existe un libro con el ISBN " + libro.getIsbn() + ".");
            } else if (e.getErrorCode() == 1452) {
                System.out.println("Error: la editorial con ID " + libro.getEditorial() + " no existe.");
            } else {
                System.out.println("Error SQL al insertar el libro: " + e.getMessage());
            }
            System.out.println("Error SQL al insertar el libro: " + e.getMessage());
        }
    }

    // Ejercicio 5: Actualizar ejemplares de un libro
    public void actualizarEjemplares(int idLibro, int nuevosTotales) {
        String sqlConsulta = "SELECT titulo, ejemplares_totales, ejemplares_disponibles FROM libros WHERE id_libro = ?";
        String sqlUpdate = "UPDATE libros SET ejemplares_totales = ?, ejemplares_disponibles = ? WHERE id_libro = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement psConsulta = conn.prepareStatement(sqlConsulta)) {

            psConsulta.setInt(1, idLibro);

            try (ResultSet rs = psConsulta.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("No existe ningún libro con el ID " + idLibro + ".");
                    return;
                }

                String titulo = rs.getString("titulo");
                int actualesTotales = rs.getInt("ejemplares_totales");
                int actualesDisponibles = rs.getInt("ejemplares_disponibles");
                int prestados = actualesTotales - actualesDisponibles;

                System.out.println("Libro: " + titulo);
                System.out.println("Ejemplares totales: " + actualesTotales);
                System.out.println("Ejemplares disponibles: " + actualesDisponibles);
                System.out.println("Ejemplares prestados: " + prestados);
                System.out.println("Nuevo total de ejemplares: " + nuevosTotales);

                if (nuevosTotales < prestados) {
                    System.out.println("Error: no puedes poner menos ejemplares (" + nuevosTotales
                            + ") que los que están prestados (" + prestados + ").");
                    return;
                }

                int nuevosDisponibles = nuevosTotales - prestados;

                try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                    psUpdate.setInt(1, nuevosTotales);
                    psUpdate.setInt(2, nuevosDisponibles);
                    psUpdate.setInt(3, idLibro);

                    int filas = psUpdate.executeUpdate();
                    if (filas > 0) {
                        System.out.println("Actualización correcta.");
                        System.out.println("Ejemplares totales: " + nuevosTotales);
                        System.out.println("Ejemplares disponibles: " + nuevosDisponibles);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al actualizar los ejemplares: " + e.getMessage());
        }
    }

    // Ejercicio 6: Eliminar un libro
    public void eliminarLibro(int idLibro, Scanner scanner) {
        String sqlConsulta = "SELECT titulo FROM libros WHERE id_libro = ?";
        String sqlDelete = "DELETE FROM libros WHERE id_libro = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement psConsulta = conn.prepareStatement(sqlConsulta)) {

            psConsulta.setInt(1, idLibro);

            try (ResultSet rs = psConsulta.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("No se encontró ningún libro con el ID " + idLibro + ".");
                    return;
                }

                String titulo = rs.getString("titulo");
                System.out.println("Título del libro: " + titulo);
                System.out.print("¿Está seguro de que desea eliminar este libro? (s/n): ");
                String confirmacion = scanner.nextLine().trim().toLowerCase();

                if (!confirmacion.equals("s") && !confirmacion.equals("si") && !confirmacion.equals("sí")) {
                    System.out.println("Eliminación cancelada.");
                    return;
                }

                try (PreparedStatement psDelete = conn.prepareStatement(sqlDelete)) {
                    psDelete.setInt(1, idLibro);
                    int filas = psDelete.executeUpdate();
                    if (filas > 0) {
                        System.out.println("Libro '" + titulo + "' eliminado correctamente.");
                    } else {
                        System.out.println("No se pudo eliminar el libro.");
                    }
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                System.out.println("No se puede eliminar el libro porque tiene préstamos asociados.");
            } else {
                System.out.println("Error SQL al eliminar el libro: " + e.getMessage());
            }
            System.out.println("Error SQL al eliminar el libro: " + e.getMessage());
        }
    }

    // Ejercicio 7: Registrar un nuevo socio
    public void insertarSocio(Socio socio) {
        String sql = "INSERT INTO socios (nombre, apellidos, email, telefono, fecha_registro, activo) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, socio.getNombre());
            ps.setString(2, socio.getApellidos());
            ps.setString(3, socio.getEmail());
            ps.setString(4, socio.getTelefono());
            ps.setDate(5, Date.valueOf(socio.getFecha()));
            ps.setBoolean(6, socio.isActivo());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        System.out.println("Socio registrado con ID: " + claves.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                System.out.println("Error: ya existe un socio con el email " + socio.getEmail() + ".");
            } else {
                System.out.println("Error SQL al registrar el socio: " + e.getMessage());
            }
            System.out.println("Error SQL al registrar el socio: " + e.getMessage());
        }
    }

    // Ejercicio 8: Buscar socios por apellido
    public ArrayList<Socio> buscarSocios(String apellido) {
        ArrayList<Socio> socios = new ArrayList<>();
        String sql = "SELECT id_socio, nombre, apellidos, email, telefono, fecha_registro, activo " +
                "FROM socios WHERE apellidos LIKE ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + apellido + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date fechaSql = rs.getDate("fecha_registro");
                    Socio socio = new Socio(
                            rs.getInt("id_socio"),
                            rs.getString("nombre"),
                            rs.getString("apellidos"),
                            rs.getString("email"),
                            rs.getString("telefono"),
                            fechaSql != null ? fechaSql.toLocalDate() : null,
                            rs.getBoolean("activo")
                    );
                    socios.add(socio);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar socios por apellido: " + e.getMessage());
        }

        return socios;
    }

    // Ejercicio 9: Dar de baja a un socio
    public void darDeBajaSocio(int idSocio) {
        String sqlConsulta = "SELECT nombre, apellidos, activo FROM socios WHERE id_socio = ?";
        String sqlUpdate = "UPDATE socios SET activo = false WHERE id_socio = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement psConsulta = conn.prepareStatement(sqlConsulta)) {

            psConsulta.setInt(1, idSocio);

            try (ResultSet rs = psConsulta.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("No existe ningún socio con el ID " + idSocio + ".");
                    return;
                }

                String nombreCompleto = rs.getString("nombre") + " " + rs.getString("apellidos");
                boolean activo = rs.getBoolean("activo");

                if (!activo) {
                    System.out.println("El socio " + nombreCompleto + " ya estaba dado de baja.");
                } else {
                    try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                        psUpdate.setInt(1, idSocio);
                        int filas = psUpdate.executeUpdate();
                        if (filas > 0) {
                            System.out.println("El socio " + nombreCompleto + " ha sido dado de baja.");
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al dar de baja al socio: " + e.getMessage());
        }
    }
}