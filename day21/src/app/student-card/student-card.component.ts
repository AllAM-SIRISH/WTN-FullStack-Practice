import {Component,Input,Output,EventEmitter,OnInit,OnChanges,OnDestroy,SimpleChanges} from '@angular/core';import {Student} from '../models/student';
@Component({selector:'app-student-card',standalone:true,templateUrl:'./student-card.component.html',styleUrl:'./student-card.component.css'})
export class StudentCardComponent implements OnInit,OnChanges,OnDestroy{
 @Input({required:true}) student!:Student;
 @Output() studentSelected=new EventEmitter<Student>();
 constructor(){console.log('[StudentCard] constructor()');}
 ngOnChanges(changes:SimpleChanges){console.log('[StudentCard] ngOnChanges() — @Input updated',changes);}
 ngOnInit(){console.log('[StudentCard] ngOnInit() — component initialized');}
 ngOnDestroy(){console.log('[StudentCard] ngOnDestroy() — component removed');}
 sendSelection(){console.log('[StudentCard] Emitting studentSelected event',this.student);this.studentSelected.emit(this.student);}
}
