import { useEffect, useMemo, useState } from 'react';
import { Pencil, Plus, Search, Trash2 } from 'lucide-react';
import api, { errMsg } from '../api';
import { useToast } from '../components/Toast';
import { Empty, Field, Loading, Modal, PageHeader } from '../components/ui';

const EMPTY = { registerNumber: '', name: '', email: '', phone: '', departmentId: '', semesterId: '', password: '' };

export default function StudentManagement() {
  const toast = useToast();
  const [students, setStudents] = useState(null);
  const [depts, setDepts] = useState([]);
  const [sems, setSems] = useState([]);
  const [search, setSearch] = useState('');
  const [deptFilter, setDeptFilter] = useState('');
  const [semFilter, setSemFilter] = useState('');
  const [modal, setModal] = useState(false);
  const [editId, setEditId] = useState(null);
  const [form, setForm] = useState(EMPTY);

  const load = () =>
    api.get('/students').then((r) => setStudents(r.data)).catch((e) => toast.error(errMsg(e)));

  useEffect(() => {
    load();
    api.get('/departments').then((r) => setDepts(r.data));
    api.get('/semesters').then((r) => setSems(r.data));
    // eslint-disable-next-line
  }, []);

  const filtered = useMemo(() => {
    const q = search.toLowerCase();
    return (students || []).filter(
      (s) =>
        (!q || s.name.toLowerCase().includes(q) || s.registerNumber.toLowerCase().includes(q)) &&
        (!deptFilter || s.departmentId === +deptFilter) &&
        (!semFilter || s.semesterId === +semFilter)
    );
  }, [students, search, deptFilter, semFilter]);

  const openAdd = () => { setEditId(null); setForm(EMPTY); setModal(true); };
  const openEdit = (s) => {
    setEditId(s.id);
    setForm({ registerNumber: s.registerNumber, name: s.name, email: s.email || '', phone: s.phone || '',
      departmentId: s.departmentId, semesterId: s.semesterId, password: '' });
    setModal(true);
  };

  const save = async (e) => {
    e.preventDefault();
    const payload = { ...form, departmentId: Number(form.departmentId), semesterId: Number(form.semesterId) };
    try {
      if (editId) await api.put(`/students/${editId}`, payload);
      else await api.post('/students', payload);
      toast.success(editId ? 'Student updated' : 'Student added');
      setModal(false);
      load();
    } catch (err) {
      toast.error(errMsg(err));
    }
  };

  const remove = async (s) => {
    if (!window.confirm(`Delete ${s.name} (${s.registerNumber})? Marks and results of this student will also be deleted.`)) return;
    try {
      await api.delete(`/students/${s.id}`);
      toast.success('Student deleted');
      load();
    } catch (err) {
      toast.error(errMsg(err));
    }
  };

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  return (
    <>
      <PageHeader title="Student Management" subtitle="Add, edit and delete student details">
        <button className="btn-primary" onClick={openAdd}><Plus size={16} /> Add Student</button>
      </PageHeader>

      <div className="mb-4 flex flex-wrap gap-3">
        <div className="relative min-w-[220px] flex-1">
          <Search size={16} className="absolute left-3 top-2.5 text-slate-400" />
          <input className="input pl-9" placeholder="Search by name or register number" value={search} onChange={(e) => setSearch(e.target.value)} />
        </div>
        <select className="input w-auto" value={deptFilter} onChange={(e) => setDeptFilter(e.target.value)}>
          <option value="">All departments</option>
          {depts.map((d) => <option key={d.id} value={d.id}>{d.code}</option>)}
        </select>
        <select className="input w-auto" value={semFilter} onChange={(e) => setSemFilter(e.target.value)}>
          <option value="">All semesters</option>
          {sems.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
        </select>
      </div>

      {!students ? <Loading /> : filtered.length === 0 ? <Empty text="No students found" /> : (
        <div className="table-wrap">
          <table className="table">
            <thead><tr><th>Register No</th><th>Name</th><th>Department</th><th>Semester</th><th>Email</th><th>Phone</th><th className="text-right">Actions</th></tr></thead>
            <tbody>
              {filtered.map((s) => (
                <tr key={s.id}>
                  <td className="font-medium">{s.registerNumber}</td><td>{s.name}</td><td>{s.departmentName}</td>
                  <td>{s.semesterNumber}</td><td>{s.email}</td><td>{s.phone}</td>
                  <td className="whitespace-nowrap text-right">
                    <button className="btn-secondary btn-sm mr-2" onClick={() => openEdit(s)}><Pencil size={13} /> Edit</button>
                    <button className="btn-danger btn-sm" onClick={() => remove(s)}><Trash2 size={13} /></button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <Modal open={modal} onClose={() => setModal(false)} title={editId ? 'Edit Student' : 'Add Student'}>
        <form onSubmit={save} className="grid gap-4 sm:grid-cols-2">
          <Field label="Register Number"><input className="input" value={form.registerNumber} onChange={set('registerNumber')} required /></Field>
          <Field label="Full Name"><input className="input" value={form.name} onChange={set('name')} required /></Field>
          <Field label="Department">
            <select className="input" value={form.departmentId} onChange={set('departmentId')} required>
              <option value="">Select</option>
              {depts.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
            </select>
          </Field>
          <Field label="Semester">
            <select className="input" value={form.semesterId} onChange={set('semesterId')} required>
              <option value="">Select</option>
              {sems.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
            </select>
          </Field>
          <Field label="Email"><input type="email" className="input" value={form.email} onChange={set('email')} /></Field>
          <Field label="Phone"><input className="input" value={form.phone} onChange={set('phone')} /></Field>
          <div className="sm:col-span-2">
            <Field label={editId ? 'New Password (leave blank to keep)' : 'Login Password (blank = register number)'}>
              <input className="input" value={form.password} onChange={set('password')} />
            </Field>
          </div>
          <div className="flex justify-end gap-2 sm:col-span-2">
            <button type="button" className="btn-secondary" onClick={() => setModal(false)}>Cancel</button>
            <button className="btn-primary">{editId ? 'Update' : 'Save'}</button>
          </div>
        </form>
      </Modal>
    </>
  );
}
