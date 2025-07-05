package ar.edu.utn.frc.tup.piii.services;

import ar.edu.utn.frc.tup.piii.dtos.*;
import ar.edu.utn.frc.tup.piii.entities.*;
import ar.edu.utn.frc.tup.piii.repositories.DisponibilidadTurnosRepository;
import ar.edu.utn.frc.tup.piii.repositories.TurnoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.hibernate.validator.internal.constraintvalidators.bv.PatternValidator;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.format.datetime.DateFormatter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TurnoServiceImpl implements TurnoService {

    private final TurnoRepository turnoRepository;

    private final ModelMapper modelMapper;

    private final ExtractorService extractorService;

    private final PacienteService pacienteService;

    private final EstudioService estudioService;

    private final DisponibilidadTurnosRepository disponibilidadTurnosRepository;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Override
    public TurnoDTO createTurno(NewTurnoDTO newTurnoDTO) {
        // TODO: Implementar la lógica para agendar un turno
        List<TurnoEntity> turnoEntities = turnoRepository.findTurnoEntitiesByFecha(newTurnoDTO.getFechaHora().toLocalDate());
        TurnoEntity newTurno = new TurnoEntity();
        if(turnoEntities.isEmpty()){

        PacienteDTO pacienteDTO = pacienteService.getPacienteById(newTurnoDTO.getPacienteId());
        ExtractorDTO extractorDTO = extractorService.getExtractorById(newTurnoDTO.getExtractorId());
        EstudioDTO estudioDTO = estudioService.getEstudioById(newTurnoDTO.getEstudioId());

        PacienteEntity pacienteEntity = modelMapper.map(pacienteDTO, PacienteEntity.class);
        ExtractorEntity extractorEntity = modelMapper.map(extractorDTO, ExtractorEntity.class);
        EstudioEntity estudioEntity = modelMapper.map(estudioDTO, EstudioEntity.class);

        LocalDateTime fechaHora = LocalDateTime.parse(newTurnoDTO.getFechaHora().toString(), DATE_TIME_FORMATTER);

        TurnoEntity turnoEntity = new TurnoEntity();
        turnoEntity.setPaciente(pacienteEntity);
        turnoEntity.setExtractor(extractorEntity);
        turnoEntity.setEstudio(estudioEntity);
        turnoEntity.setFechaHora(fechaHora);
        turnoEntity.setObservaciones(newTurnoDTO.getObservaciones());

        newTurno = turnoRepository.save(turnoEntity);
        }

        return modelMapper.map(newTurno, TurnoDTO.class);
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
        List<DisponibilidadTurnosEntity> disponibilidadTurnosEntities = disponibilidadTurnosRepository.findAll();
        List<ExtractorDTO> extractorDTOList = extractorService.getAllExtractores();
        List<TurnoEntity> turnoEntities = turnoRepository.findTurnoEntitiesByFecha(fecha);
        List<TurnoDTO> turnoDTOS = new ArrayList<>();

        if(turnoEntities.isEmpty()){

            for(ExtractorDTO extractorDTO: extractorDTOList){
                for(DisponibilidadTurnosEntity disponibilidadTurnosEntity: disponibilidadTurnosEntities){
                    TurnoEntity turnoEntity = new TurnoEntity();
                    turnoEntity.setStatus(TurnoStatus.DISPONIBLE);
                    turnoEntity.setPaciente(null);
                    turnoEntity.setEstudio(null);
                    turnoEntity.setObservaciones(null);
                    turnoEntity.setExtractor(modelMapper.map(extractorDTO, ExtractorEntity.class));
                    turnoEntity.setFechaHora(fecha.atTime(disponibilidadTurnosEntity.getHoraInicio()));

                    TurnoEntity turnoAgregado = turnoRepository.save(turnoEntity);

                    turnoDTOS.add(modelMapper.map(turnoAgregado, TurnoDTO.class));
                }
            }
        }

      return turnoDTOS;
    }
}