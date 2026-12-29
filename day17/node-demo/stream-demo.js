// Streams move data in chunks; useful for large files.
import { createReadStream } from 'node:fs';
const stream = createReadStream(new URL('./students.json', import.meta.url), { encoding: 'utf8' });
stream.on('data', chunk => console.log('Received chunk:', chunk));
stream.on('error', err => console.error('Stream error:', err.message));
stream.on('end', () => console.log('Stream complete.'));
