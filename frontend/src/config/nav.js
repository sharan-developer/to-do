import {
  CalendarCheck, CalendarClock, CalendarDays, CheckCircle2, Folder, LayoutDashboard,
  ListTodo, Settings, Star,
} from 'lucide-react';

export const NAV_ITEMS = [
  { to: '/', label: 'Dashboard', icon: LayoutDashboard, section: 'main', end: true,
    blurb: 'Your productivity overview, recent tasks and what is due today.' },
  { to: '/tasks', label: 'My Tasks', icon: ListTodo, section: 'main',
    blurb: 'Every task, with search, filters and sorting.' },
  { to: '/today', label: 'Today', icon: CalendarCheck, section: 'main',
    blurb: 'Tasks due today.' },
  { to: '/upcoming', label: 'Upcoming', icon: CalendarClock, section: 'main',
    blurb: 'Tasks due in the days ahead.' },
  { to: '/completed', label: 'Completed', icon: CheckCircle2, section: 'main',
    blurb: 'Everything you have finished.' },
  { to: '/important', label: 'Important', icon: Star, section: 'main',
    blurb: 'Tasks you starred.' },
  { to: '/categories', label: 'Categories', icon: Folder, section: 'organize',
    blurb: 'Group tasks by category.' },
  { to: '/calendar', label: 'Calendar', icon: CalendarDays, section: 'organize',
    blurb: 'Daily, weekly and monthly views of your tasks.' },
  { to: '/settings', label: 'Settings', icon: Settings, section: 'footer' },
];
