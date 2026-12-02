import { useEffect } from 'react';
import { NavLink, useLocation } from 'react-router-dom';
import { LogOut } from 'lucide-react';
import { NAV_ITEMS } from '@/config/nav';
import { Logo } from '@/components/ui/Logo';
import { useAuth } from '@/context/AuthContext';
import { cn } from '@/lib/cn';

const initials = (name = '') =>
  name.split(/\s+/).filter(Boolean).slice(0, 2).map((p) => p[0].toUpperCase()).join('') || '?';

function NavItem({ item }) {
  const Icon = item.icon;
  return (
    <NavLink
      to={item.to}
      end={item.end}
      className={({ isActive }) =>
        cn(
          'group flex items-center gap-2.5 rounded-lg px-2.5 py-2 text-sm font-medium transition-colors',
          'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-accent/50',
          isActive ? 'bg-accent/10 text-accent' : 'text-muted hover:bg-surface-2 hover:text-fg'
        )
      }
    >
      <Icon className="h-4 w-4 shrink-0" />
      {item.label}
    </NavLink>
  );
}

function SidebarContent() {
  const { user, logout } = useAuth();
  const main = NAV_ITEMS.filter((i) => i.section === 'main');
  const organize = NAV_ITEMS.filter((i) => i.section === 'organize');
  const footer = NAV_ITEMS.filter((i) => i.section === 'footer');

  return (
    <div className="flex h-full flex-col">
      <div className="px-4 pb-2 pt-5">
        <Logo />
      </div>
      <nav aria-label="Main" className="flex-1 space-y-6 overflow-y-auto px-3 py-4">
        <div className="space-y-0.5">{main.map((i) => <NavItem key={i.to} item={i} />)}</div>
        <div>
          <p className="mb-1.5 px-2.5 text-xs font-medium uppercase tracking-wider text-muted/80">Organize</p>
          <div className="space-y-0.5">{organize.map((i) => <NavItem key={i.to} item={i} />)}</div>
        </div>
      </nav>
      <div className="space-y-2 border-t border-border p-3">
        {footer.map((i) => <NavItem key={i.to} item={i} />)}
        <div className="flex items-center gap-2.5 rounded-lg px-2.5 py-2">
          <span className="grid h-8 w-8 shrink-0 place-items-center rounded-full bg-accent/15 text-xs font-semibold text-accent">
            {initials(user?.name)}
          </span>
          <div className="min-w-0 flex-1">
            <p className="truncate text-sm font-medium leading-tight">{user?.name}</p>
            <p className="truncate text-xs text-muted">{user?.email}</p>
          </div>
          <button
            onClick={logout}
            aria-label="Sign out"
            title="Sign out"
            className="rounded-lg p-1.5 text-muted hover:bg-surface-2 hover:text-fg focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-accent/50"
          >
            <LogOut className="h-4 w-4" />
          </button>
        </div>
      </div>
    </div>
  );
}

/** Fixed sidebar on md+, slide-in drawer below that. */
export function Sidebar({ open, onClose }) {
  const location = useLocation();

  useEffect(() => { onClose(); }, [location.pathname]); // eslint-disable-line react-hooks/exhaustive-deps

  useEffect(() => {
    if (!open) return undefined;
    const onKey = (e) => e.key === 'Escape' && onClose();
    document.addEventListener('keydown', onKey);
    return () => document.removeEventListener('keydown', onKey);
  }, [open, onClose]);

  return (
    <>
      <aside className="fixed inset-y-0 left-0 z-30 hidden w-64 border-r border-border bg-surface md:block">
        <SidebarContent />
      </aside>
      {open && (
        <div className="fixed inset-0 z-40 md:hidden">
          <div className="absolute inset-0 animate-fade-in bg-black/40" onClick={onClose} aria-hidden="true" />
          <aside className="relative h-full w-72 max-w-[85%] animate-slide-in-left border-r border-border bg-surface shadow-pop">
            <SidebarContent />
          </aside>
        </div>
      )}
    </>
  );
}
