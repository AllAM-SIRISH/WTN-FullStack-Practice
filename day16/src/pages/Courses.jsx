const courses = [
  { code: 'CS201', title: 'Object-Oriented Programming', dept: 'Computer Science', level: 'Core · Intermediate', icon: '⌘', color: 'lavender' },
  { code: 'AI210', title: 'Foundations of Artificial Intelligence', dept: 'AI & Data Science', level: 'Core · Intermediate', icon: '✳', color: 'mint' },
  { code: 'WD115', title: 'Web Development Essentials', dept: 'Information Technology', level: 'Elective · Beginner', icon: '◫', color: 'peach' },
  { code: 'DB220', title: 'Database Systems', dept: 'Computer Science', level: 'Core · Intermediate', icon: '▤', color: 'blue' }
];
export default function Courses() {
  return <section><div className="section-heading"><div><span className="eyebrow">LEARN SOMETHING NEW</span><h1>Course catalog</h1><p>Explore the subjects shaping tomorrow's technology leaders.</p></div><span className="count-chip">04 courses</span></div><div className="course-grid">{courses.map(c => <article className="course-card" key={c.code}><div className="course-top"><span className={`course-icon ${c.color}`}>{c.icon}</span><span className="course-code">{c.code}</span></div><h3>{c.title}</h3><p>{c.dept}</p><div className="course-bottom"><span>{c.level}</span><span>↗</span></div></article>)}</div></section>;
}