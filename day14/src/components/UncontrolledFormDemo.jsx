import { useRef, useState } from 'react';

export default function UncontrolledFormDemo() {
  const noteRef = useRef(null);
  const [savedNote, setSavedNote] = useState('');

  function handleSubmit(event) {
    event.preventDefault();
    setSavedNote(noteRef.current?.value.trim() || '(No note entered)');
  }

  return (
    <section className="panel compact-panel">
      <div className="panel-heading"><div><p className="eyebrow">Exercise · Uncontrolled input</p><h2>Quick Student Note</h2></div><span className="count-badge">useRef</span></div>
      <form onSubmit={handleSubmit}>
        <label htmlFor="student-note">Note / comment</label>
        <textarea id="student-note" ref={noteRef} rows="3" placeholder="This input keeps its value in the DOM until read…" />
        <button type="submit">Read DOM value</button>
      </form>
      {savedNote && <div className="submitted-note"><small>Value read on submit</small><p>{savedNote}</p></div>}
      <p className="hint">This textarea is uncontrolled: it has no React value or onChange prop. The value is read through a ref on submit.</p>
    </section>
  );
}
