import { Search, Pencil, Trash2, RefreshCw, Plus, X, AlertCircle, CheckCircle2 } from 'lucide-react';
import { useMemo, useState } from 'react';

export function Notice({ error, success }) {
  if (!error && !success) return null;
  return <div className={`notice ${error ? 'notice-error' : 'notice-success'}`}><span>{error ? <AlertCircle size={17}/> : <CheckCircle2 size={17}/>}</span>{error || success}</div>;
}

export function ResourcePage({ title, subtitle, icon: Icon, rows, columns, searchKeys, loading, error, onRefresh, onAdd, onEdit, onDelete, addLabel = 'Add new' }) {
  const [search, setSearch] = useState('');
  const filtered = useMemo(() => rows.filter(row => (searchKeys || Object.keys(row)).some(key => String(row[key] ?? '').toLowerCase().includes(search.toLowerCase()))), [rows, search, searchKeys]);
  return <div className="page-content">
    <div className="page-heading"><div><div className="eyebrow">PULSEFIT / MANAGEMENT</div><h1>{title}</h1><p>{subtitle}</p></div><div className="heading-actions"><button className="btn btn-secondary" onClick={onRefresh} disabled={loading}><RefreshCw size={16} className={loading ? 'spin' : ''}/> Refresh</button><button className="btn btn-primary" onClick={onAdd}><Plus size={17}/>{addLabel}</button></div></div>
    <Notice error={error}/>
    <section className="panel table-panel"><div className="table-toolbar"><div className="table-title"><div className="section-icon"><Icon size={18}/></div><div><h2>{title} directory</h2><p>{rows.length} records available</p></div></div><label className="search-control"><Search size={16}/><input value={search} onChange={e => setSearch(e.target.value)} placeholder={`Search ${title.toLowerCase()}...`} /></label></div>
      <div className="table-scroll"><table><thead><tr>{columns.map(col => <th key={col.key}>{col.label}</th>)}<th className="actions-head">ACTIONS</th></tr></thead><tbody>
        {loading ? <tr><td colSpan={columns.length + 1} className="table-empty"><span className="loader"/> Loading records…</td></tr> : filtered.length === 0 ? <tr><td colSpan={columns.length + 1} className="table-empty"><div className="empty-icon"><Icon size={24}/></div><strong>{search ? 'No matching records' : `No ${title.toLowerCase()} yet`}</strong><span>{search ? 'Try a different search term.' : 'Add your first record to get started.'}</span></td></tr> : filtered.map((row, index) => <tr key={row.id ?? index}>{columns.map(col => <td key={col.key}>{col.render ? col.render(row) : (row[col.key] ?? '—')}</td>)}<td><div className="row-actions"><button className="row-action edit-action" title="Edit" onClick={() => onEdit(row)}><Pencil size={15}/></button><button className="row-action delete-action" title="Delete" onClick={() => onDelete(row)}><Trash2 size={15}/></button></div></td></tr>)}
      </tbody></table></div><div className="table-footer"><span>Showing <b>{filtered.length}</b> of <b>{rows.length}</b> records</span><span className="secure-label"><span className="online-dot"/> Connected to API gateway</span></div>
    </section>
  </div>;
}

export function RecordModal({ title, fields, initial = {}, onClose, onSubmit, saving, error }) {
  const [values, setValues] = useState(() => Object.fromEntries(fields.map(f => [f.name, initial[f.name] ?? f.defaultValue ?? ''])));
  const change = (name, value) => setValues(prev => ({ ...prev, [name]: value }));
  return <div className="modal-backdrop" onMouseDown={e => { if (e.target === e.currentTarget) onClose(); }}><section className="modal-card" role="dialog" aria-modal="true"><div className="modal-heading"><div><div className="eyebrow">PULSEFIT / RECORD</div><h2>{title}</h2><p>Fill in the details below.</p></div><button className="icon-button" onClick={onClose} aria-label="Close"><X size={19}/></button></div>{error && <Notice error={error}/>}<form onSubmit={e => { e.preventDefault(); onSubmit(values); }}><div className="form-grid">{fields.map(field => <label key={field.name} className={`form-field ${field.wide ? 'field-wide' : ''}`}><span>{field.label}{field.required && <b> *</b>}</span>{field.type === 'select' ? <select required={field.required} value={values[field.name]} onChange={e => change(field.name, e.target.value)}>{field.options.map(option => <option key={option.value} value={option.value}>{option.label}</option>)}</select> : <input required={field.required} type={field.type || 'text'} min={field.min} max={field.max} placeholder={field.placeholder || ''} value={values[field.name]} onChange={e => change(field.name, e.target.value)}/>}</label>)}</div><div className="modal-actions"><button type="button" className="btn btn-secondary" onClick={onClose}>Cancel</button><button type="submit" className="btn btn-primary" disabled={saving}>{saving ? 'Saving…' : 'Save changes'}</button></div></form></section></div>;
}
