import {Component} from '@angular/core';import {CommonModule} from '@angular/common';import {StudentCardComponent} from '../student-card/student-card.component';import {Student} from '../models/student';
@Component({selector:'app-parent',standalone:true,imports:[CommonModule,StudentCardComponent],templateUrl:'./parent.component.html',styleUrl:'./parent.component.css'})
export class ParentComponent{
 students:Student[]=[
 {id:101,name:'Aarav Sharma',rollNo:'IC2026-1042',department:'Computer Science',year:3,email:'aarav@iris.edu',status:'Active'},
 {id:102,name:'Meera Reddy',rollNo:'IC2026-1088',department:'Artificial Intelligence',year:2,email:'meera@iris.edu',status:'Active'},
 {id:103,name:'Rohan Kumar',rollNo:'IC2026-1124',department:'Electronics',year:4,email:'rohan@iris.edu',status:'Inactive'},
 {id:104,name:'Ananya Das',rollNo:'IC2026-1191',department:'Information Technology',year:1,email:'ananya@iris.edu',status:'Active'}];
 selected:Student=this.students[0];childVisible=true;selectedFromChild:Student|null=null;
 selectFromParent(s:Student){this.selected=s;console.log('[Parent] Student selected; passing updated @Input:',s);}
 receiveStudent(s:Student){this.selectedFromChild=s;console.log('[Parent] Received child @Output/EventEmitter event:',s);}
 toggleChild(){this.childVisible=!this.childVisible;console.log('[Parent] Child component visibility:',this.childVisible);}
}
