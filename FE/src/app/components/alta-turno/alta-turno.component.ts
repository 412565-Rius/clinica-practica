import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Estudio } from '../../models/estudio.model';
import { Extractor } from '../../models/extractor.model';
import { Paciente } from '../../models/paciente.model';
import { Turno, FiltroTurnos, TurnoInput } from '../../models/turno.model';
import { EstudioService } from '../../services/estudio.service';
import { ExtractorService } from '../../services/extractor.service';
import { PacienteService } from '../../services/paciente.service';
import { TurnoService } from '../../services/turno.service';
import { identifierName } from '@angular/compiler';

@Component({
  selector: 'app-alta-turno',
  standalone: true,
  imports: [],
  templateUrl: './alta-turno.component.html'
})
export class AltaTurnoComponent {
  @Output() turnoCreado = new EventEmitter<void>();
   pacientes: Paciente[] = [];
   estudios: Estudio[] = [];
   extractores: Extractor[] = [];
   error: string = '';
   turno: TurnoInput = {
    paciente_id: 0,
    estudio_id: 0,
    extractor_id: 0,
    fechaHora: "",
    observaciones: "",
   };

  constructor(
    private pacienteSrv: PacienteService,
    private estudioSrv: EstudioService,
    private extractorSrv: ExtractorService,
    private turnoSrv: TurnoService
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

  onSubmit(): void {
    console.log(this.turnoCreado);
    
    if (this.turno.fechaHora) {
      console.log(this.turno.fechaHora);
      
    }

   this.turnoSrv.altaTurno(this.turno).subscribe({
    next: () => {
      this.turnoCreado.emit();
      this.resetForm();
    }
   })    
  }

   resetForm(): void {
    this.turno = {
    paciente_id: 0,
    estudio_id: 0,
    extractor_id: 0,
    fechaHora: "",
    observaciones: "",
    };
  }
}