// Day 17 Node.js http-module exercise: a tiny JSON server.
import http from 'node:http';
import { readFile } from 'node:fs/promises';
import { Buffer } from 'node:buffer';
import { createReadStream } from 'node:fs';

const PORT = 3001;
const students = [
  { id: 101, name: 'Aarav Mehta', department: 'Computer Science', year: 2 },
  { id: 102, name: 'Diya Reddy', department: 'Information Technology', year: 3 }
];

const server = http.createServer(async (req, res) => {
  // CORS allows the Vite frontend to call this learning server from localhost:5173.
  res.setHeader('Access-Control-Allow-Origin', 'http://localhost:5173');
  res.setHeader('Access-Control-Allow-Methods', 'GET,POST,OPTIONS');
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type');
  if (req.method === 'OPTIONS') { res.writeHead(204); return res.end(); }

  if (req.method === 'GET' && req.url === '/api/students') {
    const body = Buffer.from(JSON.stringify(students, null, 2)); // Buffer holds raw bytes.
    res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8', 'Content-Length': body.length });
    return res.end(body);
  }

  if (req.method === 'GET' && req.url === '/api/student-file') {
    // Stream a file to the response instead of reading it all into memory.
    res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
    return createReadStream(new URL('./students.json', import.meta.url)).pipe(res);
  }

  if (req.method === 'GET' && req.url === '/api/info') {
    const info = { app: 'Iris Campus Node Demo', module: 'node:http', message: 'Student information returned as JSON', total: students.length };
    res.writeHead(200, { 'Content-Type': 'application/json' });
    return res.end(JSON.stringify(info));
  }

  res.writeHead(404, { 'Content-Type': 'application/json' });
  res.end(JSON.stringify({ message: 'Route not found', available: ['/api/students', '/api/student-file', '/api/info'] }));
});

server.listen(PORT, () => console.log(`Node demo server running at http://localhost:${PORT}`));
