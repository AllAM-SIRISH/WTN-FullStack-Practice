function CourseList({ courses }) {
  return (
    <div className="data-list">
      {courses.map(course => (
        <article className="data-row" key={course.code}>
          <div className="course-icon">C</div>
          <div className="row-main"><strong>{course.title}</strong><small>{course.code} · {course.department}</small></div>
          <span className="score-chip">{course.credits} credits</span>
        </article>
      ))}
    </div>
  );
}
export default CourseList;
