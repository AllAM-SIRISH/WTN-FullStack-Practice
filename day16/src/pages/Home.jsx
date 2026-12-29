import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Home() {
  const { user } = useAuth();
  return <div className="home-page">
    <section className="hero">
      <div className="hero-copy"><span className="eyebrow">IRIS CAMPUS · STUDENT PORTAL</span>
        <h1>Learning today.<br/><em>Leading tomorrow.</em></h1>
        <p>A connected campus experience to explore students, courses, and your personal dashboard—all in one place.</p>
        <div className="hero-actions"><Link className="btn btn-primary" to={user ? '/dashboard' : '/login'}>{user ? 'Open dashboard' : 'Explore student portal'} <span>→</span></Link><Link className="btn btn-outline" to="/courses">Browse courses</Link></div>
        <div className="hero-note"><span className="dot"></span> Your campus, thoughtfully connected</div>
      </div>
      <div className="hero-art"><div className="orb orb-one"></div><div className="orb orb-two"></div><div className="art-card"><div className="art-top"><span>STUDENT SUCCESS</span><span className="mini-pill">2026 / 27</span></div><div className="art-number">01<span> / YOUR NEXT CHAPTER</span></div><div className="art-line"></div><div className="art-bottom"><span>Explore. Learn. Grow.</span><span>✦</span></div></div><div className="floating-tag">✦ &nbsp; Your future starts here</div></div>
    </section>
    <section className="feature-grid"><article className="feature"><span className="feature-icon lavender">↗</span><h3>Student directory</h3><p>Browse student profiles and explore details with dynamic student routes.</p><Link to="/students">Explore students <span>→</span></Link></article><article className="feature"><span className="feature-icon mint">▤</span><h3>Course catalog</h3><p>Discover learning pathways, departments, and course highlights.</p><Link to="/courses">View courses <span>→</span></Link></article><article className="feature"><span className="feature-icon peach">⌑</span><h3>Personal dashboard</h3><p>Sign in to access a protected student dashboard and welcome area.</p><Link to={user ? '/dashboard' : '/login'}>{user ? 'Go to dashboard' : 'Sign in securely'} <span>→</span></Link></article></section>
  </div>;
}