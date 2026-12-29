import {Component} from '@angular/core';import {CommonModule} from '@angular/common';import {FormsModule} from '@angular/forms';
interface Student{ id:number;name:string;department:string;email:string;joined:Date;fee:number;score:number;active:boolean; }
@Component({selector:'app-root',standalone:true,imports:[CommonModule,FormsModule],templateUrl:'./app.component.html',styleUrl:'./app.component.css'})
export class AppComponent{
 students:Student[]=[
 {id:101,name:'Aarav Sharma',department:'Computer Science',email:'aarav.sharma@iris.edu',joined:new Date('2024-08-12'),fee:48500,score:92.456,active:true},
 {id:102,name:'Meera Reddy',department:'Artificial Intelligence',email:'meera.reddy@iris.edu',joined:new Date('2024-08-15'),fee:52000,score:96.2,active:true},
 {id:103,name:'Rohan Kumar',department:'Electronics',email:'rohan.kumar@iris.edu',joined:new Date('2023-07-22'),fee:45000,score:78.85,active:false},
 {id:104,name:'Ananya Das',department:'Computer Science',email:'ananya.das@iris.edu',joined:new Date('2024-08-18'),fee:48500,score:88.9,active:true},
 {id:105,name:'Ishaan Patel',department:'Information Technology',email:'ishaan.patel@iris.edu',joined:new Date('2023-06-30'),fee:47000,score:81.7,active:false},
 {id:106,name:'Sana Ali',department:'Artificial Intelligence',email:'sana.ali@iris.edu',joined:new Date('2025-01-10'),fee:52000,score:94.125,active:true}];
 department='All Departments';search='';showInactive=true;view:'cards'|'table'='cards';controlMode:'modern'|'classic'='modern';demoState:'loading'|'ready'|'empty'='ready';
 departments=['All Departments','Computer Science','Artificial Intelligence','Electronics','Information Technology'];
 get filtered(){return this.students.filter(s=>(this.department==='All Departments'||s.department===this.department)&&(this.showInactive||s.active)&&s.name.toLowerCase().includes(this.search.toLowerCase()));}
 toggleStatus(s:Student){s.active=!s.active;}
}
