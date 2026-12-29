export default function FormField({ label, name, value, onChange, type = 'text', placeholder, error, required = true }) {
  return (
    <div className="field">
      <label htmlFor={name}>{label}{required && <span className="required"> *</span>}</label>
      <input
        id={name}
        name={name}
        type={type}
        value={value}
        onChange={onChange}
        placeholder={placeholder}
        aria-invalid={Boolean(error)}
        aria-describedby={error ? `${name}-error` : undefined}
      />
      {error && <small className="field-error" id={`${name}-error`}>{error}</small>}
    </div>
  );
}
