package ar.edu.utn.frc.tup.piii.services;

import ar.edu.utn.frc.tup.piii.dtos.*;
import ar.edu.utn.frc.tup.piii.entities.*;
import ar.edu.utn.frc.tup.piii.repositories.DisponibilidadTurnosRepository;
import ar.edu.utn.frc.tup.piii.repositories.TurnoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
public class TurnoServiceTest {

    @MockitoSpyBean
    private TurnoService turnoService;

    @MockitoBean
    private TurnoRepository turnoRepository;

    @MockitoBean
    private ExtractorService extractorService;

    @MockitoBean
    private PacienteService pacienteService;

    @MockitoBean
    private EstudioService estudioService;

    @MockitoBean
    private DisponibilidadTurnosRepository disponibilidadTurnosRepository;

    @Test
    void createTurnoHappyPathTest() {
        // Setup test data
        NewTurnoDTO newTurnoDTO = NewTurnoDTO.builder()
                .pacienteId(1L)
                .extractorId(1L)
                .estudioId(1L)
                .fechaHora(LocalDateTime.of(2025, 6, 20, 8, 0))
                .observaciones("Test appointment")
                .build();

        PacienteDTO pacienteDTO = PacienteDTO.builder()
                .id(1L)
                .nombreCompleto("Test Patient")
                .build();

        ExtractorDTO extractorDTO = ExtractorDTO.builder()
                .id(1L)
                .nombreCompleto("Test Extractor")
                .matricula("EXT001")
                .build();

        EstudioDTO estudioDTO = EstudioDTO.builder()
                .id(1L)
                .nombreEstudio("Test Study")
                .build();

        // Mock service calls
        when(pacienteService.getPacienteById(1L)).thenReturn(pacienteDTO);
        when(extractorService.getExtractorById(1L)).thenReturn(extractorDTO);
        when(estudioService.getEstudioById(1L)).thenReturn(estudioDTO);
        when(turnoRepository.findTurnoEntitiesByPacienteId(1L)).thenReturn(new ArrayList<>());
        when(turnoRepository.findTurnoEntitiesByFechaHoraAndExtractorId(any(), any())).thenReturn(new ArrayList<>());

        TurnoEntity savedTurno = new TurnoEntity();
        savedTurno.setId(1L);
        savedTurno.setStatus(TurnoStatus.OCUPADO);
        when(turnoRepository.save(any())).thenReturn(savedTurno);

        // Execute test
        TurnoDTO result = turnoService.createTurno(newTurnoDTO);

        // Verify result
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(TurnoStatus.OCUPADO, result.getStatus());
    }

    @Test
    void createTurnoFailPacienteOrExtractorOrEstudioTest() {
        // Test that EntityNotFoundException is thrown when entities don't exist
        NewTurnoDTO newTurnoDTO = NewTurnoDTO.builder()
                .pacienteId(999L)
                .extractorId(1L)
                .estudioId(1L)
                .fechaHora(LocalDateTime.of(2025, 6, 20, 8, 0))
                .build();

        when(pacienteService.getPacienteById(999L)).thenThrow(new RuntimeException("Paciente not found"));

        assertThrows(RuntimeException.class, () -> turnoService.createTurno(newTurnoDTO));
    }

    @Test
    void createTurnoFailPacienteTieneTurnoMismoDiaTest() {
        // Setup test data
        NewTurnoDTO newTurnoDTO = NewTurnoDTO.builder()
                .pacienteId(1L)
                .extractorId(1L)
                .estudioId(1L)
                .fechaHora(LocalDateTime.of(2025, 6, 20, 8, 0))
                .build();

        // Mock existing turno for same patient on same day
        TurnoEntity existingTurno = new TurnoEntity();
        existingTurno.setFechaHora(LocalDateTime.of(2025, 6, 20, 9, 0));
        existingTurno.setStatus(TurnoStatus.OCUPADO);

        when(pacienteService.getPacienteById(1L)).thenReturn(new PacienteDTO());
        when(extractorService.getExtractorById(1L)).thenReturn(new ExtractorDTO());
        when(estudioService.getEstudioById(1L)).thenReturn(new EstudioDTO());
        when(turnoRepository.findTurnoEntitiesByPacienteId(1L)).thenReturn(List.of(existingTurno));

        assertThrows(ResponseStatusException.class, () -> turnoService.createTurno(newTurnoDTO));
    }

    @Test
    void createTurnoFailTurnoExtractorOcupadoTest() {
        // Setup test data
        NewTurnoDTO newTurnoDTO = NewTurnoDTO.builder()
                .pacienteId(1L)
                .extractorId(1L)
                .estudioId(1L)
                .fechaHora(LocalDateTime.of(2025, 6, 20, 8, 0))
                .build();

        // Mock existing occupied turno for same extractor at same time
        TurnoEntity existingTurno = new TurnoEntity();
        existingTurno.setFechaHora(LocalDateTime.of(2025, 6, 20, 8, 0));
        existingTurno.setStatus(TurnoStatus.OCUPADO);

        when(pacienteService.getPacienteById(1L)).thenReturn(new PacienteDTO());
        when(extractorService.getExtractorById(1L)).thenReturn(new ExtractorDTO());
        when(estudioService.getEstudioById(1L)).thenReturn(new EstudioDTO());
        when(turnoRepository.findTurnoEntitiesByPacienteId(1L)).thenReturn(new ArrayList<>());
        when(turnoRepository.findTurnoEntitiesByFechaHoraAndExtractorId(any(), any())).thenReturn(List.of(existingTurno));

        assertThrows(ResponseStatusException.class, () -> turnoService.createTurno(newTurnoDTO));
    }

    @Test
    void programarTurnosHappyPathTest() {
        // Setup test data
        LocalDate fecha = LocalDate.of(2025, 6, 20);

        ExtractorDTO extractorDTO = ExtractorDTO.builder()
                .id(1L)
                .nombreCompleto("Test Extractor")
                .matricula("EXT001")
                .build();

        DisponibilidadTurnosEntity disponibilidad = new DisponibilidadTurnosEntity();
        disponibilidad.setHoraInicio(LocalTime.of(8, 0));
        disponibilidad.setDuracionMinutos(15);

        TurnoEntity savedTurno = new TurnoEntity();
        savedTurno.setId(1L);
        savedTurno.setStatus(TurnoStatus.DISPONIBLE);

        when(turnoRepository.findTurnoEntitiesByFecha(fecha)).thenReturn(new ArrayList<>());
        when(extractorService.getAllExtractores()).thenReturn(List.of(extractorDTO));
        when(disponibilidadTurnosRepository.findAll()).thenReturn(List.of(disponibilidad));
        when(turnoRepository.save(any())).thenReturn(savedTurno);

        List<TurnoDTO> result = turnoService.programarTurnos(fecha);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(TurnoStatus.DISPONIBLE, result.get(0).getStatus());
    }

    @Test
    void programarTurnosFailDiaYaProgramado() {
        // Setup test data
        LocalDate fecha = LocalDate.of(2025, 6, 20);

        TurnoEntity existingTurno = new TurnoEntity();
        existingTurno.setId(1L);
        existingTurno.setFechaHora(LocalDateTime.of(2025, 6, 20, 8, 0));

        when(turnoRepository.findTurnoEntitiesByFecha(fecha)).thenReturn(List.of(existingTurno));

        assertThrows(ResponseStatusException.class, () -> turnoService.programarTurnos(fecha));
    }

    @Test
    void getAllTurnosByExtractor() {
        // Setup test data
        TurnoEntity turnoEntity = new TurnoEntity();
        turnoEntity.setId(1L);
        turnoEntity.setExtractor(new ExtractorEntity(1L, "EXT001", "Test Extractor"));

        when(turnoRepository.findTurnoEntitiesByExtractorId(1L)).thenReturn(List.of(turnoEntity));

        List<TurnoDTO> result = turnoService.getAllTurnosByExtractor(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
    }

    @Test
    void getAllTurnosByPaciente() {
        // Setup test data
        TurnoEntity turnoEntity = new TurnoEntity();
        turnoEntity.setId(1L);
        turnoEntity.setPaciente(new PacienteEntity(1L, "Test Patient", LocalDate.now()));

        when(turnoRepository.findTurnoEntitiesByPacienteId(1L)).thenReturn(List.of(turnoEntity));

        List<TurnoDTO> result = turnoService.getAllTurnosByPaciente(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
    }

    @Test
    void getAllTurnosByEstudio() {
        // Setup test data
        TurnoEntity turnoEntity = new TurnoEntity();
        turnoEntity.setId(1L);
        turnoEntity.setEstudio(new EstudioEntity(1L, "Test Study", "Description"));

        when(turnoRepository.findTurnoEntitiesByEstudioId(1L)).thenReturn(List.of(turnoEntity));

        List<TurnoDTO> result = turnoService.getAllTurnosByEstudio(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
    }

    @Test
    void getAllTurnosByFechaHora() {
        // Setup test data
        LocalDateTime fechaHora = LocalDateTime.of(2025, 6, 20, 8, 0);
        TurnoEntity turnoEntity = new TurnoEntity();
        turnoEntity.setId(1L);
        turnoEntity.setFechaHora(fechaHora);

        when(turnoRepository.findTurnoEntitiesByFechaHora(fechaHora)).thenReturn(List.of(turnoEntity));

        List<TurnoDTO> result = turnoService.getAllTurnosByFechaHora(fechaHora);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
    }

    @Test
    void getAllTurnos() {
        ExtractorEntity extractorEntity = new ExtractorEntity(1L, "Extractor1", "abcde");

        LocalDate localDate = LocalDate.now();

        PacienteEntity pacienteEntity = new PacienteEntity(1L, "Paciente1",localDate);
        EstudioEntity estudioEntity = new EstudioEntity(1L, "Estudio1", "Descripcion1");

        LocalDateTime localDateTime = LocalDateTime.now();
        TurnoEntity turnoEntity = new TurnoEntity();
        turnoEntity.setId(1L);
        turnoEntity.setFechaHora(localDateTime);
        turnoEntity.setExtractor(extractorEntity);
        turnoEntity.setPaciente(pacienteEntity);
        turnoEntity.setEstudio(estudioEntity);
        turnoEntity.setObservaciones("Observacion1");

        when(turnoRepository.findAll()).thenReturn(List.of(turnoEntity));

        List<TurnoDTO> result = turnoService.getAllTurnos();

        assertEquals(1, result.size());
        TurnoDTO turnoDTO = result.get(0);
        assertEquals(1L, turnoDTO.getId());
        assertEquals(localDateTime, turnoDTO.getFechaHora());
        assertEquals("abcde", turnoDTO.getExtractor().getMatricula());
        assertEquals("Paciente1", turnoDTO.getPaciente().getNombreCompleto());
        assertEquals("Estudio1", turnoDTO.getEstudio().getNombreEstudio());
    }


}
