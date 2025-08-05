import { Component, Input, OnChanges, OnInit, SimpleChanges } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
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
    imports: [AltaTurnoComponent, FormsModule, DatePipe],
    templateUrl: './turnos-disponibles.component.html',
})
export class TurnosDisponiblesComponent implements OnInit{
   turnos: Turno[] = [];
   turnosFiltrados: Turno[] = [];
   pacientes: Paciente[] = [];
   estudios: Estudio[] = [];
   extractores: Extractor[] = [];
   error: string = '';

   // State management for form visibility
   mostrarFormulario: boolean = false;
   turnoSeleccionado: Turno | null = null;
   extractorFiltro: number = 0;

  constructor(
    private pacienteSrv: PacienteService,
    private estudioSrv: EstudioService,
    private extractorSrv: ExtractorService,
    private tSrv: TurnoService,
    private router: Router
  ) {
    this.pacienteSrv.getPacientes().subscribe(resp => this.pacientes = resp);
    this.estudioSrv.getEstudios().subscribe(resp => this.estudios = resp);
    this.extractorSrv.getExtractores().subscribe(resp => this.extractores = resp);
  }

  ngOnInit(): void {
    this.cargarTurnos({});
  }

  cargarTurnos(obj: FiltroTurnos) {
    //TODO: Obtener los turnos que solo tengan el status 'DISPONIBLE'
    this.tSrv.getAllTurnos().subscribe({
      next: (turnos) => {
        this.turnos = turnos.filter(turno => turno.status == "DISPONIBLE");
        this.aplicarFiltroExtractor();
      },
      error: (error) => {
       console.error('Error al cargar reservas:', error);
         this.error = 'Error al cargar las reservas';
      }
    });
  }

  // Filter appointments by extractor
  aplicarFiltroExtractor(): void {
    if (this.extractorFiltro === 0) {
      this.turnosFiltrados = [...this.turnos];
    } else {
      this.turnosFiltrados = this.turnos.filter(turno =>
        turno.extractor?.id === this.extractorFiltro
      );
    }
  }

  // Handle extractor filter change
  onExtractorChange(): void {
    this.aplicarFiltroExtractor();
  }

  // Handle appointment selection
  seleccionarTurno(turno: Turno): void {
    this.turnoSeleccionado = turno;
    this.mostrarFormulario = true;
  }

  // Handle form cancellation
  onCancelarFormulario(): void {
    this.mostrarFormulario = false;
    this.turnoSeleccionado = null;
  }

  // Handle successful appointment creation
  onTurnoCreado(): void {
    this.mostrarFormulario = false;
    this.turnoSeleccionado = null;
    // Redirect to occupied appointments list
    this.router.navigate(['/turnos']);
  }
}
