import { useRef, useState } from 'react';
import FormField from './FormField';

const initialForm = { name: '', rollNumber: '', email: '', department: '', gender: '' };

function validate(form) {
  const errors = {};
  if (!form.name.trim()) errors.name = 'Name is required.';
  if (!form.rollNumber.trim()) errors.rollNumber = 'Roll number is required.';
  else if (!/^[A-Za-z0-9-]{3,20}$/.test(form.rollNumber.trim())) errors.rollNumber = 'Use 3–20 letters, digits, or hyphens.';
  if (!form.email.trim()) errors.email = 'Email is required.';
  else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email.trim())) errors.email = 'Enter a valid email address.';
  if (!form.department) errors.department = 'Select a department.';
  if (!form.gender) errors.gender = 'Select a gender.';
  return errors;
}

export default function StudentRegistrationForm({ onRegister }) {
  const [form, setForm] = useState(initialForm);
  const [errors, setErrors] = useState({});
  const genderRef = useRef(null);

  function handleChange(event) {
    const { name, value } = event.target;
    setForm(current => ({ ...current, [name]: value }));
    if (errors[name]) setErrors(current => ({ ...current, [name]: '' }));
  }

  function handleSubmit(event) {
    event.preventDefault();
    const validationErrors = validate(form);
    setErrors(validationErrors);
    if (Object.values(validationErrors).some(Boolean)) {
      if (validationErrors.gender) genderRef.current?.focus();
      return;
    }
    onRegister({ ...form, name: form.name.trim(), rollNumber: form.rollNumber.trim(), email: form.email.trim() });
    setForm(initialForm);
    setErrors({});
  }

  return (
    <form className="registration-form" onSubmit={handleSubmit} noValidate>
      <div className="form-grid">
        <FormField label="Student Name" name="name" value={form.name} onChange={handleChange} placeholder="Enter full name" error={errors.name} />
        <FormField label="Roll Number" name="rollNumber" value={form.rollNumber} onChange={handleChange} placeholder="e.g. KL2027-101" error={errors.rollNumber} />
        <FormField label="Email Address" name="email" type="email" value={form.email} onChange={handleChange} placeholder="student@example.com" error={errors.email} />
        <div className="field">
          <label htmlFor="department">Department<span className="required"> *</span></label>
          <select id="department" name="department" value={form.department} onChange={handleChange} aria-invalid={Boolean(errors.department)}>
            <option value="">Choose department</option><option value="CSE">Computer Science (CSE)</option><option value="AI & ML">Artificial Intelligence & ML</option><option value="ECE">Electronics (ECE)</option><option value="IT">Information Technology (IT)</option><option value="EEE">Electrical (EEE)</option><option value="Civil">Civil Engineering</option>
          </select>
          {errors.department && <small className="field-error">{errors.department}</small>}
        </div>
      </div>
      <fieldset className="gender-field">
        <legend>Gender<span className="required"> *</span></legend>
        <div className="radio-options">
          <label><input type="radio" name="gender" value="Female" checked={form.gender === 'Female'} onChange={handleChange} /> Female</label>
          <label><input type="radio" name="gender" value="Male" checked={form.gender === 'Male'} onChange={handleChange} /> Male</label>
          <label><input type="radio" name="gender" value="Other" checked={form.gender === 'Other'} onChange={handleChange} /> Other</label>
          <label><input type="radio" name="gender" value="Prefer not to say" checked={form.gender === 'Prefer not to say'} onChange={handleChange} /> Prefer not to say</label>
        </div>
        {errors.gender && <small className="field-error">{errors.gender}</small>}
      </fieldset>
      <div className="form-actions"><button type="submit">Register Student</button><button type="button" className="secondary" onClick={() => { setForm(initialForm); setErrors({}); }}>Clear Form</button></div>
      <p className="hint">All fields are controlled inputs. Validation is performed before registration.</p>
    </form>
  );
}
