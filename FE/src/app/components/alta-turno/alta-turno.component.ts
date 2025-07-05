import { Component, Input } from '@angular/core';
import { Estudio } from '../../models/estudio.model';
import { Extractor } from '../../models/extractor.model';
import { Paciente } from '../../models/paciente.model';
import { Turno, FiltroTurnos } from '../../models/turno.model';
import { EstudioService } from '../../services/estudio.service';
import { ExtractorService } from '../../services/extractor.service';
import { PacienteService } from '../../services/paciente.service';
import { TurnoService } from '../../services/turno.service';

@Component({
  selector: 'app-alta-turno',
  standalone: true,
  imports: [],
  templateUrl: './alta-turno.component.html'
})
export class AltaTurnoComponent {
 @Input() filtros: {
    paciente_id?: number;
    estudio_id?: number;
    extractor_id?: number;
   } = {};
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
    this.cargarDatos({});  
 }

 cargarDatos(obj: FiltroTurnos) {
  this.cargarPacientes();
  this.cargarEstudios();
  this.cargarExtractores();
 }

 cargarPacientes(){
  this.pacienteSrv.getPacientes().subscribe({
   next: (pacientes) => {
    this.pacientes = pacientes;
   }   
  })
}

 cargarEstudios(){
  this.estudioSrv.getEstudios().subscribe({
   next: (estudios) => {
    this.estudios = estudios;
   }   
  })
 }

  cargarExtractores(){
  this.extractorSrv.getExtractores().subscribe({
   next: (extractor) => {
    this.extractores = extractor;
   }   
  })
 }
}
