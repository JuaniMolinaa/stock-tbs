package com.gestion.stock.tbs.backend.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.gestion.stock.tbs.backend.Enum.Condicion;
import com.gestion.stock.tbs.backend.Enum.Estado;
import com.gestion.stock.tbs.backend.entity.Iphone;

@Repository
public interface IphoneRepository extends JpaRepository<Iphone, Long> {

    // ===== existentes =====
    List<Iphone> findByModelo(String modelo);

    Optional<Iphone> findById(Long id);

    @Query("""
        SELECT i FROM Iphone i
        WHERE (:estado IS NULL OR i.estado = :estado)
          AND (:condicion IS NULL OR i.condicion = :condicion)
          AND (:searchTerm IS NULL OR LOWER(i.modelo) LIKE LOWER(CONCAT('%', :searchTerm, '%')))
    """)
    List<Iphone> findByOptionalFilters(@Param("estado") Estado estado,
                                       @Param("condicion") Condicion condicion,
                                       @Param("searchTerm") String searchTerm);

    // ===== nuevos: proyecciones livianas para REGISTER =====

    /** Orden de columnas: id, modelo, imei, fecha, hora, fechaModificacion, horaModificacion */
    @Query("""
        SELECT i.id, i.modelo, i.imei,
               i.fecha, i.hora,
               i.fechaModificacion, i.horaModificacion
        FROM Iphone i
        ORDER BY i.id DESC
    """)
    List<Object[]> findRegisterRowsRaw();

    /** Filtro por IMEI (contiene) + rango sobre FECHA DE CREACIÓN */
    @Query("""
        SELECT i.id, i.modelo, i.imei,
               i.fecha, i.hora,
               i.fechaModificacion, i.horaModificacion
        FROM Iphone i
        WHERE (:imei IS NULL OR CONCAT('', i.imei) LIKE CONCAT('%', :imei, '%'))
          AND (:from IS NULL OR i.fecha >= :from)
          AND (:to   IS NULL OR i.fecha <= :to)
        ORDER BY i.id DESC
    """)
    List<Object[]> findRegisterRowsCreatedFiltered(@Param("imei") String imei,
                                                   @Param("from") LocalDate from,
                                                   @Param("to") LocalDate to);

    /** Filtro por IMEI (contiene) + rango sobre FECHA DE MODIFICACIÓN */
    @Query("""
        SELECT i.id, i.modelo, i.imei,
               i.fecha, i.hora,
               i.fechaModificacion, i.horaModificacion
        FROM Iphone i
        WHERE (:imei IS NULL OR CONCAT('', i.imei) LIKE CONCAT('%', :imei, '%'))
          AND (:from IS NULL OR i.fechaModificacion >= :from)
          AND (:to   IS NULL OR i.fechaModificacion <= :to)
        ORDER BY i.id DESC
    """)
    List<Object[]> findRegisterRowsLastFiltered(@Param("imei") String imei,
                                                @Param("from") LocalDate from,
                                                @Param("to") LocalDate to);
}
