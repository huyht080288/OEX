import { describe, it, expect, afterAll } from 'vitest';
import request from 'supertest';
import { app } from './setup.js';
import { authHeader, loginAs } from './helpers/auth.js';
import { prisma } from '../src/lib/prisma.js';
import { SEED_SUBJECT_ID, SEED_SUBJECT2_ID } from '../prisma/seed-data.ts';

describe('Lectures API (Student)', () => {
  const ids: string[] = [];

  afterAll(async () => {
    await prisma.lecture.deleteMany({ where: { id: { in: ids } } });
  });

  it('GET /my-lectures — only subjects with an assigned exam', async () => {
    for (const subjectId of [SEED_SUBJECT_ID, SEED_SUBJECT2_ID]) {
      const lecture = await prisma.lecture.create({
        data: { subjectId, title: 'Test', content: 'Content', orderIndex: 1 },
      });
      ids.push(lecture.id);
    }
    const { token } = await loginAs('student1');

    const res = await request(app).get('/api/v1/my-lectures').set(authHeader(token));

    expect(res.status).toBe(200);
    const found = res.body.data.map((l: { id: string }) => l.id);
    expect(found).toContain(ids[0]);
    expect(found).not.toContain(ids[1]);
  });

  it('GET /my-lectures — teacher receives 403', async () => {
    const { token } = await loginAs('teacher');
    const res = await request(app).get('/api/v1/my-lectures').set(authHeader(token));
    expect(res.status).toBe(403);
  });
});
