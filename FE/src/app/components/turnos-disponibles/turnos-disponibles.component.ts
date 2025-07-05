import { Component } from '@angular/core';
import { AltaTurnoComponent } from '../alta-turno/alta-turno.component';
import {Turno} from "../../models/turno.model";
import {TurnoService} from "../../services/turno.service";


@Component({
    selector: 'app-turnos-disponibles',
    standalone: true,
    imports: [AltaTurnoComponent],
    templateUrl: './turnos-disponibles.component.html',
})
export class TurnosDisponiblesComponent {
  turnos: Turno[] = [];

  constructor(private turnoService: TurnoService) {
    this.turnoService.getTurnos({}).subscribe((data) => {
      this.turnos = data;
    });}}
