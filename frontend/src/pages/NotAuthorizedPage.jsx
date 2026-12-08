import { Link } from 'react-router-dom';

export default function NotAuthorizedPage() {
  return (
    <section className="card center">
      <h1>403 – Not authorised</h1>
      <p>Only employees of the Admin department can create courses.</p>
      <Link className="btn" to="/courses">Back to courses</Link>
    </section>
  );
}
