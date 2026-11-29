import { useEffect, useMemo, useState } from 'react';
import { Eye, Megaphone, Search } from 'lucide-react';
import api, { errMsg } from '../api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../components/Toast';
import ResultDetail from '../components/ResultDetail';
import { Badge, Card, Empty, Loading, Modal, PageHeader } from '../components/ui';

function AdminResults() {
  const toast = useToast();
  const [results, setResults] = useState(null);
  const [depts, setDepts] = useState([]);
  const [sems, setSems] = useState([]);
  const [semId, setSemId] = useState('');
  const [deptId, setDeptId] = useState('');
  const [search, setSearch] = useState('');
  const [view, setView] = useState(null);

  const load = () => {
    const params = {};
    if (semId) params.semesterId = semId;
    if (deptId) params.departmentId = deptId;
    return api.get('/results', { params }).then((r) => setResults(r.data)).catch((e) => toast.error(errMsg(e)));
  };

  useEffect(() => {
    api.get('/departments').then((r) => setDepts(r.data));
    api.get('/semesters').then((r) => setSems(r.data));
  }, []);

  useEffect(() => {
    setResults(null);
    load();
    // eslint-disable-next-line
  }, [semId, deptId]);

  const filtered = useMemo(() => {
    const q = search.toLowerCase();
    return (results || []).filter((r) => !q || r.studentName.toLowerCase().includes(q) || r.registerNumber.toLowerCase().includes(q));
  }, [results, search]);

  const unpublished = (results || []).filter((r) => !r.published).length;

  const publish = async () => {
    if (!window.confirm(`Publish ${unpublished} result(s)? Students will be able to see them and marks will be locked.`)) return;
    try {
      const { data } = await api.post('/results/publish', {
        semesterId: Number(semId), departmentId: deptId ? Number(deptId) : null,
      });
      toast.success(data.message);
      load();
    } catch (e) {
      toast.error(errMsg(e));
    }
  };

  return (
    <>
      <PageHeader title="Results" subtitle="Results are generated automatically when faculty submit marks">
        <button className="btn-primary" disabled={!semId || unpublished === 0} onClick={publish}
          title={!semId ? 'Select a semester first' : ''}>
          <Megaphone size={16} /> Publish Results {semId && unpublished > 0 ? `(${unpublished})` : ''}
        </button>
      </PageHeader>

      <div className="mb-4 flex flex-wrap gap-3">
        <div className="relative min-w-[220px] flex-1">
          <Search size={16} className="absolute left-3 top-2.5 text-slate-400" />
          <input className="input pl-9" placeholder="Search by name or register number" value={search} onChange={(e) => setSearch(e.target.value)} />
        </div>
        <select className="input w-auto" value={deptId} onChange={(e) => setDeptId(e.target.value)}>
          <option value="">All departments</option>
          {depts.map((d) => <option key={d.id} value={d.id}>{d.code}</option>)}
        </select>
        <select className="input w-auto" value={semId} onChange={(e) => setSemId(e.target.value)}>
          <option value="">All semesters</option>
          {sems.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
        </select>
      </div>

      {!results ? <Loading /> : filtered.length === 0 ? <Empty text="No results generated yet" /> : (
        <div className="table-wrap">
          <table className="table">
            <thead><tr><th>Register No</th><th>Name</th><th>Department</th><th>Sem</th><th>Total</th><th>SGPA</th><th>CGPA</th><th>Result</th><th>Status</th><th></th></tr></thead>
            <tbody>
              {filtered.map((r) => (
                <tr key={r.id}>
                  <td className="font-medium">{r.registerNumber}</td><td>{r.studentName}</td><td>{r.department}</td><td>{r.semesterNumber}</td>
                  <td>{r.totalMarks}</td><td>{r.sgpa?.toFixed(2)}</td><td>{r.cgpa?.toFixed(2)}</td>
                  <td><Badge value={r.status} /></td><td><Badge value={r.published ? 'Published' : 'Unpublished'} /></td>
                  <td><button className="btn-secondary btn-sm" onClick={() => setView(r)}><Eye size={13} /> View</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <Modal open={!!view} onClose={() => setView(null)} title="Result Details" wide>
        {view && <ResultDetail result={view} showPublished />}
      </Modal>
    </>
  );
}

function StudentResults() {
  const { user } = useAuth();
  const toast = useToast();
  const [results, setResults] = useState(null);

  useEffect(() => {
    api.get(`/results/student/${user.profileId}`).then((r) => setResults(r.data)).catch((e) => toast.error(errMsg(e)));
    // eslint-disable-next-line
  }, []);

  if (!results) return <Loading />;
  const latest = results[results.length - 1];
  return (
    <>
      <PageHeader title="My Results" subtitle="Published semester results">
        {latest && (
          <div className="rounded-md bg-blue-100 px-4 py-2 text-sm text-blue-800">
            Latest CGPA: <b>{latest.cgpa?.toFixed(2)}</b>
          </div>
        )}
      </PageHeader>
      {results.length === 0 ? (
        <Card><Empty text="No results have been published yet" /></Card>
      ) : (
        <div className="space-y-6">
          {[...results].reverse().map((r) => (
            <Card key={r.id}><ResultDetail result={r} /></Card>
          ))}
        </div>
      )}
    </>
  );
}

export default function ResultPage() {
  const { user } = useAuth();
  return user.role === 'ADMIN' ? <AdminResults /> : <StudentResults />;
}
