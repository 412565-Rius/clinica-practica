import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AltaTurnoComponent } from '../alta-turno/alta-turno.component';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Turno } from '../../models/turno.model';
import { Extractor } from '../../models/extractor.model';
import { TurnoService } from '../../services/turno.service';
import { ExtractorService } from '../../services/extractor.service';

@Component({
  selector: 'app-turnos-disponibles',
  standalone: true,
  imports: [CommonModule, FormsModule, AltaTurnoComponent],
  templateUrl: './turnos-disponibles.component.html',
})
export class TurnosDisponiblesComponent implements OnInit {
  turnos: Turno[] = [];
  extractores: Extractor[] = [];
  extractorSeleccionadoId: number | null = null;
  turnoSeleccionado: Turno | null = null;
  constructor(
    private turnoService: TurnoService,
    private extractorService: ExtractorService,
    private router: Router
  ) {}

  ngOnInit() {
    this.cargarExtractores();
    this.cargarTurnos();
  }

  cargarExtractores() {
    this.extractorService.getExtractores().subscribe((data) => {
      this.extractores = data;
    });
  }

  cargarTurnos() {
    const filtro = {
      estado: 'DISPONIBLE',
      extractorId: this.extractorSeleccionadoId || undefined,
    };

    this.turnoService.getTurnos(filtro).subscribe((data) => {
      this.turnos = data;
    });
  }

  onExtractorChange() {
    this.cargarTurnos();
  }

  seleccionarTurno(turno: Turno) {
    this.turnoSeleccionado = turno;
  }

  cancelarFormulario() {
    this.turnoSeleccionado = null;
  }

  onTurnoGuardado() {
    this.router.navigate(['/turnos']);
  }
}



