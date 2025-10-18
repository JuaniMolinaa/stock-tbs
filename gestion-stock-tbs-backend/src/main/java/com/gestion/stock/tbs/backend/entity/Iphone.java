package com.gestion.stock.tbs.backend.entity;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gestion.stock.tbs.backend.Enum.Color;
import com.gestion.stock.tbs.backend.Enum.Condicion;
import com.gestion.stock.tbs.backend.Enum.Estado;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "iphone")
public class Iphone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "modelo", nullable = false)
    private String modelo;

    @Column(name = "color", nullable = false)
    @Enumerated(EnumType.STRING)
    private Color color;

    @Column(name = "capacidad", nullable = false)
    private String capacidad;

    @Column(name = "condicion", nullable = false)
    @Enumerated(EnumType.STRING)
    private Condicion condicion;

    @Column(name = "bateria")
    private Integer bateria;

    @Column(name = "precio", nullable = false)
    private Integer precio; // si vas a manejar decimales, usa BigDecimal

    @Column(name = "imei")                  // <-- usa el nombre real de la columna
    private String imei;                    // <-- recomendado String (15 dígitos, posibles ceros delante)

    @Column(name = "detalles")
    private String detalles;

    @Column(name = "estado", nullable = false)
    @Enumerated(EnumType.STRING)
    private Estado estado;

    // Creación
    @Column(name = "fecha", nullable = false)
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate fecha;

    @Column(name = "hora", nullable = false)
    @JsonFormat(pattern = "HH:mm")
    private LocalTime hora;

    // Modificación (permitir NULL al crear)
    @Column(name = "fecha_modificacion", nullable = true)
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate fechaModificacion;

    @Column(name = "hora_modificacion", nullable = true)
    @JsonFormat(pattern = "HH:mm")
    private LocalTime horaModificacion;
}
