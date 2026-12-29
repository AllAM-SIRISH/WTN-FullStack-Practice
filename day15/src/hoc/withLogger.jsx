import { useEffect } from 'react';

// A Higher Order Component takes a component and returns an enhanced component.
export default function withLogger(WrappedComponent, componentLabel = WrappedComponent.displayName || WrappedComponent.name || 'Component') {
  function WithLogger(props) {
    useEffect(() => {
      console.log(`[withLogger] ${componentLabel} mounted`);
      return () => console.log(`[withLogger] ${componentLabel} unmounted`);
    }, []);

    console.log(`[withLogger] ${componentLabel} rendered`);
    return <WrappedComponent {...props} />;
  }

  WithLogger.displayName = `withLogger(${componentLabel})`;
  return WithLogger;
}
