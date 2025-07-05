import { Component } from '@angular/core';
import { TurnoService } from '../../services/turno.service';
import { CommonModule, DatePipe, NgClass } from '@angular/common';
import { TurnosFilterComponent } from '../turnos-filter/turnos-filter.component';
import { FiltroTurnos, Turno } from '../../models/turno.model';
import { HttpErrorResponse } from '@angular/common/http';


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

export class TurnosListComponent {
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
    this.tSrv.getTurnos(obj).subscribe({
      next: (res: Turno[]) => {
        this.turnos = res.filter(t => t.status === 'OCUPADO');
        this.error = '';
      }, error: (err: HttpErrorResponse) => {
        console.error('error al cargar turnos:', err);
        this.turnos = [];
        this.error = 'no se pudieron cargar los turnos.';
      }
    });
  }
}
