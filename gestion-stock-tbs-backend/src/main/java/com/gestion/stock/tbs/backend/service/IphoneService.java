package com.gestion.stock.tbs.backend.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.gestion.stock.tbs.backend.Enum.Condicion;
import com.gestion.stock.tbs.backend.Enum.Estado;
import com.gestion.stock.tbs.backend.entity.Iphone;
import com.gestion.stock.tbs.backend.exception.ResourceNotFoundException;
import com.gestion.stock.tbs.backend.repository.IphoneRepository;

@Service
public class IphoneService {

    @Autowired
    private IphoneRepository iphoneRepository;

    // ===== existentes =====
    public List<Iphone> getAllIphones(Estado estado, Condicion condicion, String search) {
        return iphoneRepository.findByOptionalFilters(estado, condicion, search);
    }

    public Iphone createIphone(Iphone iphone) {
        iphone.setFecha(LocalDate.now());
        iphone.setHora(LocalTime.now());
        return iphoneRepository.save(iphone);
    }

    public Optional<Iphone> getIphoneById(Long id) {
        return iphoneRepository.findById(id);
    }

    public Iphone updateIphone(Long id, Iphone iphoneRequest) {
        Iphone iphone = iphoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El equipo seleccionado no se puede actualizar porque no existe"));

        // Se actualizan solo los campos que vienen en la petición
        iphone.setImei(iphoneRequest.getImei());
        iphone.setModelo(iphoneRequest.getModelo());
        iphone.setColor(iphoneRequest.getColor());
        iphone.setCapacidad(iphoneRequest.getCapacidad());
        iphone.setCondicion(iphoneRequest.getCondicion());
        iphone.setBateria(iphoneRequest.getBateria());
        iphone.setPrecio(iphoneRequest.getPrecio());
        iphone.setDetalles(iphoneRequest.getDetalles());
        iphone.setEstado(iphoneRequest.getEstado());

        // 👇 Marca FECHA/HORA de modificación siempre que se edita
        iphone.setFechaModificacion(LocalDate.now());
        iphone.setHoraModificacion(LocalTime.now());

        return iphoneRepository.save(iphone);
    }

    public void deleteIphone(Long id) {
        Iphone iphone = iphoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el iPhone con id: " + id));
        iphoneRepository.delete(iphone);
    }

    // ===== nuevos: para la página Register (sin DTOs) =====

    /** Lista liviana para Register: id, modelo, imei, (fecha/hora) creación y (fecha/hora) modificación. */
    public List<Map<String, Object>> getRegisterRows() {
        List<Object[]> raw = iphoneRepository.findRegisterRowsRaw();
        return mapRegisterRows(raw);
    }

    /**
     * Búsqueda con filtros para Register.
     * @param imei  filtro "contiene" (opcional)
     * @param field "created" -> filtra por fecha de creación | "last" -> por fecha de modificación (default)
     * @param from  fecha desde (LocalDate) opcional
     * @param to    fecha hasta (LocalDate) opcional
     */
    public List<Map<String, Object>> getRegisterRowsFiltered(String imei, String field,
                                                             LocalDate from, LocalDate to) {
        String f = (field == null) ? "last" : field.trim().toLowerCase();

        List<Object[]> raw;
        if ("created".equals(f)) {
            raw = iphoneRepository.findRegisterRowsCreatedFiltered(
                    normalize(imei), from, to
            );
        } else {
            raw = iphoneRepository.findRegisterRowsLastFiltered(
                    normalize(imei), from, to
            );
        }
        return mapRegisterRows(raw);
    }

    // ===== helpers =====

    private static String normalize(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    /**
     * Mapea filas crudas (Object[]) a Map<String,Object> sin DTO.
     * Orden esperado: 0:id, 1:modelo, 2:imei, 3:fecha, 4:hora, 5:fechaMod, 6:horaMod
     */
    private static List<Map<String, Object>> mapRegisterRows(List<Object[]> raw) {
        return raw.stream().map(arr -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id",                 arr[0]);
            m.put("modelo",             arr[1]);
            m.put("imei",               arr[2]);
            m.put("fecha",              arr[3]); // creación (LocalDate)
            m.put("hora",               arr[4]); // creación (LocalTime)
            m.put("fecha_Modificacion",  arr[5]); // modificación (LocalDate)
            m.put("hora_Modificacion",   arr[6]); // modificación (LocalTime)
            return m;
        }).collect(Collectors.toList());
    }
}
