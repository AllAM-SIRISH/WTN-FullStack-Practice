// File System module practice: write and read a JSON file asynchronously.
import { writeFile, readFile } from 'node:fs/promises';

const data = [{ id: 103, name: 'Kabir Shah', department: 'Artificial Intelligence' }];
const file = new URL('./created-students.json', import.meta.url);
await writeFile(file, JSON.stringify(data, null, 2), 'utf8');
const saved = await readFile(file, 'utf8');
console.log('Saved student data:', saved);
