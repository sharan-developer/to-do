import { Link } from 'react-router-dom';
import { Button } from '@/components/ui/Button';

export default function NotFoundPage() {
  return (
    <div className="grid min-h-screen place-items-center px-6 text-center">
      <div>
        <p className="text-sm font-medium text-accent">404</p>
        <h1 className="mt-2 text-2xl font-semibold tracking-tight">Page not found</h1>
        <p className="mt-1.5 text-sm text-muted">The page you are looking for does not exist.</p>
        <Link to="/" className="mt-6 inline-block"><Button>Back to dashboard</Button></Link>
      </div>
    </div>
  );
}
