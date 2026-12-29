function Header() {
  return (
    <header className="header">
      <a className="brand" href="#" aria-label="Iris Campus home">
        <span className="brand-mark">I</span>
        <span>Iris <strong>Campus</strong></span>
      </a>
      <nav><a href="#students">Students</a><a href="#about">About</a></nav>
      <span className="header-pill"><span className="online-dot"></span> Campus Portal</span>
    </header>
  );
}
export default Header;
