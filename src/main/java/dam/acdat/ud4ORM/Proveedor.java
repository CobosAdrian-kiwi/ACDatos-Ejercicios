package dam.acdat.ud4ORM;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table (name = "proveedores")
public class Proveedor {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Integer id_proveedor;

    @Column (name = "cif", nullable = false, unique = true, length = 15)
    private String cif;

    @Column (name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column (name = "email", length = 150)
    private String email;

    @Column (name = "telefono", length = 20)
    private String telefono;

    @Column (name = "fecha_alta", nullable = false)
    private LocalDate fechaAlta;

    @Column (name = "limite_credito", precision = 10, scale = 2, nullable = false)
    private BigDecimal limite_credito;

    @Column (name = "activo", nullable = false)
    private Boolean activo = true;

    @Column (name = "tipo", nullable = false)
    @Enumerated(EnumType.ORDINAL)
    private Nacionalidad tipo;

    @ManyToMany(mappedBy = "proveedores")
    private List<Producto> productos = new ArrayList<>();
}

enum Nacionalidad {
    NACIONAL,
    INTERNACIONAL
}
