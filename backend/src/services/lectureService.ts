import { prisma } from '../lib/prisma.js';

/** Lectures of every subject in which the student has an assigned exam. */
export async function listMyLectures(studentId: string) {
  const lectures = await prisma.lecture.findMany({
    where: { subject: { exams: { some: { assignments: { some: { studentId } } } } } },
    include: { subject: true },
    orderBy: [{ subject: { code: 'asc' } }, { orderIndex: 'asc' }],
  });

  return lectures.map((l) => ({
    id: l.id,
    subjectName: l.subject.name,
    title: l.title,
    content: l.content,
  }));
}
