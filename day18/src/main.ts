import './styles.css';
import { Student, HonoursStudent, type StudentRecord } from './student';
import { getGrade, isPassing, calculateAverage, filterByDepartment, formatStudent } from './fundamentals';

// Variables and primitive data types
const campusName: string = 'Iris Campus';
const academicYear: number = 2026;
const isLabActive: boolean = true;
const labTopics: string[] = ['Variables', 'Functions', 'Classes', 'Interfaces', 'Inheritance'];
const scores: number[] = [88, 76, 91];

// Functions, conditions, and loops
function getWelcomeMessage(name: string): string {
  return `Welcome to ${name} — Day 18 TypeScript Lab`;
}

function summarizeScores(values: number[]): string {
  let total = 0;
  for (const value of values) {
    total += value;
  }
  const average = values.length ? total / values.length : 0;
  if (average >= 85) return `Excellent work! Average: ${average.toFixed(1)}%`;
  if (average >= 60) return `Good progress! Average: ${average.toFixed(1)}%`;
  return `Keep practicing. Average: ${average.toFixed(1)}%`;
}

// Student class, constructor, methods, inheritance, and interface implementation
const students: Student[] = [
  new Student(101, 'Aarav Mehta', 'Computer Science', [88, 76, 91]),
  new Student(102, 'Diya Reddy', 'Information Technology', [92, 84, 89]),
  new Student(103, 'Kabir Shah', 'Artificial Intelligence', [64, 72, 68]),
  new Student(104, 'Ananya Rao', 'Computer Science', [95, 93, 97])
];
const honoursStudent = new HonoursStudent(105, 'Mira Kapoor', 'AI & Data Science', [98, 96, 99], 'Visual Intelligence');

const recordList: StudentRecord[] = students.map(student => student.toRecord());
recordList.push(honoursStudent.toRecord());

const app = document.querySelector<HTMLDivElement>('#app');
if (!app) throw new Error('App root element not found');

app.innerHTML = `
  <header class="topbar">
    <a class="brand" href="#"><span class="brand-mark">I</span><span>Iris <b>Campus</b></span></a>
    <span class="topbar-note"><i></i> TypeScript learning workspace</span>
    <span class="lab-chip">DAY 18 · TS FUNDAMENTALS</span>
  </header>
  <main class="main">
    <section class="hero">
      <div><span class="eyebrow">WIPRO TALENTNEXT / HANDS-ON LAB</span>
        <h1>TypeScript <em>fundamentals.</em></h1>
        <p>From typed variables and functions to object-oriented programming—practice the foundations with student data.</p>
      </div>
      <div class="hero-badge"><span>TS</span><small>JavaScript<br/>with types</small></div>
    </section>
    <section class="concept-strip">
      <div><span class="concept-num">01</span><b>Type safety</b><small>Types · Arrays · Functions</small></div>
      <div><span class="concept-num">02</span><b>Control flow</b><small>Loops · Conditions</small></div>
      <div><span class="concept-num">03</span><b>OOP concepts</b><small>Class · Interface · Inheritance</small></div>
    </section>
    <section class="section-head"><div><span class="eyebrow">STUDENT OBJECT COLLECTION</span><h2>Campus student directory</h2><p>Student instances and a specialised honours student rendered from TypeScript objects.</p></div><span class="record-count">${recordList.length} objects</span></section>
    <section class="student-grid" id="students"></section>
    <section class="learning-grid">
      <article class="code-panel"><div class="panel-top"><span>TYPE BASICS</span><span class="code-dot">● ● ●</span></div><pre><code><span class="kw">const</span> campusName: <span class="type">string</span> = <span class="str">'Iris Campus'</span>;
<span class="kw">const</span> academicYear: <span class="type">number</span> = <span class="num">2026</span>;
<span class="kw">const</span> isLabActive: <span class="type">boolean</span> = <span class="kw">true</span>;
<span class="kw">const</span> scores: <span class="type">number[]</span> = [<span class="num">88</span>, <span class="num">76</span>, <span class="num">91</span>];

<span class="kw">function</span> <span class="fn">getGrade</span>(score: <span class="type">number</span>): <span class="type">string</span> {
  <span class="kw">if</span> (score >= <span class="num">90</span>) <span class="kw">return</span> <span class="str">'A+'</span>;
  <span class="kw">if</span> (score >= <span class="num">80</span>) <span class="kw">return</span> <span class="str">'A'</span>;
  <span class="kw">return</span> <span class="str">'B'</span>;
}</code></pre></article>
      <article class="insight-panel"><span class="eyebrow">LAB CONCEPTS</span><h3>What TypeScript adds</h3><div class="concept-list"><div><span class="concept-icon violet">✓</span><p><b>Static types</b><small>Catch many type mistakes before runtime.</small></p></div><div><span class="concept-icon green">ƒ</span><p><b>Typed functions</b><small>Declare parameter and return types.</small></p></div><div><span class="concept-icon orange">◇</span><p><b>Interfaces & classes</b><small>Define contracts and reusable objects.</small></p></div><div><span class="concept-icon blue">↗</span><p><b>Inheritance</b><small>Extend a base class with specialised fields.</small></p></div></div></article>
    </section>
    <section class="output-panel"><div><span class="eyebrow">LIVE CODE OUTPUT</span><h3>Function and loop practice</h3><p id="output-text"></p></div><div class="output-pill" id="lab-status">Lab active</div></section>
    <footer class="footer"><span>© 2026 Iris Campus</span><span>TypeScript · Classes · Interfaces · Inheritance</span><span>Wipro TalentNext / Day 18</span></footer>
  </main>
`;

const studentContainer = document.querySelector<HTMLDivElement>('#students')!;
studentContainer.innerHTML = recordList.map((student, index) => {
  const average = calculateAverage(student.marks);
  const initials = student.name.split(' ').map(part => part[0]).slice(0, 2).join('');
  const colors = ['violet', 'mint', 'peach', 'blue', 'gold'];
  return `<article class="student-card">
    <div class="card-top"><span class="avatar ${colors[index % colors.length]}">${initials}</span><span class="id-chip">STU-${student.id}</span></div>
    <h3>${student.name}</h3><p class="department">${student.department}</p>
    <div class="mark-row"><span>AVERAGE MARKS</span><strong>${average.toFixed(1)}%</strong></div>
    <div class="progress"><span style="width:${Math.min(100, Math.max(0, average))}%"></span></div>
    <div class="card-bottom"><span class="grade">Grade ${getGrade(average)}</span><span class="${isPassing(average) ? 'pass' : 'fail'}">${isPassing(average) ? '● Passed' : '● Needs support'}</span></div>
    ${student.specialisation ? `<div class="special-tag">✦ Honours · ${student.specialisation}</div>` : ''}
  </article>`;
}).join('');

const output = document.querySelector<HTMLParagraphElement>('#output-text')!;
output.textContent = `${getWelcomeMessage(campusName)}. ${summarizeScores(scores)} ${filterByDepartment(students, 'Computer Science').length} Computer Science students in the collection.`;
document.querySelector<HTMLDivElement>('#lab-status')!.textContent = isLabActive ? `Academic year ${academicYear} · Ready` : 'Lab inactive';

// Console examples for additional practice
console.log('Formatted student:', formatStudent(students[0]));
console.log('Student records:', recordList);
console.log('Honours student:', honoursStudent.describe());
console.log('Topics:', labTopics);
