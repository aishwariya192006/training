import { Download } from 'lucide-react';
import { downloadMarksheet } from '../utils/marksheet';
import { Badge } from './ui';

/** Subject-wise marks of one semester result + SGPA / CGPA + mark sheet download. */
export default function ResultDetail({ result, showPublished = false }) {
  return (
    <div>
      <div className="mb-3 flex flex-wrap items-center justify-between gap-2">
        <div>
          <h3 className="font-semibold text-slate-800">Semester {result.semesterNumber}</h3>
          <p className="text-sm text-slate-500">{result.studentName} ({result.registerNumber}) - {result.department}</p>
        </div>
        <div className="flex items-center gap-2">
          {showPublished && <Badge value={result.published ? 'Published' : 'Unpublished'} />}
          <Badge value={result.status} />
          <button className="btn-primary btn-sm" onClick={() => downloadMarksheet(result)}>
            <Download size={14} /> Mark Sheet
          </button>
        </div>
      </div>

      <div className="table-wrap">
        <table className="table">
          <thead>
            <tr><th>Code</th><th>Subject</th><th>Credits</th><th>Internal</th><th>External</th><th>Total</th><th>Grade</th><th>Result</th></tr>
          </thead>
          <tbody>
            {result.subjects.map((s) => (
              <tr key={s.id}>
                <td>{s.subjectCode}</td><td>{s.subjectName}</td><td>{s.credits}</td><td>{s.internalMarks}</td>
                <td>{s.externalMarks}</td><td className="font-medium">{s.totalMarks}</td><td>{s.grade}</td><td><Badge value={s.status} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="mt-3 grid grid-cols-3 gap-3 text-center">
        <div className="rounded-md bg-blue-50 p-3"><p className="text-xs text-slate-500">Total Marks</p><p className="text-lg font-semibold">{result.totalMarks}</p></div>
        <div className="rounded-md bg-blue-50 p-3"><p className="text-xs text-slate-500">SGPA</p><p className="text-lg font-semibold">{result.sgpa?.toFixed(2)}</p></div>
        <div className="rounded-md bg-blue-50 p-3"><p className="text-xs text-slate-500">CGPA</p><p className="text-lg font-semibold">{result.cgpa?.toFixed(2)}</p></div>
      </div>
    </div>
  );
}
