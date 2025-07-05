import { Component } from '@angular/core';
import { TurnoService } from '../../services/turno.service';
import { CommonModule, DatePipe, NgClass } from '@angular/common';
import { TurnosFilterComponent } from '../turnos-filter/turnos-filter.component';
import { FiltroTurnos, Turno } from '../../models/turno.model';
import {Subscription} from "rxjs";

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
  filtro: FiltroTurnos = {

  };
  error: string = '';

  constructor(private tSrv: TurnoService) { }
  sus : Subscription = new Subscription();
  ngOnInit() {
    this.cargarTurnos({});
  }

  onFiltrar(obj: FiltroTurnos) {
    this.filtro = obj;
    this.cargarTurnos(obj);
  }

  cargarTurnos(obj: FiltroTurnos) {
    //TODO: Obtener los turnos que solo tengan el status 'OCUPADO'
    this.sus.add(this.tSrv.getTurnos(filtro).subscribe({
      next:(turno : Turno[]) =>{
        this.turnos = turno
        console.log("TurnoList", this.turnos)
      },
      error:(error) =>{
        console.error("Error al obtener", error)
      }
    }))
  }
}
