import { useEffect, useState } from 'react';
import { Save, Send } from 'lucide-react';
import api, { errMsg } from '../api';
import { MAX_EXTERNAL, MAX_INTERNAL } from '../constants';
import { useToast } from '../components/Toast';
import { Badge, Card, Empty, Loading, PageHeader } from '../components/ui';

export default function MarksEntry() {
  const toast = useToast();
  const [subjects, setSubjects] = useState(null);
  const [settings, setSettings] = useState(null);
  const [subjectId, setSubjectId] = useState('');
  const [rows, setRows] = useState(null);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    api.get('/subjects').then((r) => setSubjects(r.data)).catch((e) => toast.error(errMsg(e)));
    api.get('/settings').then((r) => setSettings(r.data));
    // eslint-disable-next-line
  }, []);

  const loadRows = (id) =>
    api.get(`/marks/subject/${id}/students`).then((r) =>
      setRows(r.data.map((m) => ({ ...m, internal: m.internalMarks ?? '', external: m.externalMarks ?? '' })))
    ).catch((e) => toast.error(errMsg(e)));

  const chooseSubject = (id) => {
    setSubjectId(id);
    setRows(null);
    if (id) loadRows(id);
  };

  // live preview using the grading rules configured by admin
  const preview = (i, e) => {
    if (i === '' || e === '' || !settings) return null;
    const total = Number(i) + Number(e);
    const rule = [...settings.grades].sort((a, b) => b.minMarks - a.minMarks).find((g) => total >= g.minMarks);
    if (total < settings.passMark || !rule || rule.grade === 'F') return { total, grade: 'F', status: 'FAIL' };
    return { total, grade: rule.grade, status: 'PASS' };
  };

  const setCell = (idx, key, value) => setRows(rows.map((r, i) => (i === idx ? { ...r, [key]: value } : r)));

  const validate = () => {
    const filled = rows.filter((r) => r.internal !== '' || r.external !== '');
    for (const r of filled) {
      if (r.internal === '' || r.external === '') throw new Error(`Enter both internal and external marks for ${r.registerNumber}`);
      if (r.internal < 0 || r.internal > MAX_INTERNAL) throw new Error(`Internal marks of ${r.registerNumber} must be 0-${MAX_INTERNAL}`);
      if (r.external < 0 || r.external > MAX_EXTERNAL) throw new Error(`External marks of ${r.registerNumber} must be 0-${MAX_EXTERNAL}`);
    }
    if (filled.length === 0) throw new Error('Enter marks for at least one student');
    return filled;
  };

  const saveMarks = async () => {
    const filled = validate();
    await api.post('/marks/bulk', filled.map((r) => ({
      studentId: r.studentId, subjectId: Number(subjectId),
      internalMarks: Number(r.internal), externalMarks: Number(r.external),
    })));
    await loadRows(subjectId);
  };

  const onSave = async () => {
    setBusy(true);
    try {
      await saveMarks();
      toast.success('Marks saved');
    } catch (e) {
      toast.error(errMsg(e));
    } finally {
      setBusy(false);
    }
  };

  const onSubmit = async () => {
    if (!window.confirm('Submit marks? Results will be generated for these students.')) return;
    setBusy(true);
    try {
      await saveMarks();
      await api.post(`/marks/submit/${subjectId}`);
      await loadRows(subjectId);
      toast.success('Marks submitted. Results generated automatically.');
    } catch (e) {
      toast.error(errMsg(e));
    } finally {
      setBusy(false);
    }
  };

  const subject = subjects?.find((s) => s.id === Number(subjectId));
  const allSubmitted = rows && rows.length > 0 && rows.every((r) => r.submitted);

  return (
    <>
      <PageHeader title="Marks Entry" subtitle={`Internal marks out of ${MAX_INTERNAL}, external marks out of ${MAX_EXTERNAL}`} />

      <Card className="mb-4">
        <label className="label">Select Subject</label>
        {!subjects ? <Loading /> : subjects.length === 0 ? <Empty text="No subjects assigned to you yet. Contact the admin." /> : (
          <select className="input max-w-xl" value={subjectId} onChange={(e) => chooseSubject(e.target.value)}>
            <option value="">-- Select --</option>
            {subjects.map((s) => <option key={s.id} value={s.id}>{s.code} - {s.name} (Sem {s.semesterNumber})</option>)}
          </select>
        )}
      </Card>

      {subjectId && !rows && <Loading />}
      {rows && rows.length === 0 && <Empty text="No students found for this subject" />}
      {rows && rows.length > 0 && (
        <>
          <div className="table-wrap mb-4">
            <table className="table">
              <thead>
                <tr><th>Register No</th><th>Student Name</th><th>Subject</th><th>Internal ({MAX_INTERNAL})</th><th>External ({MAX_EXTERNAL})</th><th>Total</th><th>Grade</th><th>Result</th><th>Status</th></tr>
              </thead>
              <tbody>
                {rows.map((r, idx) => {
                  const p = preview(r.internal, r.external);
                  return (
                    <tr key={r.studentId}>
                      <td className="font-medium">{r.registerNumber}</td>
                      <td>{r.studentName}</td>
                      <td className="whitespace-nowrap">{subject?.name}</td>
                      <td><input type="number" min="0" max={MAX_INTERNAL} className="input w-24" value={r.internal} onChange={(e) => setCell(idx, 'internal', e.target.value)} /></td>
                      <td><input type="number" min="0" max={MAX_EXTERNAL} className="input w-24" value={r.external} onChange={(e) => setCell(idx, 'external', e.target.value)} /></td>
                      <td>{p ? p.total : '-'}</td>
                      <td>{p ? p.grade : '-'}</td>
                      <td>{p ? <Badge value={p.status} /> : '-'}</td>
                      <td><Badge value={r.submitted ? 'Submitted' : r.id ? 'Draft' : 'Pending'} /></td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
          <div className="flex flex-wrap items-center justify-end gap-2">
            {allSubmitted && <span className="text-sm text-slate-500">Submitted. You can still update marks until the admin publishes the result.</span>}
            <button className="btn-secondary" disabled={busy} onClick={onSave}><Save size={16} /> Save Marks</button>
            <button className="btn-primary" disabled={busy} onClick={onSubmit}><Send size={16} /> {allSubmitted ? 'Re-submit' : 'Submit Marks'}</button>
          </div>
        </>
      )}
    </>
  );
}
