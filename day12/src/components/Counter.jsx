import { useState } from 'react';

export default function Counter() {
  const [count, setCount] = useState(0);
  return (
    <section className="panel">
      <div className="panel-heading"><div><p className="eyebrow">useState practice</p><h2>Counter App</h2></div><span className="count-badge">State</span></div>
      <div className="counter-value">{count}</div>
      <div className="button-row">
        <button onClick={() => setCount(count - 1)} className="secondary">− Decrease</button>
        <button onClick={() => setCount(0)} className="ghost">Reset</button>
        <button onClick={() => setCount(count + 1)}>+ Increase</button>
      </div>
      <p className="hint">Click a button to update state. React re-renders the counter with the new value.</p>
    </section>
  );
}
