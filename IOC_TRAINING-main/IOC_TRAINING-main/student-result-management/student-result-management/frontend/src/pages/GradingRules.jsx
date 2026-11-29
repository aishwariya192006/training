import { useEffect, useState } from 'react';
import { Plus, Save, Trash2 } from 'lucide-react';
import api, { errMsg } from '../api';
import { useToast } from '../components/Toast';
import { Card, Loading, PageHeader } from '../components/ui';

export default function GradingRules() {
  const toast = useToast();
  const [passMark, setPassMark] = useState(40);
  const [grades, setGrades] = useState(null);

  useEffect(() => {
    api.get('/settings').then((r) => {
      setPassMark(r.data.passMark);
      setGrades(r.data.grades);
    }).catch((e) => toast.error(errMsg(e)));
    // eslint-disable-next-line
  }, []);

  const change = (i, key, value) => setGrades(grades.map((g, idx) => (idx === i ? { ...g, [key]: value } : g)));

  const save = async () => {
    try {
      const payload = {
        passMark: Number(passMark),
        grades: grades.map((g) => ({ grade: g.grade, minMarks: Number(g.minMarks), gradePoint: Number(g.gradePoint) })),
      };
      const { data } = await api.put('/settings', payload);
      setGrades(data.grades);
      toast.success('Grading rules saved. All marks and results were recalculated.');
    } catch (e) {
      toast.error(errMsg(e));
    }
  };

  if (!grades) return <Loading />;
  return (
    <>
      <PageHeader title="Grading Rules" subtitle="Configure grades, grade points and the pass mark">
        <button className="btn-primary" onClick={save}><Save size={16} /> Save Changes</button>
      </PageHeader>

      <Card title="Pass Criteria" className="mb-6 max-w-xl">
        <label className="label">Minimum total marks to PASS a subject (out of 100)</label>
        <input type="number" min="0" max="100" className="input w-32" value={passMark} onChange={(e) => setPassMark(e.target.value)} />
      </Card>

      <Card title="Grade Table" className="max-w-xl">
        <table className="table">
          <thead><tr><th>Grade</th><th>Minimum Marks</th><th>Grade Point</th><th></th></tr></thead>
          <tbody>
            {grades.map((g, i) => (
              <tr key={i}>
                <td><input className="input w-24" value={g.grade} onChange={(e) => change(i, 'grade', e.target.value)} /></td>
                <td><input type="number" min="0" max="100" className="input w-28" value={g.minMarks} onChange={(e) => change(i, 'minMarks', e.target.value)} /></td>
                <td><input type="number" min="0" max="10" step="0.5" className="input w-28" value={g.gradePoint} onChange={(e) => change(i, 'gradePoint', e.target.value)} /></td>
                <td><button className="text-red-600 hover:text-red-800" onClick={() => setGrades(grades.filter((_, idx) => idx !== i))}><Trash2 size={16} /></button></td>
              </tr>
            ))}
          </tbody>
        </table>
        <button className="btn-secondary btn-sm mt-3" onClick={() => setGrades([...grades, { grade: '', minMarks: 0, gradePoint: 0 }])}>
          <Plus size={14} /> Add Grade
        </button>
        <p className="mt-4 text-xs text-slate-500">
          A mark gets the grade with the highest "minimum marks" that it reaches. Grade "F" (or marks below the pass mark) means FAIL with grade point 0.
        </p>
      </Card>
    </>
  );
}
