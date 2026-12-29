import { useState } from 'react';

export default function EventPlayground() {
  const [name, setName] = useState('');
  const [submittedName, setSubmittedName] = useState('');
  const [clicks, setClicks] = useState(0);

  function handleSubmit(event) {
    event.preventDefault();
    setSubmittedName(name.trim());
  }

  return (
    <section className="panel">
      <div className="panel-heading">
        <div><p className="eyebrow">Exercise 1 · React events</p><h2>Event Playground</h2></div>
        <span className="count-badge">onClick · onChange · onSubmit</span>
      </div>
      <div className="event-counter">
        <span className="counter-number">{clicks}</span>
        <button onClick={() => setClicks(value => value + 1)}>Click me</button>
        <button className="secondary" onClick={() => setClicks(0)}>Reset clicks</button>
      </div>
      <form className="event-form" onSubmit={handleSubmit}>
        <label htmlFor="event-name">Enter your name (onChange)</label>
        <div className="input-action"><input id="event-name" value={name} onChange={event => setName(event.target.value)} placeholder="Type your name" /><button type="submit">Submit (onSubmit)</button></div>
      </form>
      {submittedName && <div className="success-message">Welcome, <strong>{submittedName}</strong>! Form submitted successfully.</div>}
      <p className="hint">The form prevents a full page reload and updates React state when submitted.</p>
    </section>
  );
}
