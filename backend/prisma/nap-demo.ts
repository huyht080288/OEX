// Nạp dữ liệu demo. "npm run dev" tự chạy file này sau seed.ts, trước khi bật backend.
// Ngày giờ tính từ lúc chạy, nên mỗi lần bật backend đề thi lại mở và lượt thi lại đầy.
import { PrismaClient, AttemptStatus, Difficulty, ExamStatus } from '@prisma/client';
import {
  seedUuid,
  SEED_TEACHER_ID,
  SEED_STUDENT1_ID,
  SEED_STUDENT2_ID,
  SEED_EXTRA_STUDENT_IDS,
  SEED_ALL_EXAM_IDS,
  SEED_ALL_ATTEMPT_IDS,
} from './seed-data.js';
import { DS_MON_DEMO } from './du-lieu-demo.js';

const prisma = new PrismaClient();
const PHUT = 60 * 1000;
const NGAY = 24 * 60 * PHUT;
const SO_LUOT_THI = 10;
const dsHocSinh = [SEED_STUDENT1_ID, SEED_STUDENT2_ID, ...SEED_EXTRA_STUDENT_IDS];

// Mỗi loại dữ liệu có một dãy id cố định, nên chạy lại là ghi đè, không bị trùng
const idCauHoi = (mon: number, cau: number) => seedUuid(0x10000 + mon * 0x100 + cau);
const idDapAn = (mon: number, cau: number, i: number) => seedUuid(0x20000 + mon * 0x1000 + cau * 0x10 + i);
const idBaiGiang = (mon: number, bai: number) => seedUuid(0x30000 + mon * 0x100 + bai);
const idDeThi = (mon: number, de: number) => seedUuid(0x40000 + mon * 0x100 + de);

async function main() {
  const bayGio = Date.now();

  // Xóa các bài làm cũ của đề mẫu để học sinh có lại đủ lượt thi
  const dsIdDe = DS_MON_DEMO.flatMap((_, mon) => [idDeThi(mon, 0), idDeThi(mon, 1)]);
  await prisma.examAttempt.deleteMany({
    where: {
      assignment: { examId: { in: [...SEED_ALL_EXAM_IDS, ...dsIdDe] } },
      id: { notIn: SEED_ALL_ATTEMPT_IDS },
    },
  });
  await prisma.exam.updateMany({
    where: { id: { in: SEED_ALL_EXAM_IDS } },
    data: { maxAttempts: SO_LUOT_THI },
  });

  for (let mon = 0; mon < DS_MON_DEMO.length; mon++) {
    const { id: subjectId, ten, baiGiang, cauHoi } = DS_MON_DEMO[mon];

    for (let i = 0; i < baiGiang.length; i++) {
      const data = { subjectId, title: baiGiang[i].tieuDe, content: baiGiang[i].noiDung, orderIndex: i + 1 };
      const id = idBaiGiang(mon, i);
      await prisma.lecture.upsert({ where: { id }, update: data, create: { id, ...data } });
    }

    for (let i = 0; i < cauHoi.length; i++) {
      const [content, dapAn, viTriDung, points] = cauHoi[i];
      const data = { subjectId, content, points, difficulty: Difficulty.MEDIUM, createdBy: SEED_TEACHER_ID };
      const id = idCauHoi(mon, i);
      await prisma.question.upsert({ where: { id }, update: data, create: { id, ...data } });
      await prisma.questionOption.deleteMany({ where: { questionId: id } });
      await prisma.questionOption.createMany({
        data: dapAn.map((noiDung, j) => ({
          id: idDapAn(mon, i, j),
          questionId: id,
          label: 'ABCD'[j],
          content: noiDung,
          isCorrect: j === viTriDung,
        })),
      });
    }

    // Mỗi môn 2 đề: kiểm tra (5 câu đầu) và ôn tập (tất cả các câu)
    const dsDe = [
      { title: `Kiểm tra 15 phút - ${ten}`, durationMinutes: 15, soCau: 5 },
      { title: `Ôn tập cuối kỳ - ${ten}`, durationMinutes: 45, soCau: cauHoi.length },
    ];
    for (let de = 0; de < dsDe.length; de++) {
      const { soCau, ...thongTin } = dsDe[de];
      const examId = idDeThi(mon, de);
      const data = {
        ...thongTin,
        subjectId,
        openAt: new Date(bayGio - 7 * NGAY),
        closeAt: new Date(bayGio + 30 * NGAY),
        maxAttempts: SO_LUOT_THI,
        showAnswersAfterSubmit: true,
        status: ExamStatus.PUBLISHED,
        createdBy: SEED_TEACHER_ID,
      };
      await prisma.exam.upsert({ where: { id: examId }, update: data, create: { id: examId, ...data } });

      await prisma.examQuestion.deleteMany({ where: { examId } });
      await prisma.examQuestion.createMany({
        data: cauHoi.slice(0, soCau).map((_, i) => ({ examId, questionId: idCauHoi(mon, i), orderIndex: i + 1 })),
      });

      // Giao đề cho mọi học sinh mẫu
      for (const studentId of dsHocSinh) {
        const giaoBai = { assignedBy: SEED_TEACHER_ID, assignedAt: new Date(bayGio - (mon * 2 + de) * PHUT) };
        const { id: assignmentId } = await prisma.examAssignment.upsert({
          where: { examId_studentId: { examId, studentId } },
          update: giaoBai,
          create: { examId, studentId, ...giaoBai },
        });

        // Đề kiểm tra có sẵn một bài đã nộp (sai câu 3) để xem được kết quả ngay
        if (de === 0) {
          const batDau = bayGio - (mon + 1) * NGAY;
          const dsCau = cauHoi.slice(0, soCau);
          const tongDiem = dsCau.reduce((tong, cau) => tong + cau[3], 0);
          await prisma.examAttempt.create({
            data: {
              assignmentId,
              startedAt: new Date(batDau),
              expiresAt: new Date(batDau + 15 * PHUT),
              submittedAt: new Date(batDau + 10 * PHUT),
              score: tongDiem - dsCau[2][3],
              maxScore: tongDiem,
              status: AttemptStatus.SUBMITTED,
              answers: {
                create: dsCau.map(([, , viTriDung], i) => ({
                  questionId: idCauHoi(mon, i),
                  selectedOptionId: idDapAn(mon, i, i === 2 ? (viTriDung + 1) % 4 : viTriDung),
                  isCorrect: i !== 2,
                })),
              },
            },
          });
        }
      }
    }
  }

  console.log('Đã nạp dữ liệu demo mới.');
}

main()
  .catch((e) => {
    console.error(e);
    process.exitCode = 1;
  })
  .finally(() => prisma.$disconnect());
