import React, { createContext, useContext, useState, useCallback } from 'react';

const ToastContext = createContext(null);

export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([]);

  const showToast = useCallback((message, variant = 'success') => {
    const id = Date.now() + Math.random();
    setToasts((prev) => [...prev, { id, message, variant }]);
    setTimeout(() => {
      setToasts((prev) => prev.filter((t) => t.id !== id));
    }, 4200);
  }, []);

  return (
    <ToastContext.Provider value={{ showToast }}>
      {children}
      <div className="toast-stack" aria-live="polite">
        {toasts.map((t) => (
          <div key={t.id} className={`alert alert-${t.variant} shadow-sm mb-0 py-2 px-3 d-flex align-items-center gap-2`} role="alert">
            <i className={`bi ${t.variant === 'danger' ? 'bi-exclamation-triangle-fill' : t.variant === 'info' ? 'bi-info-circle-fill' : 'bi-check-circle-fill'}`} />
            <span>{t.message}</span>
            <button type="button" className="btn-close btn-close-sm ms-2" onClick={() => setToasts((p) => p.filter((x) => x.id !== t.id))} />
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  );
}

export const useToast = () => useContext(ToastContext);
