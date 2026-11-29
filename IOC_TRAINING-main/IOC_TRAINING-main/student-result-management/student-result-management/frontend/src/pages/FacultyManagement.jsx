import { useEffect, useMemo, useState } from 'react';
import { Link2, Pencil, Plus, Search, Trash2, X } from 'lucide-react';
import api, { errMsg } from '../api';
import { useToast } from '../components/Toast';
import { Empty, Field, Loading, Modal, PageHeader } from '../components/ui';

const EMPTY = { employeeId: '', name: '', email: '', phone: '', departmentId: '', password: '' };

export default function FacultyManagement() {
  const toast = useToast();
  const [faculty, setFaculty] = useState(null);
  const [depts, setDepts] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [search, setSearch] = useState('');
  const [modal, setModal] = useState(false);
  const [editId, setEditId] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [assignId, setAssignId] = useState(null); // faculty id whose subjects are being managed
  const [subjectToAssign, setSubjectToAssign] = useState('');

  const load = () => api.get('/faculty').then((r) => setFaculty(r.data)).catch((e) => toast.error(errMsg(e)));

  useEffect(() => {
    load();
    api.get('/departments').then((r) => setDepts(r.data));
    api.get('/subjects').then((r) => setSubjects(r.data));
    // eslint-disable-next-line
  }, []);

  const filtered = useMemo(() => {
    const q = search.toLowerCase();
    return (faculty || []).filter((f) => !q || f.name.toLowerCase().includes(q) || f.employeeId.toLowerCase().includes(q));
  }, [faculty, search]);

  const current = faculty?.find((f) => f.id === assignId);

  const openAdd = () => { setEditId(null); setForm(EMPTY); setModal(true); };
  const openEdit = (f) => {
    setEditId(f.id);
    setForm({ employeeId: f.employeeId, name: f.name, email: f.email || '', phone: f.phone || '', departmentId: f.departmentId, password: '' });
    setModal(true);
  };

  const save = async (e) => {
    e.preventDefault();
    const payload = { ...form, departmentId: Number(form.departmentId) };
    try {
      if (editId) await api.put(`/faculty/${editId}`, payload);
      else await api.post('/faculty', payload);
      toast.success(editId ? 'Faculty updated' : 'Faculty added');
      setModal(false);
      load();
    } catch (err) {
      toast.error(errMsg(err));
    }
  };

  const remove = async (f) => {
    if (!window.confirm(`Delete ${f.name}?`)) return;
    try {
      await api.delete(`/faculty/${f.id}`);
      toast.success('Faculty deleted');
      load();
    } catch (err) {
      toast.error(errMsg(err));
    }
  };

  const assign = async () => {
    if (!subjectToAssign) return;
    try {
      await api.post('/faculty/assign', { facultyId: assignId, subjectId: Number(subjectToAssign) });
      toast.success('Subject assigned');
      setSubjectToAssign('');
      load();
    } catch (err) {
      toast.error(errMsg(err));
    }
  };

  const unassign = async (id) => {
    try {
      await api.delete(`/faculty/assign/${id}`);
      toast.success('Subject removed');
      load();
    } catch (err) {
      toast.error(errMsg(err));
    }
  };

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  return (
    <>
      <PageHeader title="Faculty Management" subtitle="Add faculty and assign subjects">
        <button className="btn-primary" onClick={openAdd}><Plus size={16} /> Add Faculty</button>
      </PageHeader>

      <div className="relative mb-4 max-w-sm">
        <Search size={16} className="absolute left-3 top-2.5 text-slate-400" />
        <input className="input pl-9" placeholder="Search by name or employee ID" value={search} onChange={(e) => setSearch(e.target.value)} />
      </div>

      {!faculty ? <Loading /> : filtered.length === 0 ? <Empty text="No faculty found" /> : (
        <div className="table-wrap">
          <table className="table">
            <thead><tr><th>Employee ID</th><th>Name</th><th>Department</th><th>Email</th><th>Assigned Subjects</th><th className="text-right">Actions</th></tr></thead>
            <tbody>
              {filtered.map((f) => (
                <tr key={f.id}>
                  <td className="font-medium">{f.employeeId}</td><td>{f.name}</td><td>{f.departmentName}</td><td>{f.email}</td>
                  <td>
                    <div className="flex flex-wrap gap-1">
                      {f.assignments.length === 0 && <span className="text-slate-400">None</span>}
                      {f.assignments.map((a) => <span key={a.id} className="rounded bg-blue-50 px-2 py-0.5 text-xs text-blue-700">{a.subjectCode}</span>)}
                    </div>
                  </td>
                  <td className="whitespace-nowrap text-right">
                    <button className="btn-secondary btn-sm mr-2" onClick={() => setAssignId(f.id)}><Link2 size={13} /> Subjects</button>
                    <button className="btn-secondary btn-sm mr-2" onClick={() => openEdit(f)}><Pencil size={13} /> Edit</button>
                    <button className="btn-danger btn-sm" onClick={() => remove(f)}><Trash2 size={13} /></button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <Modal open={modal} onClose={() => setModal(false)} title={editId ? 'Edit Faculty' : 'Add Faculty'}>
        <form onSubmit={save} className="grid gap-4 sm:grid-cols-2">
          <Field label="Employee ID"><input className="input" value={form.employeeId} onChange={set('employeeId')} required /></Field>
          <Field label="Full Name"><input className="input" value={form.name} onChange={set('name')} required /></Field>
          <Field label="Department">
            <select className="input" value={form.departmentId} onChange={set('departmentId')} required>
              <option value="">Select</option>
              {depts.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
            </select>
          </Field>
          <Field label="Phone"><input className="input" value={form.phone} onChange={set('phone')} /></Field>
          <div className="sm:col-span-2"><Field label="Email"><input type="email" className="input" value={form.email} onChange={set('email')} /></Field></div>
          <div className="sm:col-span-2">
            <Field label={editId ? 'New Password (leave blank to keep)' : 'Login Password (blank = employee ID)'}>
              <input className="input" value={form.password} onChange={set('password')} />
            </Field>
          </div>
          <div className="flex justify-end gap-2 sm:col-span-2">
            <button type="button" className="btn-secondary" onClick={() => setModal(false)}>Cancel</button>
            <button className="btn-primary">{editId ? 'Update' : 'Save'}</button>
          </div>
        </form>
      </Modal>

      <Modal open={!!current} onClose={() => setAssignId(null)} title={`Subjects of ${current?.name || ''}`}>
        <div className="mb-4 flex gap-2">
          <select className="input" value={subjectToAssign} onChange={(e) => setSubjectToAssign(e.target.value)}>
            <option value="">Select subject to assign</option>
            {subjects.map((s) => <option key={s.id} value={s.id}>{s.code} - {s.name} (Sem {s.semesterNumber}, {s.departmentName})</option>)}
          </select>
          <button className="btn-primary" onClick={assign}>Assign</button>
        </div>
        {current?.assignments.length === 0 ? <Empty text="No subjects assigned" /> : (
          <ul className="divide-y divide-slate-100">
            {current?.assignments.map((a) => (
              <li key={a.id} className="flex items-center justify-between py-2 text-sm">
                <span><b>{a.subjectCode}</b> - {a.subjectName}</span>
                <button className="text-red-600 hover:text-red-800" onClick={() => unassign(a.id)}><X size={16} /></button>
              </li>
            ))}
          </ul>
        )}
      </Modal>
    </>
  );
}
