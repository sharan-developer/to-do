import { Hammer } from 'lucide-react';
import { EmptyState } from '@/components/ui/EmptyState';

/** Temporary page shell for sections built in the next phases. */
export default function ComingSoonPage({ item }) {
  const Icon = item.icon;
  return (
    <div>
      <div className="mb-6 flex items-center gap-3">
        <span className="grid h-9 w-9 place-items-center rounded-lg bg-accent/10 text-accent">
          <Icon className="h-4.5 w-4.5" width="18" height="18" />
        </span>
        <div>
          <h1 className="text-xl font-semibold tracking-tight">{item.label}</h1>
          <p className="text-sm text-muted">{item.blurb}</p>
        </div>
      </div>
      <EmptyState icon={Hammer} title="This section is built in the next phase"
                  description="The shell, sign-in, navigation, theme and API client are ready. The task views plug in here." />
    </div>
  );
}
