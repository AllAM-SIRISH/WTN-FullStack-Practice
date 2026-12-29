import Header from './components/Header.jsx';
import Welcome from './components/Welcome.jsx';
import StudentDetails from './components/StudentDetails.jsx';
import StudentList from './components/StudentList.jsx';
import Footer from './components/Footer.jsx';
import { students } from './data/students.js';

function App() {
  return (
    <div className="app-shell">
      <Header />
      <main className="main-content">
        <Welcome />
        <StudentDetails students={students} />
        <StudentList students={students} />
      </main>
      <Footer />
    </div>
  );
}
export default App;
