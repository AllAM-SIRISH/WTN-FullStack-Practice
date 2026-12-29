import { useState } from 'react';

export default function MarksCalculator() {
  const [marks, setMarks] = useState([75, 80, 68]);
  const updateMark = (index, value) => {
    const parsed = value === '' ? 0 : Number(value);
    setMarks(current => current.map((mark, i) => i === index ? Math.max(0, Math.min(100, parsed)) : mark));
  };
  const total = marks.reduce((sum, mark) => sum + mark, 0);
  const average = total / marks.length;
  const passed = marks.every(mark => mark >= 40);

  return (
    <section className="panel">
      <div className="panel-heading"><div><p className="eyebrow">Controlled inputs + state</p><h2>Marks Calculator</h2></div><span className="count-badge">Live</span></div>
      <div className="marks-inputs">
        {marks.map((mark, index) => <label key={index}>Subject {index + 1}
          <input type="number" min="0" max="100" value={mark} onChange={e => updateMark(index, e.target.value)} />
        </label>)}
      </div>
      <div className="calculator-results">
        <div><small>Total</small><strong>{total} / 300</strong></div>
        <div><small>Average</small><strong>{average.toFixed(2)}%</strong></div>
        <div><small>Result</small><strong className={passed ? 'pass-text' : 'fail-text'}>{passed ? 'Pass' : 'Fail'}</strong></div>
      </div>
      <p className="hint">Pass rule: every subject must be at least 40 marks. Edit the marks to see totals and result update.</p>
    </section>
  );
}
