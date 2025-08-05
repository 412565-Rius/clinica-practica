import { Component, EventEmitter, Input, Output, OnChanges, SimpleChanges } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Estudio } from '../../models/estudio.model';
import { Extractor } from '../../models/extractor.model';
import { Paciente } from '../../models/paciente.model';
import { Turno, FiltroTurnos, TurnoInput } from '../../models/turno.model';
import { EstudioService } from '../../services/estudio.service';
import { ExtractorService } from '../../services/extractor.service';
import { PacienteService } from '../../services/paciente.service';
import { TurnoService } from '../../services/turno.service';

@Component({
  selector: 'app-alta-turno',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './alta-turno.component.html'
})
export class AltaTurnoComponent implements OnChanges {
  @Input() turnoSeleccionado: Turno | null = null; // Receive selected appointment
  @Output() turnoCreado = new EventEmitter<void>();
  @Output() cancelar = new EventEmitter<void>(); // Emit cancel event

   pacientes: Paciente[] = [];
   estudios: Estudio[] = [];
   extractores: Extractor[] = [];
   error: string = '';
   // No need to store turnoId - backend creates new appointments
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

  // Handle changes to @Input properties
  ngOnChanges(changes: SimpleChanges): void {
    if (changes['turnoSeleccionado'] && this.turnoSeleccionado) {
      this.prellenarFormulario();
    }
  }

  // Pre-fill form with selected appointment data
  prellenarFormulario(): void {
    if (this.turnoSeleccionado) {
      this.turno = {
        paciente_id: 0, // Will be selected by user
        estudio_id: 0,  // Will be selected by user
        extractor_id: this.turnoSeleccionado.extractor?.id || 0,
        fechaHora: this.turnoSeleccionado.fechaHora,
        observaciones: "",
      };
    }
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
    if (!this.validarFormulario()) {
      return;
    }

    console.log('Enviando turno:', this.turno); // Debug log

    this.turnoSrv.altaTurno(this.turno).subscribe({
      next: (response) => {
        console.log('Turno creado exitosamente:', response); // Debug log
        this.turnoCreado.emit();
        this.resetForm();
      },
      error: (error) => {
        console.error('Error al crear turno:', error);
        this.error = 'Error al crear el turno: ' + (error.error?.message || error.message);
      }
    });
  }

  validarFormulario(): boolean {
    if (!this.turno.paciente_id || this.turno.paciente_id === 0) {
      this.error = 'Debe seleccionar un paciente';
      return false;
    }
    if (!this.turno.estudio_id || this.turno.estudio_id === 0) {
      this.error = 'Debe seleccionar un estudio';
      return false;
    }
    if (!this.turno.extractor_id || this.turno.extractor_id === 0) {
      this.error = 'Debe seleccionar un extractor';
      return false;
    }
    if (!this.turno.fechaHora) {
      this.error = 'Debe seleccionar fecha y hora';
      return false;
    }
    this.error = '';
    return true;
  }

  onCancelar(): void {
    this.cancelar.emit();
    this.resetForm();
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