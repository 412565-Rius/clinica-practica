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
        // Validate that the entities exist
        PacienteDTO pacienteDTO = pacienteService.getPacienteById(newTurnoDTO.getPacienteId());
        ExtractorDTO extractorDTO = extractorService.getExtractorById(newTurnoDTO.getExtractorId());
        EstudioDTO estudioDTO = estudioService.getEstudioById(newTurnoDTO.getEstudioId());

        // Business rule validation: Patient can only have 1 appointment per day
        List<TurnoEntity> pacienteTurnos = turnoRepository.findTurnoEntitiesByPacienteId(newTurnoDTO.getPacienteId());
        LocalDate appointmentDate = newTurnoDTO.getFechaHora().toLocalDate();

        boolean pacienteHasTurnoSameDay = pacienteTurnos.stream()
            .anyMatch(turno -> turno.getFechaHora().toLocalDate().equals(appointmentDate) &&
                      turno.getStatus() == TurnoStatus.OCUPADO);

        if (pacienteHasTurnoSameDay) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "El paciente ya tiene un turno programado para este día");
        }

        // Business rule validation: Extractor can only attend one patient per time slot
        List<TurnoEntity> extractorTurnos = turnoRepository.findTurnoEntitiesByFechaHoraAndExtractorId(
            newTurnoDTO.getFechaHora(), newTurnoDTO.getExtractorId());

        boolean extractorOccupied = extractorTurnos.stream()
            .anyMatch(turno -> turno.getStatus() == TurnoStatus.OCUPADO);

        if (extractorOccupied) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "El extractor ya tiene un turno ocupado en este horario");
        }

        // Map DTOs to entities
        PacienteEntity pacienteEntity = modelMapper.map(pacienteDTO, PacienteEntity.class);
        ExtractorEntity extractorEntity = modelMapper.map(extractorDTO, ExtractorEntity.class);
        EstudioEntity estudioEntity = modelMapper.map(estudioDTO, EstudioEntity.class);

        // Create new turno entity
        TurnoEntity turnoEntity = new TurnoEntity();
        turnoEntity.setPaciente(pacienteEntity);
        turnoEntity.setExtractor(extractorEntity);
        turnoEntity.setEstudio(estudioEntity);
        turnoEntity.setFechaHora(newTurnoDTO.getFechaHora());
        turnoEntity.setObservaciones(newTurnoDTO.getObservaciones());
        turnoEntity.setStatus(TurnoStatus.OCUPADO); // Set status as OCUPADO when creating a new appointment

        // Save and return
        TurnoEntity savedTurno = turnoRepository.save(turnoEntity);
        return modelMapper.map(savedTurno, TurnoDTO.class);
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
    public List<TurnoDTO> getAllTurnosByFechaHora(LocalDateTime fechaHora) {
        List<TurnoEntity> turnoEntities = turnoRepository.findTurnoEntitiesByFechaHora(fechaHora);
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
        List<DisponibilidadTurnosEntity> disponibilidadTurnosEntities = disponibilidadTurnosRepository.findAll();
        List<ExtractorDTO> extractorDTOList = extractorService.getAllExtractores();
        List<TurnoEntity> turnoEntities = turnoRepository.findTurnoEntitiesByFecha(fecha);
        List<TurnoDTO> turnoDTOS = new ArrayList<>();

        // Business rule: Cannot program a day that already has appointments
        if(!turnoEntities.isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Ya existen turnos programados para esta fecha");
        }

        // Create available appointments for all extractors and time slots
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

        return turnoDTOS;
    }
}