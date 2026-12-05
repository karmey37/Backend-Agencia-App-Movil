package cl.duoc.agencia.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "eventos")
public class Evento {
    @Column(name = "id_evento")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    // Mismos valores del enum TipoEvento de la app (EVENTO_CORPORATIVO, FERIA_EMPRESARIAL, ...)
    @Column(nullable = false, length = 40)
    private String tipo;

    // En el JSON viaja como "aaaa-mm-dd"
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "fecha_termino", nullable = false)
    private LocalDate fechaTermino;

    @Column(nullable = false, length = 60)
    private String comuna;

    @Column(length = 150)
    private String ubicacion;

    @Column(name = "asistentes_estimados")
    private Integer asistentesEstimados;

    @Column(length = 500)
    private String descripcion;

    // Cada evento pertenece a una organización; si se borra la organización, se borran sus eventos
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_organizacion", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Organizacion organizacion;
}
