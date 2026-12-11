package dam.acdat.ud4ORM.bol2;

/*
Ejercicio 1. Mapeo de una nueva entidad
Ejecuta el siguiente script para incorporar una nueva tabla a la base de datos.
USE tienda;

CREATE TABLE clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    dni VARCHAR(9) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    apellidos VARCHAR(150) NOT NULL,
    email VARCHAR(150),
    fecha_nacimiento DATE,
    fecha_registro DATETIME NOT NULL,
    saldo DECIMAL(10,2) NOT NULL DEFAULT 0,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);


Crea una clase entidad Cliente que represente esta tabla utilizando las anotaciones correspondientes.

Requisitos:
- Utiliza los tipos de datos Java adecuados.
- Configura la generación automática del identificador.
- Define las propiedades de las columnas.
- Añade un atributo nombreCompleto que no se almacene en la base de datos.
- Añade los constructores, getters, setters y toString().
- Registra la entidad en la unidad de persistencia.
Crea dos objetos Cliente, almacénalos en la base de datos y comprueba el resultado en MySQL Workbench.
 */

import dam.acdat.ud4ORM.Cliente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class Ejercicio1 {
    public static void main(String[] args) {

        EntityManagerFactory emf = null;
        EntityManager em = null;

//        try{
//            emf = Persistence.createEntityManagerFactory("TiendaPU");
//            em = emf.createEntityManager();
//
//            Cliente cliente = new Cliente("12345678A", "kiwi", "cobos franco", "kiwi cobos franco", "kiwi@kiwimail.com", );
//        }

    }
}
