import { useRef, useState } from 'react';

export default function UseRefDemo() {
  const inputRef = useRef(null);
  const outputRef = useRef(null);
  const [message, setMessage] = useState('No value read yet.');

  function focusInput() {
    inputRef.current?.focus();
    inputRef.current?.select();
  }

  function readInput() {
    const value = inputRef.current?.value ?? '';
    setMessage(value ? `Input value: ${value}` : 'The input is empty.');
    if (outputRef.current) {
      outputRef.current.textContent = value ? `DOM text updated directly: ${value}` : 'DOM text updated directly: (empty)';
    }
  }

  return (
    <section className="panel">
      <div className="panel-heading"><div><p className="eyebrow">Exercise 2 · useRef</p><h2>Input Focus & DOM Access</h2></div><span className="count-badge">Ref</span></div>
      <label htmlFor="ref-input">Student note</label>
      <input id="ref-input" ref={inputRef} className="wide-input" placeholder="Type a note to read from the input" />
      <div className="button-row left">
        <button onClick={focusInput}>Focus input</button>
        <button onClick={readInput} className="secondary">Read input value</button>
      </div>
      <div className="ref-output"><small>Value read using inputRef.current.value</small><p>{message}</p></div>
      <div className="dom-output"><small>DOM element accessed through outputRef</small><p ref={outputRef}>This text changes when you click “Read input value”.</p></div>
      <p className="hint">useRef keeps a reference to a DOM node without causing a re-render when the ref itself changes.</p>
    </section>
  );
}
