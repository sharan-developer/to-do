import { CalendarDays, ListChecks, Moon } from 'lucide-react';
import { Logo } from '@/components/ui/Logo';
import { ThemeToggle } from '@/components/layout/ThemeToggle';

const POINTS = [
  { icon: ListChecks, text: 'Capture tasks with priorities, due dates, categories and tags.' },
  { icon: CalendarDays, text: 'See your week at a glance in day, week and month views.' },
  { icon: Moon, text: 'A calm interface that works in light and dark.' },
];

export function AuthShell({ title, subtitle, children, footer }) {
  return (
    <div className="grid min-h-screen lg:grid-cols-[minmax(0,1fr)_minmax(0,1.05fr)]">
      <div className="flex flex-col px-6 py-6 sm:px-10">
        <div className="flex items-center justify-between">
          <Logo />
          <ThemeToggle />
        </div>
        <div className="mx-auto flex w-full max-w-sm flex-1 flex-col justify-center py-10">
          <h1 className="text-2xl font-semibold tracking-tight">{title}</h1>
          <p className="mt-1.5 text-sm text-muted">{subtitle}</p>
          <div className="mt-8">{children}</div>
          <p className="mt-6 text-center text-sm text-muted">{footer}</p>
        </div>
      </div>
      <aside className="hidden border-l border-border bg-surface-2/60 lg:flex lg:items-center lg:justify-center lg:p-12">
        <div className="max-w-md">
          <h2 className="text-3xl font-semibold leading-tight tracking-tight">Focus on what matters, finish what you start.</h2>
          <ul className="mt-8 space-y-5">
            {POINTS.map(({ icon: Icon, text }) => (
              <li key={text} className="flex gap-3.5">
                <span className="grid h-9 w-9 shrink-0 place-items-center rounded-lg border border-border bg-surface text-accent shadow-soft">
                  <Icon className="h-4 w-4" />
                </span>
                <p className="pt-1.5 text-sm text-muted">{text}</p>
              </li>
            ))}
          </ul>
        </div>
      </aside>
    </div>
  );
}
