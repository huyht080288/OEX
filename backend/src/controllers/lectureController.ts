import { Request, Response, NextFunction } from 'express';
import * as lectureService from '../services/lectureService.js';
import { successResponse } from '../lib/errors.js';

export async function listMyLectures(req: Request, res: Response, next: NextFunction): Promise<void> {
  try {
    const data = await lectureService.listMyLectures(req.user!.id);
    res.json(successResponse(data));
  } catch (err) {
    next(err);
  }
}
