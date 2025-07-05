import {Component, inject, OnInit} from '@angular/core';
import { AltaTurnoComponent } from '../alta-turno/alta-turno.component';
import {TurnoService} from "../../services/turno.service";
import {Subscription} from "rxjs";
import {Turno} from "../../models/turno.model";
import {Extractor} from "../../models/extractor.model";
import {ExtractorService} from "../../services/extractor.service";


@Component({
    selector: 'app-turnos-disponibles',
    standalone: true,
    imports: [AltaTurnoComponent],
    templateUrl: './turnos-disponibles.component.html',
})
export class TurnosDisponiblesComponent implements OnInit{


  private api = inject(TurnoService)
  private apiExtractor = inject(ExtractorService)
  sus : Subscription = new Subscription();
  turnosList: Turno[] = [];
  extractorList: Extractor[] = [];

  ngOnInit(): void {
    this.sus.add(this.api.getAllTurnos().subscribe({
      next:(turno : Turno[]) =>{
        this.turnosList = turno
        console.log("TurnoList", this.turnosList)
      },
      error:(error) =>{
        console.error("Error al obtener", error)
      }
    }))
    this.sus.add(this.apiExtractor.getExtractores().subscribe({
      next:(extractors :Extractor[]) =>{
        this.extractorList = extractors
        console.log("ExtractorList", this.turnosList)
      },
      error:(error) =>{
        console.error("Error al obtener", error)
      }
    }))


  }

  ngOnDestroy(): void {
    this.sus.unsubscribe();
  }


}
