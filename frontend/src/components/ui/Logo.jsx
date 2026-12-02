import { cn } from '@/lib/cn';

export function Logo({ className, showName = true }) {
  return (
    <div className={cn('flex items-center gap-2.5', className)}>
      <span className="grid h-8 w-8 place-items-center rounded-lg bg-accent text-accent-fg shadow-soft">
        <svg viewBox="0 0 24 24" className="h-4.5 w-4.5" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2.75" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          <path d="M5 12.5l4.5 4.5L19 7.5" />
        </svg>
      </span>
      {showName && <span className="text-[15px] font-semibold tracking-tight">Taskflow</span>}
    </div>
  );
}
