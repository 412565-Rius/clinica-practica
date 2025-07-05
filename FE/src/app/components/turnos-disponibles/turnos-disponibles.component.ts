import { Component, Input, OnChanges, OnInit, SimpleChanges } from '@angular/core';
import { AltaTurnoComponent } from '../alta-turno/alta-turno.component';
import { TurnoService } from '../../services/turno.service';
import { FiltroTurnos, Turno } from '../../models/turno.model';
import { PacienteService } from '../../services/paciente.service';
import { EstudioService } from '../../services/estudio.service';
import { ExtractorService } from '../../services/extractor.service';
import { Paciente } from '../../models/paciente.model';
import { Estudio } from '../../models/estudio.model';
import { Extractor } from '../../models/extractor.model';

@Component({
    selector: 'app-turnos-disponibles',
    standalone: true,
    imports: [AltaTurnoComponent],
    templateUrl: './turnos-disponibles.component.html',
})
export class TurnosDisponiblesComponent implements OnInit{
   @Input() filtros: {
    paciente_id?: number;
    estudio_id?: number;
    extractor_id?: number;
   } = {};
   turnos: Turno[] = [];
   pacientes: Paciente[] = [];
   estudios: Estudio[] = [];
   extractores: Extractor[] = [];
   error: string = '';

  constructor(
    private pacienteSrv: PacienteService,
    private estudioSrv: EstudioService,
    private extractorSrv: ExtractorService,
    private tSrv: TurnoService
  ) {
    this.pacienteSrv.getPacientes().subscribe(resp => this.pacientes = resp);
    this.estudioSrv.getEstudios().subscribe(resp => this.estudios = resp);
    this.extractorSrv.getExtractores().subscribe(resp => this.extractores = resp);
  }
  
  ngOnInit(): void {
    this.cargarTurnos({});  
    console.log(this.turnos);
    
 }

 cargarTurnos(obj: FiltroTurnos) {
    //TODO: Obtener los turnos que solo tengan el status 'DISPONIBLE'
    this.tSrv.getAllTurnos().subscribe({
      next: (turnos) => {
        
        this.turnos = turnos.filter(turno => turno.status ==  "DISPONIBLE");
      },
      error: (error) => {
       console.error('Error al cargar reservas:', error);
         this.error = 'Error al cargar las reservas';
      }
    });
  }
}
