/**
 * Image utility functions for the Mo-Butterfly offline sync pipeline.
 * Provides canvas-based JPEG compression and human-readable byte formatting.
 */

export interface CompressionResult {
  blob: Blob;
  fileName: string;
  wasCompressed: boolean;
  originalSize: number;
  compressedSize: number;
}

export interface CompressionOptions {
  maxWidth: number;
  maxHeight: number;
  quality: number; // 0–1, e.g. 0.85
}

const DEFAULT_OPTIONS: CompressionOptions = {
  maxWidth: 1600,
  maxHeight: 1600,
  quality: 0.85
};

/**
 * Compress an image File using an off-screen Canvas, scaling it down to fit
 * within maxWidth × maxHeight while preserving aspect ratio.
 *
 * @param file     The original image File (JPEG, PNG, WebP, etc.)
 * @param options  Compression options (defaults to 1600×1600 @ 85% JPEG quality)
 * @returns        A CompressionResult with the compressed Blob and metadata
 */
export async function compressImage(
  file: File,
  options: Partial<CompressionOptions> = {}
): Promise<CompressionResult> {
  const opts: CompressionOptions = { ...DEFAULT_OPTIONS, ...options };
  const originalSize = file.size;

  return new Promise<CompressionResult>((resolve, reject) => {
    const img = new Image();
    const objectUrl = URL.createObjectURL(file);

    img.onload = () => {
      URL.revokeObjectURL(objectUrl);

      // Compute scaled dimensions
      let { width, height } = img;
      if (width > opts.maxWidth || height > opts.maxHeight) {
        const scale = Math.min(opts.maxWidth / width, opts.maxHeight / height);
        width = Math.round(width * scale);
        height = Math.round(height * scale);
      }

      const canvas = document.createElement('canvas');
      canvas.width = width;
      canvas.height = height;

      const ctx = canvas.getContext('2d');
      if (!ctx) {
        reject(new Error('Could not obtain 2D canvas context'));
        return;
      }

      ctx.drawImage(img, 0, 0, width, height);

      canvas.toBlob(
        (blob) => {
          if (!blob) {
            reject(new Error('Canvas toBlob returned null'));
            return;
          }

          const baseName = file.name.replace(/\.[^.]+$/, '');
          const fileName = `${baseName}.jpg`;

          resolve({
            blob,
            fileName,
            wasCompressed: blob.size < originalSize,
            originalSize,
            compressedSize: blob.size
          });
        },
        'image/jpeg',
        opts.quality
      );
    };

    img.onerror = () => {
      URL.revokeObjectURL(objectUrl);
      reject(new Error(`Failed to load image: ${file.name}`));
    };

    img.src = objectUrl;
  });
}

/**
 * Format a byte count into a human-readable string, e.g. "1.46 MB".
 *
 * @param bytes     Number of bytes
 * @param decimals  Decimal places (default: 2)
 */
export function formatBytes(bytes: number, decimals = 2): string {
  if (bytes === 0) return '0 Bytes';

  const k = 1024;
  const dm = decimals < 0 ? 0 : decimals;
  const sizes = ['Bytes', 'KB', 'MB', 'GB', 'TB'];

  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return `${parseFloat((bytes / Math.pow(k, i)).toFixed(dm))} ${sizes[i]}`;
}
