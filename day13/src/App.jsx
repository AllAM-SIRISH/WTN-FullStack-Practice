import EventPlayground from './components/EventPlayground';
import UseRefDemo from './components/UseRefDemo';
import LifecycleDemo from './components/LifecycleDemo';

export default function App() {
  return (
    <main className="app-shell">
      <header className="hero">
        <div className="brand"><div className="brand-mark">I</div><span>Iris Campus <small>Student Management</small></span></div>
        <div className="hero-copy"><p className="eyebrow">DAY 13 · REACT LAB</p><h1>Events, Refs <span>& Lifecycle</span></h1><p>Handle user events, reference DOM nodes, and understand component lifecycle behavior with React hooks.</p></div>
        <div className="hero-stats"><div><strong>3</strong><span>Interactive demos</span></div><div><strong>useRef</strong><span>DOM references</span></div><div><strong>useEffect</strong><span>Lifecycle behavior</span></div></div>
      </header>
      <EventPlayground />
      <UseRefDemo />
      <LifecycleDemo />
      <footer>IRIS CAMPUS <span>·</span> WIPRO TALENTNEXT HANDS-ON LAB · DAY 13</footer>
    </main>
  );
}
