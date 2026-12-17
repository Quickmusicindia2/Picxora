/**
 * Binary-safe multipart/form-data parser for Node.js IncomingMessage.
 * Supports text fields and file uploads (e.g. from OkHttp/Retrofit MultipartBody).
 */

const MAX_MULTIPART_BYTES = 12 * 1024 * 1024; // 12 MB

export async function readRawBody(req, maxBytes = MAX_MULTIPART_BYTES) {
  return new Promise((resolve, reject) => {
    const chunks = [];
    let total = 0;
    req.on('data', (chunk) => {
      total += chunk.length;
      if (total > maxBytes) {
        req.destroy();
        const err = new Error('Payload too large');
        err.statusCode = 413;
        reject(err);
        return;
      }
      chunks.push(chunk);
    });
    req.on('end', () => resolve(Buffer.concat(chunks)));
    req.on('error', reject);
  });
}

export function extractBoundary(contentType = '') {
  const match = /boundary=(?:"([^"]+)"|([^;\s]+))/i.exec(contentType);
  return match ? (match[1] || match[2]) : null;
}

export async function parseMultipartForm(req) {
  const contentType = req.headers['content-type'] || '';
  const boundary = extractBoundary(contentType);
  if (!boundary) {
    const err = new Error('Missing multipart boundary');
    err.statusCode = 400;
    throw err;
  }

  const body = await readRawBody(req);
  const boundaryBuf = Buffer.from(`--${boundary}`, 'latin1');
  const fields = {};
  const files = {};

  let pos = body.indexOf(boundaryBuf);
  if (pos === -1) {
    return { fields, files };
  }

  while (pos !== -1) {
    const nextBoundary = body.indexOf(boundaryBuf, pos + boundaryBuf.length);
    if (nextBoundary === -1) break;

    // Slice part between boundary markers
    let partStart = pos + boundaryBuf.length;
    if (body[partStart] === 0x0d && body[partStart + 1] === 0x0a) {
      partStart += 2;
    } else if (body[partStart] === 0x0a) {
      partStart += 1;
    }

    let partEnd = nextBoundary;
    if (body[partEnd - 2] === 0x0d && body[partEnd - 1] === 0x0a) {
      partEnd -= 2;
    } else if (body[partEnd - 1] === 0x0a) {
      partEnd -= 1;
    }

    if (partEnd > partStart) {
      const partBuf = body.subarray(partStart, partEnd);
      const headerEndCrlf = partBuf.indexOf(Buffer.from('\r\n\r\n', 'latin1'));
      const headerEndLf = partBuf.indexOf(Buffer.from('\n\n', 'latin1'));
      let headerEnd = -1;
      let sepLen = 0;
      if (headerEndCrlf !== -1 && (headerEndLf === -1 || headerEndCrlf < headerEndLf)) {
        headerEnd = headerEndCrlf;
        sepLen = 4;
      } else if (headerEndLf !== -1) {
        headerEnd = headerEndLf;
        sepLen = 2;
      }

      if (headerEnd !== -1) {
        const headerStr = partBuf.subarray(0, headerEnd).toString('utf8');
        const contentBuf = partBuf.subarray(headerEnd + sepLen);
        const dispositionLine = headerStr
          .split(/\r?\n/)
          .find((l) => /^content-disposition:/i.test(l));

        if (dispositionLine) {
          const nameMatch = /name="([^"]+)"/i.exec(dispositionLine);
          const fileMatch = /filename="([^"]*)"/i.exec(dispositionLine);
          const ctLine = headerStr
            .split(/\r?\n/)
            .find((l) => /^content-type:/i.test(l));
          const partContentType = ctLine ? ctLine.split(':')[1].trim() : 'application/octet-stream';

          if (nameMatch) {
            const fieldName = nameMatch[1];
            if (fileMatch && fileMatch[1] !== '') {
              files[fieldName] = {
                fieldName,
                filename: fileMatch[1],
                contentType: partContentType,
                data: contentBuf,
              };
            } else if (!fileMatch) {
              fields[fieldName] = contentBuf.toString('utf8');
            }
          }
        }
      }
    }

    // Check for closing boundary '--'
    const afterNext = nextBoundary + boundaryBuf.length;
    if (body[afterNext] === 0x2d && body[afterNext + 1] === 0x2d) {
      break;
    }
    pos = nextBoundary;
  }

  return { fields, files };
}
