package ar.edu.utn.frc.tup.piii.services;

import ar.edu.utn.frc.tup.piii.dtos.*;
import ar.edu.utn.frc.tup.piii.entities.*;
import ar.edu.utn.frc.tup.piii.repositories.DisponibilidadTurnosRepository;
import ar.edu.utn.frc.tup.piii.repositories.TurnoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.Null;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
        PacienteDTO pacienteDTO = pacienteService.getPacienteById(newTurnoDTO.getPacienteId());
        ExtractorDTO extractorDTO = extractorService.getExtractorById(newTurnoDTO.getExtractorId());
        EstudioDTO estudioDTO =  estudioService.getEstudioById(newTurnoDTO.getEstudioId());
        if(pacienteDTO==null || extractorDTO ==null || estudioDTO == null ){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Extractor, Paciente o Estudio no existen");
        }
        List<TurnoDTO> turnoDTOList= getAllTurnosByFecha(newTurnoDTO.getFechaHora().toLocalDate());
        if (!turnoDTOList.isEmpty()) {
            for (TurnoDTO turno : turnoDTOList){
                if(turno.getPaciente().getId().equals(newTurnoDTO.getPacienteId())){
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "El paciente ya tiene un turno agendado para el día indicado");
                }
                //Todo los turnos de un dia se asignan a un extractor,
                if(turno.getExtractor().getId().equals(newTurnoDTO.getExtractorId())){
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Ya existe un turno para el extractor en esa fecha y hora");
                }
                if(!turno.getStatus().equals(TurnoStatus.DISPONIBLE)){
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "No hay turnos disponibles en ese horario para ese extractor");
                }
            }
        }
        TurnoDTO turno = new TurnoDTO();
        turno.setPaciente(pacienteDTO);
        turno.setEstudio(estudioDTO);
        turno.setExtractor(extractorDTO);
        turno.setFechaHora(newTurnoDTO.getFechaHora());
        turno.setStatus(TurnoStatus.OCUPADO);
        turno.setObservaciones(newTurnoDTO.getObservaciones());

        TurnoEntity turnoentity = modelMapper.map(turno, TurnoEntity.class);
        TurnoEntity turnoSaved = turnoRepository.save(turnoentity);
        return modelMapper.map(turnoSaved, TurnoDTO.class);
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
        List<TurnoDTO> turnoDTOList = getAllTurnosByFecha(fecha);
        if (!turnoDTOList.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Los turnos ya están programados para la fecha indicada");
        }
        List<DisponibilidadTurnosEntity> disponibilidades = disponibilidadTurnosRepository.findAll();
        List<ExtractorDTO> extractorDTOS = extractorService.getAllExtractores();
        List<TurnoDTO> turnoList1 = new ArrayList<>();
        for(ExtractorDTO extractorDTO: extractorDTOS){
            ExtractorEntity extractorEntity = modelMapper.map(extractorDTO, ExtractorEntity.class);
            for (DisponibilidadTurnosEntity disponibilidad : disponibilidades) {
                LocalTime time7am = LocalTime.of(6, 59, 0);
                LocalTime time10am = LocalTime.of(10, 44, 0);
                if (disponibilidad.getHoraInicio().isAfter(time7am) && disponibilidad.getHoraInicio().isBefore(time10am)) {
                    TurnoEntity turno = new TurnoEntity();
                    turno.setExtractor(extractorEntity);
                    LocalDateTime fechaHora = disponibilidad.getHoraInicio().atDate(fecha);
                    turno.setFechaHora(fechaHora);
                    turno.setStatus(TurnoStatus.DISPONIBLE);
                    TurnoEntity turnoSaved = turnoRepository.save(turno);
                    TurnoDTO turnoDTO1 = modelMapper.map(turnoSaved, TurnoDTO.class);
                    turnoList1.add(turnoDTO1);
                }
            }
        }
        return turnoList1;
        }
}
