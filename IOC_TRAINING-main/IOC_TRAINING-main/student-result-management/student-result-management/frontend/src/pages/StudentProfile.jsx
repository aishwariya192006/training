import { useEffect, useState } from 'react';
import { UserCircle } from 'lucide-react';
import api, { errMsg } from '../api';
import { useToast } from '../components/Toast';
import { Card, Loading, PageHeader } from '../components/ui';

export default function StudentProfile() {
  const toast = useToast();
  const [s, setS] = useState(null);

  useEffect(() => {
    api.get('/students/me').then((r) => setS(r.data)).catch((e) => toast.error(errMsg(e)));
    // eslint-disable-next-line
  }, []);

  if (!s) return <Loading />;
  const rows = [
    ['Register Number', s.registerNumber], ['Full Name', s.name], ['Department', s.departmentName],
    ['Current Semester', s.semesterNumber], ['Email', s.email || '-'], ['Phone', s.phone || '-'],
  ];
  return (
    <>
      <PageHeader title="My Profile" subtitle="Your personal details" />
      <Card className="max-w-2xl">
        <div className="mb-6 flex items-center gap-4">
          <div className="rounded-full bg-blue-100 p-4 text-blue-700"><UserCircle size={40} /></div>
          <div>
            <p className="text-lg font-semibold">{s.name}</p>
            <p className="text-sm text-slate-500">{s.registerNumber}</p>
          </div>
        </div>
        <dl className="grid gap-4 sm:grid-cols-2">
          {rows.map(([k, v]) => (
            <div key={k}>
              <dt className="text-xs uppercase text-slate-400">{k}</dt>
              <dd className="font-medium text-slate-800">{v}</dd>
            </div>
          ))}
        </dl>
      </Card>
    </>
  );
}
