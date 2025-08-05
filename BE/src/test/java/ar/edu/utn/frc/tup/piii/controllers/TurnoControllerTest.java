package ar.edu.utn.frc.tup.piii.controllers;

import ar.edu.utn.frc.tup.piii.dtos.TurnoDTO;
import ar.edu.utn.frc.tup.piii.dtos.TurnoStatus;
import ar.edu.utn.frc.tup.piii.dtos.PacienteDTO;
import ar.edu.utn.frc.tup.piii.dtos.EstudioDTO;
import ar.edu.utn.frc.tup.piii.dtos.ExtractorDTO;
import ar.edu.utn.frc.tup.piii.services.TurnoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.fail;

@SpringBootTest
@AutoConfigureMockMvc
class TurnoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TurnoService turnoService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getTurnosTest() throws Exception {
        // Test getting all turnos without filters
        TurnoDTO turno1 = createSampleTurno(1L);
        TurnoDTO turno2 = createSampleTurno(2L);
        List<TurnoDTO> turnos = Arrays.asList(turno1, turno2);

        when(turnoService.getAllTurnos()).thenReturn(turnos);

        mockMvc.perform(get("/api/v1/turnos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void getTurnosByEstudioTest() throws Exception {
        // Test filtering by estudio_id
        TurnoDTO turno = createSampleTurno(1L);
        List<TurnoDTO> turnos = Arrays.asList(turno);

        when(turnoService.getAllTurnosByEstudio(1L)).thenReturn(turnos);

        mockMvc.perform(get("/api/v1/turnos").param("estudio_id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void getTurnosByExtractorTest() throws Exception {
        // Test filtering by extractor_id
        TurnoDTO turno = createSampleTurno(1L);
        List<TurnoDTO> turnos = Arrays.asList(turno);

        when(turnoService.getAllTurnosByExtractor(1L)).thenReturn(turnos);

        mockMvc.perform(get("/api/v1/turnos").param("extractor_id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void getTurnosByFechaHoraTest() throws Exception {
        // Test filtering by fecha_hora
        TurnoDTO turno = createSampleTurno(1L);
        List<TurnoDTO> turnos = Arrays.asList(turno);
        LocalDateTime fechaHora = LocalDateTime.of(2025, 6, 20, 8, 0);

        when(turnoService.getAllTurnosByFechaHora(fechaHora)).thenReturn(turnos);

        mockMvc.perform(get("/api/v1/turnos").param("fecha_hora", "2025-06-20T08:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void getTurnosByPacienteTest() throws Exception {
        // Test filtering by paciente_id
        TurnoDTO turno = createSampleTurno(1L);
        List<TurnoDTO> turnos = Arrays.asList(turno);

        when(turnoService.getAllTurnosByPaciente(1L)).thenReturn(turnos);

        mockMvc.perform(get("/api/v1/turnos").param("paciente_id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void createNewTurnoTest() throws Exception {
        // Test creating a new turno
        TurnoDTO expectedTurno = createSampleTurno(1L);

        when(turnoService.createTurno(any())).thenReturn(expectedTurno);

        String requestBody = """
            {
                "fechaHora": "2025-06-20T08:00:00",
                "observaciones": "Test appointment",
                "paciente_id": 1,
                "estudio_id": 1,
                "extractor_id": 1
            }
            """;

        mockMvc.perform(put("/api/v1/turnos")
                .contentType("application/json")
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("OCUPADO"));
    }

    @Test
    void testMultipleParametersError() throws Exception {
        // Test that providing multiple parameters returns error
        mockMvc.perform(get("/api/v1/turnos")
                .param("estudio_id", "1")
                .param("paciente_id", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{\"error\": \"Solo se puede filtrar por un campo a la vez\"}"));
    }

    @Test
    void programarTurnosTest() throws Exception {
        // Test programming available turnos for a date
        TurnoDTO availableTurno = createSampleTurno(1L);
        availableTurno.setStatus(TurnoStatus.DISPONIBLE);
        availableTurno.setPaciente(null);
        availableTurno.setEstudio(null);

        List<TurnoDTO> turnos = Arrays.asList(availableTurno);

        when(turnoService.programarTurnos(any(LocalDate.class))).thenReturn(turnos);

        mockMvc.perform(post("/api/v1/turnos/programar")
                .param("fecha", "2025-06-20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("DISPONIBLE"));
    }

    private TurnoDTO createSampleTurno(Long id) {
        PacienteDTO paciente = PacienteDTO.builder()
                .id(1L)
                .nombreCompleto("Pedro González")
                .build();

        EstudioDTO estudio = EstudioDTO.builder()
                .id(1L)
                .nombreEstudio("Análisis de Sangre")
                .build();

        ExtractorDTO extractor = ExtractorDTO.builder()
                .id(1L)
                .nombreCompleto("Laura Pérez")
                .build();

        return TurnoDTO.builder()
                .id(id)
                .paciente(paciente)
                .estudio(estudio)
                .extractor(extractor)
                .fechaHora(LocalDateTime.of(2025, 6, 20, 8, 0))
                .status(TurnoStatus.OCUPADO)
                .observaciones("Ayuno completo")
                .build();
    }
}