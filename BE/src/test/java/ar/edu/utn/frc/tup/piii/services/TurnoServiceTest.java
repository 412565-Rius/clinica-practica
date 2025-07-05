package ar.edu.utn.frc.tup.piii.services;

import ar.edu.utn.frc.tup.piii.dtos.NewTurnoDTO;
import ar.edu.utn.frc.tup.piii.dtos.PacienteDTO;
import ar.edu.utn.frc.tup.piii.dtos.TurnoDTO;
import ar.edu.utn.frc.tup.piii.entities.EstudioEntity;
import ar.edu.utn.frc.tup.piii.entities.ExtractorEntity;
import ar.edu.utn.frc.tup.piii.entities.PacienteEntity;
import ar.edu.utn.frc.tup.piii.entities.TurnoEntity;
import ar.edu.utn.frc.tup.piii.repositories.DisponibilidadTurnosRepository;
import ar.edu.utn.frc.tup.piii.repositories.TurnoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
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
        fail("No test implemented yet");
    }

    @Test
    void createTurnoFailPacienteOrExtractorOrEstudioTest() {
        fail("No test implemented yet");
    }

    @Test
    void createTurnoFailPacienteTieneTurnoMismoDiaTest() {
        fail("No test implemented yet");
    }

    @Test
    void createTurnoFailTurnoExtractorOcupadoTest() {
        fail("No test implemented yet");
    }

    @Test
    void programarTurnosHappyPathTest() {
        fail("No test implemented yet");
    }

    @Test
    void programarTurnosFailDiaYaProgramado() {
        fail("No test implemented yet");
    }

    @Test
    void getAllTurnosByExtractor() {

    }

    @Test
    void getAllTurnosByPaciente() {

    }

    @Test
    void getAllTurnosByEstudio() {

    }

    @Test
    void getAllTurnosByFechaHora() {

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
