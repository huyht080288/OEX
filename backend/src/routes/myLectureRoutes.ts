import { Router } from 'express';
import { Role } from '@prisma/client';
import * as lectureController from '../controllers/lectureController.js';
import { authMiddleware, requireRole } from '../middleware/auth.js';

const router = Router();

router.use(authMiddleware, requireRole(Role.STUDENT));

router.get('/', lectureController.listMyLectures);

export default router;
