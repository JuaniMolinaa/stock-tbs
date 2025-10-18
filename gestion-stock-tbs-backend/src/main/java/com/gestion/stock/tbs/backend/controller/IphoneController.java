package com.gestion.stock.tbs.backend.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat; // 👈 new
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gestion.stock.tbs.backend.Enum.Condicion;
import com.gestion.stock.tbs.backend.Enum.Estado;
import com.gestion.stock.tbs.backend.entity.Iphone;
import com.gestion.stock.tbs.backend.service.IphoneService;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api")
public class IphoneController {

    @Autowired
    private IphoneService iphoneService;

    // ===== EXISTENTES =====
    @GetMapping("/iphones")
    public List<Iphone> listarIphones(
            @RequestParam(required = false) Estado estado,
            @RequestParam(required = false) Condicion condicion,
            @RequestParam(required = false) String search) {
        return iphoneService.getAllIphones(estado, condicion, search);
    }

    @PostMapping("/iphones")
    public Iphone guardarIphone(@RequestBody Iphone iphone) {
        return iphoneService.createIphone(iphone);
    }

    @GetMapping("/iphones/{id}")
    public Optional<Iphone> buscarIphonePorId(@PathVariable Long id) {
        return iphoneService.getIphoneById(id);
    }

    @PutMapping("/iphones/{id}")
    public ResponseEntity<Iphone> actualizarIphone(@PathVariable Long id, @RequestBody Iphone iphoneRequest) {
        Iphone iphoneActualizado = iphoneService.updateIphone(id, iphoneRequest);
        return ResponseEntity.ok(iphoneActualizado);
    }

    @DeleteMapping("/iphones/{id}")
    public ResponseEntity<Void> eliminarIphone(@PathVariable Long id) {
        iphoneService.deleteIphone(id);
        return ResponseEntity.noContent().build();
    }

    // ===== NUEVOS: para la página Register =====

    /** Lista liviana para Register: id, modelo, imei, (fecha/hora) creación y (fecha/hora) modificación. */
    @GetMapping("/iphones/register")
    public List<Map<String, Object>> getRegister() {
        return iphoneService.getRegisterRows();
    }

    /**
     * Búsqueda con filtros para Register.
     * Ejemplo:
     * /api/iphones/register/search?imei=123&field=last&from=2025-10-01&to=2025-10-31
     * field: "created" (filtra por fecha de creación) | "last" (modificación) — default "last"
     */
    @GetMapping("/iphones/register/search")
    public List<Map<String, Object>> getRegisterFiltered(
            @RequestParam(required = false) String imei,
            @RequestParam(required = false, defaultValue = "last") String field,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return iphoneService.getRegisterRowsFiltered(imei, field, from, to);
    }
}
