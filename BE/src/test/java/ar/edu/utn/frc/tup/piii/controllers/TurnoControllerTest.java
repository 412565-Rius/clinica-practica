package ar.edu.utn.frc.tup.piii.controllers;

import ar.edu.utn.frc.tup.piii.dtos.TurnoDTO;
import ar.edu.utn.frc.tup.piii.services.TurnoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.when;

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
        when(turnoService.getAllTurnos()).thenReturn(List.of(TurnoDTO.builder()
//                        .paciente("nombreCompleto")
//                        .id(1L)
//                        .estudio("sangre")
//                        .extractor("Exequiel").build()));
        //this.mockMvc
                //.perform(get("/api/v1"))


        fail("No test implemented yet");
    }

    @Test
    void getTurnosByEstudioTest() throws Exception {
        fail("No test implemented yet");
    }

    @Test
    void getTurnosByExtractorTest() throws Exception {
        fail("No test implemented yet");
    }

    @Test
    void getTurnosByFechaHoraTest() throws Exception {
        fail("No test implemented yet");
    }

    @Test
    void getTurnosByPacienteTest() throws Exception {
        fail("No test implemented yet");
    }

    @Test
    void createNewTurnoTest() throws Exception {
        fail("No test implemented yet");
    }

    @Test
    void programarTurnosTest() throws Exception {
        fail("No test implemented yet");
    }
}