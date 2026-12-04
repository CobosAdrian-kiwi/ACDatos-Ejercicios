package dam.acdat.ud4ORM;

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

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static jakarta.persistence.GenerationType.*;

@Entity
@Table (name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column (name = "id_cliente")
    private Integer id;

    @Column(name = "nombre", nullable = false, unique = true, length = 9)
    private String dni;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;


    @Column(name = "apellidos", nullable = false, length = 150)
    private String apellidos;

//    email VARCHAR(150)
    @Column(name = "email", length = 150)
    private String email;

//    fecha_nacimiento DATE,
    @Column(name = "fecha_nacimiento")
    private LocalDate fecha_nacimiento;

//    fecha_registro DATETIME NOT NULL,
    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fecha_registro;

//    saldo DECIMAL(10,2) NOT NULL DEFAULT 0,
    @Column(name = "saldo", nullable = false, scale = 10, precision = 2)
    private BigDecimal saldo = new BigDecimal(0);

//    activo BOOLEAN NOT NULL DEFAULT TRUE
    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    @Transient
    private String nombreCompleto;

    public Cliente() {}

    public Cliente(String dni, String nombre, String apellidos, String nombreCompleto,String email, LocalDate fecha_nacimiento, LocalDateTime fecha_registro, BigDecimal saldo, Boolean activo) {
        this.dni = dni;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.fecha_nacimiento = fecha_nacimiento;
        this.fecha_registro = fecha_registro;
        this.saldo = saldo;
        this.activo = activo;
        this.nombreCompleto = nombreCompleto;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getFecha_nacimiento() {
        return fecha_nacimiento;
    }

    public void setFecha_nacimiento(LocalDate fecha_nacimiento) {
        this.fecha_nacimiento = fecha_nacimiento;
    }

    public LocalDateTime getFecha_registro() {
        return fecha_registro;
    }

    public void setFecha_registro(LocalDateTime fecha_registro) {
        this.fecha_registro = fecha_registro;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    @Override
    public String toString() {
        return "Cliente{" +
                "id=" + id +
                ", dni='" + dni + '\'' +
                ", nombre='" + nombre + '\'' +
                ", apellidos='" + apellidos + '\'' +
                ", email='" + email + '\'' +
                ", fecha_nacimiento=" + fecha_nacimiento +
                ", fecha_registro=" + fecha_registro +
                ", saldo=" + saldo +
                ", activo=" + activo +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                '}';
    }
}
