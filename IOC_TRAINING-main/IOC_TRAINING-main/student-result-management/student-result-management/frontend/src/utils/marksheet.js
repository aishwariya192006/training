import jsPDF from 'jspdf';
import autoTable from 'jspdf-autotable';

/** Generates and downloads the PDF mark sheet of one semester result. */
export function downloadMarksheet(result) {
  const doc = new jsPDF();
  const w = doc.internal.pageSize.getWidth();

  doc.setFontSize(18);
  doc.setTextColor(30, 64, 175);
  doc.text('SEMESTER MARK SHEET', w / 2, 20, { align: 'center' });
  doc.setFontSize(10);
  doc.setTextColor(100);
  doc.text('Student Result Management System', w / 2, 27, { align: 'center' });
  doc.setDrawColor(30, 64, 175);
  doc.line(14, 31, w - 14, 31);

  doc.setTextColor(30);
  doc.setFontSize(11);
  doc.text(`Name: ${result.studentName}`, 14, 41);
  doc.text(`Register No: ${result.registerNumber}`, 14, 48);
  doc.text(`Department: ${result.department}`, w / 2, 41);
  doc.text(`Semester: ${result.semesterNumber}`, w / 2, 48);

  autoTable(doc, {
    startY: 56,
    head: [['Code', 'Subject', 'Credits', 'Internal', 'External', 'Total', 'Grade', 'Result']],
    body: result.subjects.map((s) => [
      s.subjectCode, s.subjectName, s.credits, s.internalMarks, s.externalMarks, s.totalMarks, s.grade, s.status,
    ]),
    headStyles: { fillColor: [30, 64, 175] },
    styles: { fontSize: 10 },
  });

  let y = doc.lastAutoTable.finalY + 12;
  doc.setFontSize(11);
  doc.text(`Total Marks: ${result.totalMarks}`, 14, y);
  doc.text(`SGPA: ${result.sgpa?.toFixed(2)}`, 70, y);
  doc.text(`CGPA: ${result.cgpa?.toFixed(2)}`, 115, y);
  doc.text(`Result: ${result.status}`, 160, y);

  doc.setFontSize(9);
  doc.setTextColor(120);
  doc.text('This is a computer generated mark sheet.', 14, y + 20);

  doc.save(`Marksheet_${result.registerNumber}_Sem${result.semesterNumber}.pdf`);
}
