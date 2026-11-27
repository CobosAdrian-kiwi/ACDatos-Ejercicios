package dam.acdat.ud3BasesRelacionales.boletin5Practicar;

/*
La biblioteca municipal necesita una aplicación Java que permita gestionar su catálogo de libros y sus socios desde un menú por consola.

La aplicación deberá conectarse a la base de datos MySQL biblioteca que hemos utilizado durante la unidad y permitir realizar consultas, búsquedas parametrizadas, inserciones, modificaciones y eliminaciones.

En esta práctica deberás integrar los conocimientos de JDBC adquiridos durante la unidad, utilizando Connection, PreparedStatement, ResultSet y colecciones de objetos Java.


La aplicación deberá mostrar el siguiente menú:
========== GESTIÓN DE BIBLIOTECA ==========

1. Listar todos los libros
2. Buscar libros por título
3. Consultar libros de una editorial
4. Registrar un nuevo libro
5. Actualizar ejemplares de un libro
6. Eliminar un libro
7. Registrar un nuevo socio
8. Buscar socios por apellido
9. Dar de baja a un socio
0. Salir

Seleccione una opción:

********************************************************
Ejercicio 1. Listar todos los libros
Implementa un método listarLibros() que consulte todos los libros de la tabla libros.

La aplicación deberá:
- Recuperar los campos id_libro, titulo, isbn, anio_publicacion y ejemplares_disponibles.
- Crear un objeto Libro por cada registro recuperado.
- Almacenar los objetos en un ArrayList<Libro>.
- Devolver la colección al programa principal y mostrar su contenido.
Los datos deberán mostrarse después de cerrar el ResultSet.

********************************************************
Ejercicio 2. Buscar libros por título
Implementa un método buscarLibrosPorTitulo(String texto).

El programa solicitará al usuario una palabra o fragmento del título y mostrará todos los libros que lo contengan.

Por ejemplo:
Introduce el título a buscar: sombra

Resultados encontrados:

3 - La sombra del viento (2001)


Requisitos: utilizar PreparedStatement, LIKE y devolver los resultados en una colección de objetos Libro. Si no hay coincidencias, mostrar un mensaje.

********************************************************
Ejercicio 3. Consultar libros de una editorial
Implementa un método librosPorEditorial(int idEditorial).

El usuario introducirá el identificador de una editorial y la aplicación deberá mostrar:
- Nombre de la editorial.
- Título y año de publicación de sus libros.
- Número total de libros encontrados.
Deberás realizar una consulta con JOIN entre libros y editoriales.

Si no hay libros asociados a la editorial, se indicará. No es necesario distinguir entre una editorial inexistente y una editorial sin libros.

********************************************************
Ejercicio 4. Registrar un nuevo libro
Implementa un método insertarLibro(Libro libro).

El programa solicitará al usuario:
- Título.
- ISBN.
- Año de publicación.
- Identificador de la editorial.
- Número de ejemplares totales.
Los ejemplares disponibles inicialmente serán iguales a los totales.

Requisitos:
- Utilizar INSERT mediante PreparedStatement.
- No introducir manualmente id_libro, porque es autoincremental.
- Recuperar y mostrar el identificador generado.
- Gestionar los errores SQL, como un ISBN duplicado o una editorial inexistente.

********************************************************
Ejercicio 5. Actualizar ejemplares de un libro
Implementa un método actualizarEjemplares(int idLibro, int nuevosTotales).

El programa solicitará el identificador del libro y el nuevo número de ejemplares totales.

La aplicación deberá consultar primero cuántos ejemplares tiene actualmente el libro y cuántos están prestados.

Después actualizará los ejemplares totales y los disponibles, manteniendo el número de ejemplares prestados.

Por ejemplo:
Libro: 1984
Ejemplares totales: 4
Ejemplares disponibles: 3
Ejemplares prestados: 1

Nuevo total de ejemplares: 7

Actualización correcta.
Ejemplares totales: 7
Ejemplares disponibles: 6


No se permitirá establecer un total inferior al número de ejemplares prestados.

Para este ejercicio, considera prestados los ejemplares que resultan de restar ejemplares_disponibles a ejemplares_totales. No es necesario consultar la tabla prestamos.

********************************************************
Ejercicio 6. Eliminar un libro
Implementa un método eliminarLibro(int idLibro).

El programa deberá:
1. Solicitar el identificador del libro.
2. Consultar y mostrar su título.
3. Solicitar confirmación antes de eliminarlo.
4. Ejecutar DELETE mediante PreparedStatement.
5. Informar de si la eliminación se ha realizado.
Importante: nuestra base de datos tiene restricciones de integridad referencial. Si un libro tiene préstamos registrados, MySQL impedirá eliminarlo porque la relación utiliza ON DELETE RESTRICT.

La aplicación deberá capturar esa excepción y mostrar un mensaje comprensible, sin finalizar inesperadamente.


********************************************************
Ejercicio 7. Registrar un nuevo socio
Implementa un método insertarSocio(Socio socio).

Solicita al usuario el nombre, apellidos, correo electrónico y teléfono.

El nuevo socio deberá registrarse con la fecha actual (LocalDate.now()) y con el campo activo establecido a true.

El método deberá utilizar PreparedStatement y mostrar el identificador generado.

Si el correo electrónico ya existe, deberá informarse del error.

********************************************************
Ejercicio 8. Buscar socios por apellido
Implementa un método buscarSocios(String apellido).

El programa solicitará un apellido o fragmento de este y recuperará los socios que coincidan con la búsqueda.

Cada registro deberá convertirse en un objeto Socio y almacenarse en un ArrayList<Socio>.

La aplicación mostrará el identificador, nombre completo, correo electrónico y estado (activo o inactivo) de cada socio.

********************************************************
Ejercicio 9. Dar de baja a un socio
Implementa un método darDeBajaSocio(int idSocio).

La aplicación deberá solicitar el identificador del socio y modificar su campo activo a false.

No se eliminará físicamente el registro, ya que debemos conservar su historial de préstamos.

El programa deberá comprobar si el socio existe y si ya estaba dado de baja, mostrando un mensaje adecuado en cada caso.
 */

import dam.acdat.ud3BasesRelacionales.Libro;

import javax.swing.plaf.nimbus.State;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class bol5Practicar {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int opcionUsu = 11;

        while (!(opcionUsu == 0)){
            System.out.println("========== GESTIÓN DE BIBLIOTECA ==========\n" +
                    "\n" +
                    "1. Listar todos los libros\n" +
                    "2. Buscar libros por título\n" +
                    "3. Consultar libros de una editorial\n" +
                    "4. Registrar un nuevo libro\n" +
                    "5. Actualizar ejemplares de un libro\n" +
                    "6. Eliminar un libro\n" +
                    "7. Registrar un nuevo socio\n" +
                    "8. Buscar socios por apellido\n" +
                    "9. Dar de baja a un socio\n" +
                    "0. Salir\n" +
                    "\n" +
                    "Seleccione una opción:");

            opcionUsu = sc.nextInt();

            switch (opcionUsu){
                case 1:
                    List<Libro> libros = MetodosBiblioteca.ListarLibros();

                    for (Libro libro : libros){
                        System.out.println(libro.toString());
                    }
                    break;
                case 2:
                    break;
                case 3:
                    break;
                case 4:
                    break;
                case 5:
                    break;
                case 6:
                    break;
                case 7:
                    break;
                case 8:
                    break;
                case 9:
                    break;
                case 0:
                    System.out.println("Saliendo...");
                    break;
                default:
                    System.err.println("Opcion inválida");
            }
        }


    }
}

class ConexionDB {
    static String url = "jdbc:mysql://localhost:3306/biblioteca";
    static String usu = "root";
    static String pass = "Panda.161";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, usu, pass);
    }
}


class MetodosBiblioteca {
    public static List<Libro> ListarLibros(){
        ArrayList<Libro> libros = new ArrayList<>(List.of());

        String sql = "SELECT id_libro, titulo, isbn, anio_publicacion,ejemplares_disponibles FROM libros";

        try (Connection con = ConexionDB.getConnection()) {

            try (PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()){

                while (rs.next()){
                    Integer id = rs.getInt("id_libro");
                    String titulo = rs.getString("titulo");
                    String isbn = rs.getString("isbn");
                    Integer anio_publicacion = rs.getInt("anio_publicacion");
                    Integer disponibles = rs.getInt("ejemplares_disponibles");

                    Libro libro = new Libro(id, titulo, isbn, anio_publicacion, disponibles);
                    libros.add(libro);

                }

                return libros;

            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }



    }
}