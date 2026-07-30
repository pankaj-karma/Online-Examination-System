import { useEffect, useRef, useState, type RefObject } from 'react';
import { uploadSnapshot, type FaceStatus } from '../services/proctoringService';
import type { FaceViolations } from '../types';
import { getErrorMessage } from '../utils/helpers';

export type UiFaceStatus = 'loading' | 'ok' | 'no_face' | 'multiple';
type ViolationKind = keyof FaceViolations;

export interface UseWebcamResult {
  videoRef: RefObject<HTMLVideoElement | null>;
  canvasRef: RefObject<HTMLCanvasElement | null>;
  camOk: boolean | null;
  faceStatus: UiFaceStatus;
  violations: FaceViolations;
}

/**
 * Webcam hook — returns { videoRef, canvasRef, camOk, faceStatus, violations }.
 * Requests camera access only when examId is provided (proctored exam context).
 * Captures a frame every check interval and sends it to the backend's face
 * detector (POST /api/proctoring/snapshot/{examId}). Pass examId as
 * null/undefined for a preview-only context with no detection calls.
 */
export function useWebcam(examId: number | null | undefined, onViolation?: (kind: ViolationKind) => void): UseWebcamResult {
  const videoRef = useRef<HTMLVideoElement>(null);
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const streamRef = useRef<MediaStream | null>(null);
  const itvRef = useRef<ReturnType<typeof setInterval> | null>(null);
  const [camOk, setCamOk] = useState<boolean | null>(null);
  const [faceStatus, setFaceStatus] = useState<UiFaceStatus>('loading');
  const [violations, setViolations] = useState<FaceViolations>({ noFace: 0, multi: 0 });
  const checkingRef = useRef(false); // in-flight guard

  // Request camera only in a proctored context (examId present).
  useEffect(() => {
    if (examId == null) {
      setCamOk(false);
      setFaceStatus('ok');
      return;
    }
    if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
      console.warn('[WebcamMonitor] mediaDevices not available. Ensure the page is served over HTTPS or localhost.');
      setCamOk(false);
      return;
    }
    let cancelled = false;
    navigator.mediaDevices.getUserMedia({ video: { width: 280, height: 210 } })
      .then(async stream => {
        if (cancelled) { stream.getTracks().forEach(t => t.stop()); return; }
        while (!videoRef.current) {
          await new Promise(r => setTimeout(r, 20));
          if (cancelled) { stream.getTracks().forEach(t => t.stop()); return; }
        }
        streamRef.current = stream;
        videoRef.current.srcObject = stream;
        setCamOk(true);
      })
      .catch((err: DOMException) => {
        if (err.name === 'NotAllowedError' || err.name === 'PermissionDeniedError') {
          console.warn('[WebcamMonitor] Camera permission denied by user.');
        } else if (err.name === 'NotFoundError' || err.name === 'DevicesNotFoundError') {
          console.warn('[WebcamMonitor] No camera device found.');
        } else {
          console.warn('[WebcamMonitor] Camera error:', err.name, err.message);
        }
        setCamOk(false);
      });
    return () => {
      cancelled = true;
      if (streamRef.current) {
        streamRef.current.getTracks().forEach(t => t.stop());
        streamRef.current = null;
      }
      if (videoRef.current) videoRef.current.srcObject = null;
      if (itvRef.current) clearInterval(itvRef.current);
    };
  }, [examId]);

  useEffect(() => {
    if (!camOk) return;

    const drawBox = (status: UiFaceStatus) => {
      if (!canvasRef.current || !videoRef.current) return;
      const ctx = canvasRef.current.getContext('2d');
      if (!ctx) return;
      canvasRef.current.width = videoRef.current.videoWidth || 280;
      canvasRef.current.height = videoRef.current.videoHeight || 210;
      ctx.clearRect(0, 0, canvasRef.current.width, canvasRef.current.height);
      if (status === 'ok') { ctx.strokeStyle = '#10d9a0'; ctx.lineWidth = 2.5; ctx.strokeRect(50, 15, 110, 140); }
      else if (status === 'multiple') { ctx.strokeStyle = '#f94560'; ctx.lineWidth = 2.5; ctx.strokeRect(50, 15, 110, 140); ctx.strokeRect(165, 20, 95, 130); }
    };

    const captureAndCheck = async () => {
      if (!videoRef.current || checkingRef.current) return;
      const snap = document.createElement('canvas');
      snap.width = videoRef.current.videoWidth || 280;
      snap.height = videoRef.current.videoHeight || 210;
      const ctx = snap.getContext('2d');
      if (!ctx) return;
      if (videoRef.current.readyState < 2) return;
      ctx.drawImage(videoRef.current, 0, 0, snap.width, snap.height);
      const dataUrl = snap.toDataURL('image/jpeg', 0.7);

      if (!examId) { setFaceStatus('ok'); return; } // preview-only context — no detection call
      checkingRef.current = true;
      try {
        const { faceStatus: real } = await uploadSnapshot(examId, dataUrl);
        setFaceStatus('ok');
        // Normalize backend's multi_face label to match UI copy.
        const normalized: UiFaceStatus = (real as FaceStatus) === 'multi_face' ? 'multiple' : (real as UiFaceStatus);
        setFaceStatus(normalized);
        drawBox(normalized);
        if (normalized === 'no_face') setViolations(v => { onViolation?.('noFace'); return { ...v, noFace: v.noFace + 1 }; });
        else if (normalized === 'multiple') setViolations(v => { onViolation?.('multi'); return { ...v, multi: v.multi + 1 }; });
      } catch (err) {
        // Skip this check on a network error rather than penalize the student.
        console.warn('[WebcamMonitor] Snapshot check failed:', getErrorMessage(err));
      } finally {
        checkingRef.current = false;
      }
    };

    // Poll every 10s — each check is a real round trip + server-side face detection.
    captureAndCheck();
    itvRef.current = setInterval(captureAndCheck, 10000);
    return () => { if (itvRef.current) clearInterval(itvRef.current); };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [camOk, examId]);

  return { videoRef, canvasRef, camOk, faceStatus, violations };
}
