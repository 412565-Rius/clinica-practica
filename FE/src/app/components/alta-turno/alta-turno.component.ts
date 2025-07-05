import {Component, Input} from '@angular/core';
import {Turno} from "../../models/turno.model";

@Component({
  selector: 'app-alta-turno',
  standalone: true,
  imports: [],
  templateUrl: './alta-turno.component.html'
})
export class AltaTurnoComponent {
  @Input() turnosList: Turno[] = [];

}
