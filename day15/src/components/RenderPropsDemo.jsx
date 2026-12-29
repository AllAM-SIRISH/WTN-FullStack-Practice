import { useState } from 'react';

// This component owns search state but lets its caller choose the UI via render prop.
function SearchController({ items, getSearchText, children }) {
  const [query, setQuery] = useState('');
  const filteredItems = items.filter(item => getSearchText(item).toLowerCase().includes(query.toLowerCase()));
  return children({ query, setQuery, filteredItems });
}

export default function RenderPropsDemo({ students }) {
  return (
    <section className="panel">
      <div className="panel-heading"><div><p className="eyebrow">Exercise 3 · Render props</p><h2>Student Search Controller</h2><p className="subheading">Search behavior is shared, while this caller decides how the results look.</p></div><span className="count-badge">Render prop</span></div>
      <SearchController items={students} getSearchText={student => `${student.name} ${student.id} ${student.department}`}>
        {({ query, setQuery, filteredItems }) => (
          <div>
            <input className="search-input" value={query} onChange={event => setQuery(event.target.value)} placeholder="Search students…" />
            <div className="render-results">
              <div className="results-label">{filteredItems.length} matching students</div>
              {filteredItems.length ? filteredItems.map(student => (
                <div className="mini-result" key={student.id}><strong>{student.name}</strong><span>{student.id} · {student.department}</span></div>
              )) : <div className="empty-state">No matching students. Try a different search.</div>}
            </div>
          </div>
        )}
      </SearchController>
      <p className="hint">The function passed as children is the render prop. SearchController provides query and filtered results to that function.</p>
    </section>
  );
}
