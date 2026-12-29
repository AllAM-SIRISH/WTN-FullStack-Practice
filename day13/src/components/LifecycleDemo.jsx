import { useEffect, useState } from 'react';

function LifecycleChild({ refreshKey }) {
  useEffect(() => {
    console.log('componentDidMount equivalent: LifecycleChild mounted');
    const timerId = setInterval(() => {
      console.log('Effect is active; refresh key:', refreshKey);
    }, 5000);

    return () => {
      clearInterval(timerId);
      console.log('componentWillUnmount equivalent: cleanup completed');
    };
  }, []);

  useEffect(() => {
    console.log('componentDidUpdate equivalent: refresh key changed to', refreshKey);
  }, [refreshKey]);

  return <div className="lifecycle-child"><span className="live-dot" /> Lifecycle child is mounted <small>Key: {refreshKey}</small></div>;
}

export default function LifecycleDemo() {
  const [visible, setVisible] = useState(true);
  const [refreshKey, setRefreshKey] = useState(1);

  return (
    <section className="panel">
      <div className="panel-heading"><div><p className="eyebrow">Exercises 3–4 · Lifecycle + useEffect</p><h2>Component Lifecycle</h2></div><span className="count-badge">Hooks</span></div>
      <div className="button-row left">
        <button onClick={() => setVisible(value => !value)}>{visible ? 'Unmount child' : 'Mount child'}</button>
        <button className="secondary" onClick={() => setRefreshKey(value => value + 1)}>Update child prop</button>
      </div>
      {visible ? <LifecycleChild refreshKey={refreshKey} /> : <div className="empty-state">Child component is unmounted. Its effect cleanup has run.</div>}
      <div className="lifecycle-table">
        <div><b>Class lifecycle</b><b>Hook equivalent</b></div>
        <div><span>componentDidMount</span><code>useEffect(() =&gt; {`{ ... }`}, [])</code></div>
        <div><span>componentDidUpdate</span><code>useEffect(() =&gt; {`{ ... }`}, [value])</code></div>
        <div><span>componentWillUnmount</span><code>return () =&gt; cleanup()</code></div>
      </div>
      <p className="hint">Open browser DevTools → Console. Mount, update, and unmount the child to observe the lifecycle messages and cleanup.</p>
    </section>
  );
}
