import { useEffect, useMemo, useState } from 'react';
import { Pencil, Plus, Search, Trash2 } from 'lucide-react';
import api, { errMsg } from '../api';
import { useToast } from '../components/Toast';
import { Empty, Field, Loading, Modal, PageHeader } from '../components/ui';

const EMPTY = { code: '', name: '', credits: 3, departmentId: '', semesterId: '' };

export default function SubjectManagement() {
  const toast = useToast();
  const [subjects, setSubjects] = useState(null);
  const [depts, setDepts] = useState([]);
  const [sems, setSems] = useState([]);
  const [search, setSearch] = useState('');
  const [deptFilter, setDeptFilter] = useState('');
  const [semFilter, setSemFilter] = useState('');
  const [modal, setModal] = useState(false);
  const [editId, setEditId] = useState(null);
  const [form, setForm] = useState(EMPTY);

  const load = () => api.get('/subjects').then((r) => setSubjects(r.data)).catch((e) => toast.error(errMsg(e)));

  useEffect(() => {
    load();
    api.get('/departments').then((r) => setDepts(r.data));
    api.get('/semesters').then((r) => setSems(r.data));
    // eslint-disable-next-line
  }, []);

  const filtered = useMemo(() => {
    const q = search.toLowerCase();
    return (subjects || []).filter(
      (s) =>
        (!q || s.name.toLowerCase().includes(q) || s.code.toLowerCase().includes(q)) &&
        (!deptFilter || s.departmentId === +deptFilter) &&
        (!semFilter || s.semesterId === +semFilter)
    );
  }, [subjects, search, deptFilter, semFilter]);

  const openAdd = () => { setEditId(null); setForm(EMPTY); setModal(true); };
  const openEdit = (s) => {
    setEditId(s.id);
    setForm({ code: s.code, name: s.name, credits: s.credits, departmentId: s.departmentId, semesterId: s.semesterId });
    setModal(true);
  };

  const save = async (e) => {
    e.preventDefault();
    const payload = { ...form, credits: Number(form.credits), departmentId: Number(form.departmentId), semesterId: Number(form.semesterId) };
    try {
      if (editId) await api.put(`/subjects/${editId}`, payload);
      else await api.post('/subjects', payload);
      toast.success(editId ? 'Subject updated' : 'Subject added');
      setModal(false);
      load();
    } catch (err) {
      toast.error(errMsg(err));
    }
  };

  const remove = async (s) => {
    if (!window.confirm(`Delete subject ${s.code}?`)) return;
    try {
      await api.delete(`/subjects/${s.id}`);
      toast.success('Subject deleted');
      load();
    } catch (err) {
      toast.error(errMsg(err));
    }
  };

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  return (
    <>
      <PageHeader title="Subject Management" subtitle="Add and manage subjects">
        <button className="btn-primary" onClick={openAdd}><Plus size={16} /> Add Subject</button>
      </PageHeader>

      <div className="mb-4 flex flex-wrap gap-3">
        <div className="relative min-w-[220px] flex-1">
          <Search size={16} className="absolute left-3 top-2.5 text-slate-400" />
          <input className="input pl-9" placeholder="Search by code or name" value={search} onChange={(e) => setSearch(e.target.value)} />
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

      {!subjects ? <Loading /> : filtered.length === 0 ? <Empty text="No subjects found" /> : (
        <div className="table-wrap">
          <table className="table">
            <thead><tr><th>Code</th><th>Subject Name</th><th>Credits</th><th>Department</th><th>Semester</th><th className="text-right">Actions</th></tr></thead>
            <tbody>
              {filtered.map((s) => (
                <tr key={s.id}>
                  <td className="font-medium">{s.code}</td><td>{s.name}</td><td>{s.credits}</td><td>{s.departmentName}</td><td>{s.semesterNumber}</td>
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

      <Modal open={modal} onClose={() => setModal(false)} title={editId ? 'Edit Subject' : 'Add Subject'}>
        <form onSubmit={save} className="grid gap-4 sm:grid-cols-2">
          <Field label="Subject Code"><input className="input" value={form.code} onChange={set('code')} required /></Field>
          <Field label="Credits"><input type="number" min="1" max="10" className="input" value={form.credits} onChange={set('credits')} required /></Field>
          <div className="sm:col-span-2"><Field label="Subject Name"><input className="input" value={form.name} onChange={set('name')} required /></Field></div>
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
          <div className="flex justify-end gap-2 sm:col-span-2">
            <button type="button" className="btn-secondary" onClick={() => setModal(false)}>Cancel</button>
            <button className="btn-primary">{editId ? 'Update' : 'Save'}</button>
          </div>
        </form>
      </Modal>
    </>
  );
}
