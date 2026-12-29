import { students, courses } from './data/campusData';
import StudentList from './components/StudentList';
import CourseList from './components/CourseList';
import RenderPropsDemo from './components/RenderPropsDemo';
import withLogger from './hoc/withLogger';

const LoggedStudentList = withLogger(StudentList, 'StudentList');
const LoggedCourseList = withLogger(CourseList, 'CourseList');

export default function App() {
  return (
    <main className="app-shell">
      <header className="hero">
        <div className="brand"><div className="brand-mark">I</div><span>Iris Campus <small>Student Management</small></span></div>
        <div className="hero-copy"><p className="eyebrow">DAY 15 · REACT LAB</p><h1>HOC & <span>Render Props</span></h1><p>Reuse component behavior with Higher Order Components and render props, then compare the patterns.</p></div>
        <div className="hero-stats"><div><strong>2</strong><span>HOC wrapped lists</span></div><div><strong>1</strong><span>Render props demo</span></div><div><strong>3</strong><span>Patterns compared</span></div></div>
      </header>

      <section className="panel">
        <div className="panel-heading"><div><p className="eyebrow">Exercise 1 · Higher Order Component</p><h2>Student List with Logger</h2><p className="subheading">StudentList is wrapped by withLogger to add render and lifecycle console logs.</p></div><span className="count-badge">HOC</span></div>
        <LoggedStudentList students={students} />
      </section>

      <section className="panel">
        <div className="panel-heading"><div><p className="eyebrow">Exercise 2 · HOC</p><h2>Course List with Logger</h2><p className="subheading">The same HOC adds logging to a different component without changing its source.</p></div><span className="count-badge">Reusable</span></div>
        <LoggedCourseList courses={courses} />
      </section>

      <RenderPropsDemo students={students} />

      <section className="panel comparison-panel">
        <div className="panel-heading"><div><p className="eyebrow">Exercise 4 · Concept comparison</p><h2>Normal Components vs HOCs vs Render Props</h2></div><span className="count-badge">Reference</span></div>
        <div className="comparison-table">
          <div className="comparison-head"><span>Pattern</span><span>How it works</span><span>Best use</span></div>
          <div><strong>Normal Component</strong><span>Receives props and renders UI; behavior is written inside it.</span><span>Simple, focused UI and feature components.</span></div>
          <div><strong>HOC</strong><span>A function accepts a component and returns a wrapped component with extra behavior.</span><span>Cross-cutting behavior like logging, access checks, or shared subscriptions.</span></div>
          <div><strong>Render Props</strong><span>A component passes state/behavior to a function prop that returns the UI.</span><span>Share stateful logic while allowing callers to customize rendering.</span></div>
        </div>
        <div className="comparison-note"><strong>Quick takeaway:</strong> Normal components build UI; HOCs enhance components from the outside; render props share logic by letting the caller supply rendering.</div>
      </section>
      <footer>IRIS CAMPUS <span>·</span> WIPRO TALENTNEXT HANDS-ON LAB · DAY 15</footer>
    </main>
  );
}
