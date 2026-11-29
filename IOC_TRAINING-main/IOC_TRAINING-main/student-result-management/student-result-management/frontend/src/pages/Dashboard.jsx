import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid,
  PieChart, Pie, Cell, Legend, LineChart, Line,
} from 'recharts';
import { GraduationCap, Users, BookOpen, FileText, Percent, ClipboardList, CheckCircle2, Clock } from 'lucide-react';
import api, { errMsg } from '../api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../components/Toast';
import { Badge, Card, Empty, Loading, PageHeader, StatCard } from '../components/ui';

const fmt = (d) => (d ? new Date(d).toLocaleString() : '');

function useLoad(url) {
  const [data, setData] = useState(null);
  const toast = useToast();
  useEffect(() => {
    api.get(url).then((r) => setData(r.data)).catch((e) => toast.error(errMsg(e)));
    // eslint-disable-next-line
  }, [url]);
  return data;
}

const Activities = ({ items, title }) => (
  <Card title={title}>
    {items.length === 0 ? <Empty text="No activity yet" /> : (
      <ul className="divide-y divide-slate-100">
        {items.map((a, i) => (
          <li key={i} className="py-2 text-sm">
            <p>{a.message}</p>
            <p className="text-xs text-slate-400">{fmt(a.createdAt)}</p>
          </li>
        ))}
      </ul>
    )}
  </Card>
);

function AdminDashboard() {
  const d = useLoad('/dashboard/admin');
  if (!d) return <Loading />;
  const pie = [
    { name: 'Pass', value: d.passCount, color: '#16a34a' },
    { name: 'Fail', value: d.failCount, color: '#dc2626' },
  ];
  return (
    <>
      <PageHeader title="Admin Dashboard" subtitle="Overview of the examination system" />
      <div className="mb-6 grid gap-4 sm:grid-cols-2 xl:grid-cols-5">
        <StatCard icon={GraduationCap} label="Total Students" value={d.totalStudents} />
        <StatCard icon={Users} label="Total Faculty" value={d.totalFaculty} />
        <StatCard icon={BookOpen} label="Total Subjects" value={d.totalSubjects} />
        <StatCard icon={FileText} label="Total Results" value={d.totalResults} />
        <StatCard icon={Percent} label="Pass Percentage" value={`${d.passPercentage}%`} />
      </div>
      <div className="mb-6 grid gap-4 lg:grid-cols-3">
        <Card title="Pass / Fail">
          {d.totalResults === 0 ? <Empty text="No results generated yet" /> : (
            <div className="h-64">
              <ResponsiveContainer>
                <PieChart>
                  <Pie data={pie} dataKey="value" nameKey="name" outerRadius={80} label>
                    {pie.map((p) => <Cell key={p.name} fill={p.color} />)}
                  </Pie>
                  <Legend />
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            </div>
          )}
        </Card>
        <Card title="Grade Distribution">
          <div className="h-64">
            <ResponsiveContainer>
              <BarChart data={d.gradeDistribution}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="grade" />
                <YAxis allowDecimals={false} />
                <Tooltip />
                <Bar dataKey="count" fill="#2563eb" name="Students" />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Card>
        <Card title="Average Marks by Subject">
          <div className="h-64">
            <ResponsiveContainer>
              <BarChart data={d.subjectPerformance}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="code" />
                <YAxis domain={[0, 100]} />
                <Tooltip />
                <Bar dataKey="average" fill="#0ea5e9" name="Average" />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Card>
      </div>
      <Activities title="Recent Activities" items={d.recentActivities} />
    </>
  );
}

function FacultyDashboard() {
  const d = useLoad('/dashboard/faculty');
  if (!d) return <Loading />;
  return (
    <>
      <PageHeader title="Faculty Dashboard" subtitle={`Welcome, ${d.facultyName}`}>
        <Link to="/marks" className="btn-primary"><ClipboardList size={16} /> Enter Marks</Link>
      </PageHeader>
      <div className="mb-6 grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard icon={BookOpen} label="Assigned Subjects" value={d.assignedSubjects} />
        <StatCard icon={GraduationCap} label="Total Students" value={d.totalStudents} />
        <StatCard icon={Clock} label="Marks Pending" value={d.marksPending} />
        <StatCard icon={CheckCircle2} label="Marks Submitted" value={d.marksSubmitted} />
      </div>
      <Card title="Subject-wise Performance">
        {d.subjects.length === 0 ? <Empty text="No subjects assigned yet" /> : (
          <>
            <div className="mb-4 h-64">
              <ResponsiveContainer>
                <BarChart data={d.subjects}>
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
                <thead><tr><th>Code</th><th>Subject</th><th>Students</th><th>Submitted</th><th>Average</th><th>Pass %</th></tr></thead>
                <tbody>
                  {d.subjects.map((s) => (
                    <tr key={s.subjectId}><td>{s.code}</td><td>{s.name}</td><td>{s.students}</td><td>{s.evaluated}</td><td>{s.average}</td><td>{s.passPercentage}%</td></tr>
                  ))}
                </tbody>
              </table>
            </div>
          </>
        )}
      </Card>
    </>
  );
}

function StudentDashboard() {
  const d = useLoad('/dashboard/student');
  if (!d) return <Loading />;
  const info = [
    ['Student Name', d.name], ['Register Number', d.registerNumber], ['Department', d.department],
    ['Current Semester', d.semester],
    [`SGPA${d.latestResultSemester ? ` (Sem ${d.latestResultSemester})` : ''}`, d.sgpa?.toFixed(2) ?? '-'],
    ['CGPA', d.cgpa?.toFixed(2) ?? '-'],
  ];
  return (
    <>
      <PageHeader title="Student Dashboard" subtitle={`Welcome, ${d.name}`}>
        <Link to="/results" className="btn-primary"><FileText size={16} /> View Results</Link>
      </PageHeader>
      <div className="mb-6 grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
        {info.map(([label, value]) => (
          <div key={label} className="card">
            <p className="text-sm text-slate-500">{label}</p>
            <p className="text-lg font-semibold text-slate-800">{value}</p>
          </div>
        ))}
      </div>
      <div className="mb-6 grid gap-4 lg:grid-cols-3">
        <Card title="Recent Examination Results" className="lg:col-span-2">
          {d.recentResults.length === 0 ? <Empty text="No published results yet" /> : (
            <div className="table-wrap">
              <table className="table">
                <thead><tr><th>Code</th><th>Subject</th><th>Total</th><th>Grade</th><th>Result</th></tr></thead>
                <tbody>
                  {d.recentResults.map((m) => (
                    <tr key={m.id}><td>{m.subjectCode}</td><td>{m.subjectName}</td><td>{m.totalMarks}</td><td>{m.grade}</td><td><Badge value={m.status} /></td></tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Card>
        <Card title="SGPA / CGPA Trend">
          {d.trend.length === 0 ? <Empty text="No data yet" /> : (
            <div className="h-56">
              <ResponsiveContainer>
                <LineChart data={d.trend}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="semester" />
                  <YAxis domain={[0, 10]} />
                  <Tooltip />
                  <Legend />
                  <Line type="monotone" dataKey="sgpa" stroke="#2563eb" name="SGPA" />
                  <Line type="monotone" dataKey="cgpa" stroke="#16a34a" name="CGPA" />
                </LineChart>
              </ResponsiveContainer>
            </div>
          )}
        </Card>
      </div>
      <Activities title="Notifications" items={d.notifications} />
    </>
  );
}

export default function Dashboard() {
  const { user } = useAuth();
  if (user.role === 'ADMIN') return <AdminDashboard />;
  if (user.role === 'FACULTY') return <FacultyDashboard />;
  return <StudentDashboard />;
}
