package ar.edu.utn.frc.tup.piii.controllers;

import ar.edu.utn.frc.tup.piii.dtos.NewTurnoDTO;
import ar.edu.utn.frc.tup.piii.dtos.TurnoDTO;
import ar.edu.utn.frc.tup.piii.services.TurnoService;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TurnoController {

    private final TurnoService turnoService;

    @GetMapping("/turnos")
    @CrossOrigin(origins = "http://localhost:4200")
    public ResponseEntity<?> getTurnos(
            @RequestParam(name = "estudio_id", required = false) Optional<Long> estudioId,
            @RequestParam(name = "extractor_id", required = false) Optional<Long> extractorId,
            @RequestParam(name = "paciente_id", required = false) Optional<Long> pacienteId,
            @RequestParam(name = "fecha_hora", required = false)
            @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
            Optional<LocalDateTime> fechaHora
    ) {
        // Validate that only one filter parameter is provided at a time
        int parameterCount = 0;
        if (estudioId.isPresent()) parameterCount++;
        if (extractorId.isPresent()) parameterCount++;
        if (pacienteId.isPresent()) parameterCount++;
        if (fechaHora.isPresent()) parameterCount++;

        if (parameterCount > 1) {
            return ResponseEntity.badRequest()
                .body("{\"error\": \"Solo se puede filtrar por un campo a la vez\"}");
        }

        // Apply filters based on priority: extractorId, pacienteId, fechaHora, estudioId
        if (extractorId.isPresent()) {
            return ResponseEntity.ok(turnoService.getAllTurnosByExtractor(extractorId.get()));
        } else if (pacienteId.isPresent()) {
            return ResponseEntity.ok(turnoService.getAllTurnosByPaciente(pacienteId.get()));
        } else if (fechaHora.isPresent()) {
            return ResponseEntity.ok(turnoService.getAllTurnosByFechaHora(fechaHora.get()));
        } else if (estudioId.isPresent()) {
            return ResponseEntity.ok(turnoService.getAllTurnosByEstudio(estudioId.get()));
        } else {
            // No parameters provided, return all turnos
            return ResponseEntity.ok(turnoService.getAllTurnos());
        }
    }

    @PutMapping("/turnos")
    @CrossOrigin(origins = "http://localhost:4200")
    public ResponseEntity<TurnoDTO> createNewTurno(@RequestBody NewTurnoDTO newTurnoDTO) {
        try {
            return ResponseEntity.ok(turnoService.createTurno(newTurnoDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/turnos/programar")
    @CrossOrigin(origins = "http://localhost:4200")
    public ResponseEntity<List<TurnoDTO>> programarTurnos(
            @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd") @RequestParam LocalDate fecha) {
        try {
            return ResponseEntity.ok(turnoService.programarTurnos(fecha));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
