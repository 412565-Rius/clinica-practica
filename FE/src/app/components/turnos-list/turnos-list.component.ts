import { Component, Input, OnInit } from '@angular/core';
import { TurnoService } from '../../services/turno.service';
import { CommonModule, DatePipe, NgClass } from '@angular/common';
import { TurnosFilterComponent } from '../turnos-filter/turnos-filter.component';
import { FiltroTurnos, Turno } from '../../models/turno.model';

@Component({
  selector: 'app-turnos-list',
  standalone: true,
  imports: [
    DatePipe,
    TurnosFilterComponent,
    CommonModule
  ],
  templateUrl: './turnos-list.component.html'
})
export class TurnosListComponent implements OnInit {
  turnos: Turno[] = [];
  filtro: FiltroTurnos = {};
  error: string = '';

  constructor(private tSrv: TurnoService) { }

  ngOnInit() {
    this.cargarTurnos({});
  }

  onFiltrar(obj: FiltroTurnos) {
    this.filtro = obj;
    this.cargarTurnos(obj);
  }

  cargarTurnos(obj: FiltroTurnos) {
    //TODO: Obtener los turnos que solo tengan el status 'OCUPADO'
    console.log('Cargando turnos ocupados...'); // Debug log
    this.tSrv.getAllTurnos().subscribe({
      next: (turnos) => {
        console.log('Todos los turnos recibidos:', turnos); // Debug log
        this.turnos = turnos.filter(turno => turno.status == "OCUPADO");
        console.log('Turnos ocupados filtrados:', this.turnos); // Debug log
      },
      error: (error) => {
       console.error('Error al cargar reservas:', error);
         this.error = 'Error al cargar las reservas';
      }
    });
  }
}