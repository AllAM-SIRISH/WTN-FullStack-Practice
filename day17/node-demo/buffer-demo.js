// Buffer represents binary/raw bytes. Here it encodes and decodes a string.
import { Buffer } from 'node:buffer';
const bytes = Buffer.from('Iris Campus student data', 'utf8');
console.log('Buffer:', bytes);
console.log('Decoded:', bytes.toString('utf8'));
console.log('Byte length:', bytes.length);
