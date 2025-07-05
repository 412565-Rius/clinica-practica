package ar.edu.utn.frc.tup.piii.services;

import ar.edu.utn.frc.tup.piii.dtos.*;
import ar.edu.utn.frc.tup.piii.entities.*;
import ar.edu.utn.frc.tup.piii.repositories.DisponibilidadTurnosRepository;
import ar.edu.utn.frc.tup.piii.repositories.TurnoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TurnoServiceImpl implements TurnoService {

    private final TurnoRepository turnoRepository;

    private final ModelMapper modelMapper;

    private final ExtractorService extractorService;

    private final PacienteService pacienteService;

    private final EstudioService estudioService;

    private final DisponibilidadTurnosRepository disponibilidadTurnosRepository;


    @Override
    public TurnoDTO createTurno(NewTurnoDTO newTurnoDTO) {
        // TODO: Implementar la lógica para agendar un turno

        ExtractorDTO extractorDTO = extractorService.getExtractorById(newTurnoDTO.getExtractorId());
        if (extractorDTO == null) {
            throw new EntityNotFoundException();
        }

        PacienteDTO pacienteDTO = pacienteService.getPacienteById(newTurnoDTO.getPacienteId());
        if (pacienteDTO == null) {
            throw new EntityNotFoundException();
        }

        TurnoEntity turnoEntity = new TurnoEntity();
        turnoEntity.setExtractor(modelMapper.map(extractorDTO, ExtractorEntity.class));
        turnoEntity.setPaciente(modelMapper.map(pacienteDTO, PacienteEntity.class));
        turnoEntity.setFechaHora(newTurnoDTO.getFechaHora());
        turnoEntity.setObservaciones(newTurnoDTO.getObservaciones());

        turnoEntity = turnoRepository.save(turnoEntity);
        return modelMapper.map(turnoEntity, TurnoDTO.class);
    }

    @Override
    public List<TurnoDTO> getAllTurnosByExtractor(Long extractorId) {
        List<TurnoEntity> turnoEntities = turnoRepository.findTurnoEntitiesByExtractorId(extractorId);
        return modelMapper.map(turnoEntities, new TypeToken<List<TurnoDTO>>() {}.getType());
    }

    @Override
    public List<TurnoDTO> getAllTurnosByPaciente(Long pacienteId) {
        List<TurnoEntity> turnoEntities = turnoRepository.findTurnoEntitiesByPacienteId(pacienteId);
        return modelMapper.map(turnoEntities, new TypeToken<List<TurnoDTO>>() {}.getType());
    }

    @Override
    public List<TurnoDTO> getAllTurnosByEstudio(Long estudioId) {
        List<TurnoEntity> turnoEntities = turnoRepository.findTurnoEntitiesByEstudioId(estudioId);
        return modelMapper.map(turnoEntities, new TypeToken<List<TurnoDTO>>() {}.getType());
    }

    @Override
    public List<TurnoDTO> getAllTurnosByFecha(LocalDate fecha) {
        List<TurnoEntity> turnoEntities = turnoRepository.findTurnoEntitiesByFecha(fecha);
        return modelMapper.map(turnoEntities, new TypeToken<List<TurnoDTO>>() {}.getType());
    }

    @Override
    public List<TurnoDTO> getAllTurnos() {
        List<TurnoEntity> turnoEntities = turnoRepository.findAll();
        return modelMapper.map(turnoEntities, new TypeToken<List<TurnoDTO>>() {}.getType());
    }

    /*
        HELP:
        * Para componer LocalDateTime a partir de LocalDate y LocalTime, se puede usar el metodo atDate() de LocalTime.
          Ejemplo: LocalDateTime fechaHora = disponibilidad.getHoraInicio().atDate(fecha);
        * Se puede obtener la lista de intervalos de turnos desde la base de datos usando el repositorio DisponibilidadTurnosRepository.
          Ejemplo: List<DisponibilidadTurnosEntity> disponibilidades = disponibilidadTurnosRepository.findAll();
     */
    @Override
    public List<TurnoDTO> programarTurnos(LocalDate fecha) {
        // TODO: Implementar la lógica para programar turnos
        List<TurnoEntity> ListTurno = turnoRepository.findTurnoEntitiesByFecha(fecha);
        if (ListTurno.isEmpty()){
            List<DisponibilidadTurnosEntity> disponibilidades = disponibilidadTurnosRepository.findAll();
            List<TurnoDTO> turnosGenerados = new ArrayList<>();

            List<ExtractorDTO> extractoresDTOs = extractorService.getAllExtractores();
            for(ExtractorDTO extractorDTO :extractoresDTOs ) {
                ExtractorEntity extractorEntity = modelMapper.map(extractorDTO, ExtractorEntity.class);
                for (DisponibilidadTurnosEntity disponibilidad : disponibilidades) {
                    LocalDateTime fechaHora = disponibilidad.getHoraInicio().atDate(fecha);
                    TurnoEntity turno = new TurnoEntity();
                    turno.setFechaHora(fechaHora);
                    turno.setStatus(TurnoStatus.DISPONIBLE);
                    turno.setExtractor(extractorEntity);
                    turno = turnoRepository.save(turno);
                    turnosGenerados.add(modelMapper.map(turno, TurnoDTO.class));
                }
            }
            return turnosGenerados;
        }
        else  {
            throw new ResponseStatusException(HttpStatusCode.valueOf(400), "se detecto un error inesperado");
        }

    }
}
