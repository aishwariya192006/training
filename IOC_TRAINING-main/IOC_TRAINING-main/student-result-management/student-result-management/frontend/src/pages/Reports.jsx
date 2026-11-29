import { useEffect, useState } from 'react';
import { ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid, Legend } from 'recharts';
import api, { errMsg } from '../api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../components/Toast';
import { Card, Empty, Loading, PageHeader } from '../components/ui';

export default function Reports() {
  const { user } = useAuth();
  const toast = useToast();
  const [subjects, setSubjects] = useState(null);
  const [depts, setDepts] = useState([]);

  useEffect(() => {
    api.get('/reports/subjects').then((r) => setSubjects(r.data)).catch((e) => toast.error(errMsg(e)));
    if (user.role === 'ADMIN') api.get('/reports/departments').then((r) => setDepts(r.data));
    // eslint-disable-next-line
  }, []);

  if (!subjects) return <Loading />;
  return (
    <>
      <PageHeader title="Reports" subtitle="Subject-wise and department-wise performance (submitted marks only)" />

      <Card title="Subject-wise Performance" className="mb-6">
        {subjects.length === 0 ? <Empty text="No subjects available" /> : (
          <>
            <div className="mb-4 h-72">
              <ResponsiveContainer>
                <BarChart data={subjects}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="code" />
                  <YAxis domain={[0, 100]} />
                  <Tooltip />
                  <Legend />
                  <Bar dataKey="average" fill="#2563eb" name="Average marks" />
                  <Bar dataKey="passPercentage" fill="#16a34a" name="Pass %" />
                </BarChart>
              </ResponsiveContainer>
            </div>
            <div className="table-wrap">
              <table className="table">
                <thead><tr><th>Code</th><th>Subject</th><th>Students</th><th>Marks Submitted</th><th>Average</th><th>Highest</th><th>Pass %</th></tr></thead>
                <tbody>
                  {subjects.map((s) => (
                    <tr key={s.subjectId}>
                      <td className="font-medium">{s.code}</td><td>{s.name}</td><td>{s.students}</td><td>{s.evaluated}</td>
                      <td>{s.average}</td><td>{s.highest}</td><td>{s.passPercentage}%</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </>
        )}
      </Card>

      {user.role === 'ADMIN' && (
        <Card title="Department-wise Pass Percentage">
          {depts.length === 0 ? <Empty /> : (
            <div className="grid gap-4 lg:grid-cols-2">
              <div className="h-64">
                <ResponsiveContainer>
                  <BarChart data={depts}>
                    <CartesianGrid strokeDasharray="3 3" />
                    <XAxis dataKey="department" tick={{ fontSize: 11 }} />
                    <YAxis domain={[0, 100]} />
                    <Tooltip />
                    <Bar dataKey="passPercentage" fill="#0ea5e9" name="Pass %" />
                  </BarChart>
                </ResponsiveContainer>
              </div>
              <div className="table-wrap self-start">
                <table className="table">
                  <thead><tr><th>Department</th><th>Students</th><th>Marks Evaluated</th><th>Pass %</th></tr></thead>
                  <tbody>
                    {depts.map((d) => (
                      <tr key={d.department}><td>{d.department}</td><td>{d.students}</td><td>{d.evaluated}</td><td>{d.passPercentage}%</td></tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </Card>
      )}
    </>
  );
}
