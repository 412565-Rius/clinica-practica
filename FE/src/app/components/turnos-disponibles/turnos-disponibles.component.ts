import { Component } from '@angular/core';
import { AltaTurnoComponent } from '../alta-turno/alta-turno.component';

@Component({
    selector: 'app-turnos-disponibles',
    standalone: true,
    imports: [AltaTurnoComponent],
    templateUrl: './turnos-disponibles.component.html',
})
export class TurnosDisponiblesComponent {

}
