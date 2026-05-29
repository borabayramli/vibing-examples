import './Input.css';

interface InputProps {
  label: string;
  name: string;
  type?: string;
  value: string | number;
  onChange: (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => void;
  placeholder?: string;
  required?: boolean;
  error?: string;
  disabled?: boolean;
  min?: number;
  step?: string;
}

export function Input({
  label,
  name,
  type = 'text',
  value,
  onChange,
  placeholder,
  required = false,
  error,
  disabled = false,
  min,
  step,
}: InputProps) {
  return (
    <div className={`input-group ${error ? 'input-group--error' : ''}`}>
      <label className="input-group__label" htmlFor={name}>
        {label} {required && <span className="input-group__required">*</span>}
      </label>
      <input
        className="input-group__input"
        id={name}
        name={name}
        type={type}
        value={value}
        onChange={onChange}
        placeholder={placeholder}
        required={required}
        disabled={disabled}
        min={min}
        step={step}
      />
      {error && <span className="input-group__error">{error}</span>}
    </div>
  );
}

interface TextareaProps {
  label: string;
  name: string;
  value: string;
  onChange: (e: React.ChangeEvent<HTMLTextAreaElement>) => void;
  placeholder?: string;
  rows?: number;
}

export function Textarea({ label, name, value, onChange, placeholder, rows = 3 }: TextareaProps) {
  return (
    <div className="input-group">
      <label className="input-group__label" htmlFor={name}>{label}</label>
      <textarea
        className="input-group__input input-group__textarea"
        id={name}
        name={name}
        value={value}
        onChange={onChange}
        placeholder={placeholder}
        rows={rows}
      />
    </div>
  );
}

interface SelectProps {
  label: string;
  name: string;
  value: string;
  onChange: (e: React.ChangeEvent<HTMLSelectElement>) => void;
  options: { value: string; label: string }[];
  required?: boolean;
  placeholder?: string;
}

export function Select({ label, name, value, onChange, options, required, placeholder }: SelectProps) {
  return (
    <div className="input-group">
      <label className="input-group__label" htmlFor={name}>
        {label} {required && <span className="input-group__required">*</span>}
      </label>
      <select className="input-group__input" id={name} name={name} value={value} onChange={onChange} required={required}>
        {placeholder && <option value="">{placeholder}</option>}
        {options.map((opt) => (
          <option key={opt.value} value={opt.value}>{opt.label}</option>
        ))}
      </select>
    </div>
  );
}
