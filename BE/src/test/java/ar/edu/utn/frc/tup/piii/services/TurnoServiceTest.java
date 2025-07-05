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

import static org.junit.jupiter.api.Assertions.fail;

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

        TurnoEntity turnoEntity = new TurnoEntity();
        turnoEntity.setId(1L);
        turnoEntity.setFechaHora(LocalDateTime.now());
        turnoEntity.setExtractor(extractorEntity);
        turnoEntity.setPaciente(pacienteEntity);
        turnoEntity.setEstudio(estudioEntity);
        turnoEntity.setObservaciones("Observacion1");

        
        //        Encuesta encuesta = new Encuesta();
//        encuesta.setId(1L);
//        encuesta.setTitulo("Encuesta 1");
//        encuesta.setPreguntas(List.of(new Pregunta(), new Pregunta()));
//
//        when(encuestaRepository.findAll()).thenReturn(List.of(encuesta));
//
//        List<EncuestaDTO> result = encuestaService.getAllSurveysWithoutQuestions();
//
//        assertEquals(1, result.size());
//        EncuestaDTO dto = result.get(0);
//        assertEquals(1L, dto.getId());
//        assertEquals("Encuesta 1", dto.getTitulo());
//        assertEquals(2, dto.getCantidadPreguntas());
    }


}
