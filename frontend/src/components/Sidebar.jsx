import { Activity, LayoutDashboard, Users, CreditCard, CalendarCheck, Dumbbell, BarChart3, Settings, CircleUserRound, LogOut, X } from 'lucide-react';

const items = [
  { id: 'dashboard', label: 'Dashboard', icon: LayoutDashboard, group: 'WORKSPACE' },
  { id: 'members', label: 'Members', icon: Users },
  { id: 'subscriptions', label: 'Subscriptions', icon: CreditCard },
  { id: 'attendance', label: 'Attendance', icon: CalendarCheck },
  { id: 'plans', label: 'Membership plans', icon: Dumbbell, group: 'MANAGEMENT' },
  { id: 'reports', label: 'Reports', icon: BarChart3 },
  { id: 'settings', label: 'Settings', icon: Settings },
];

export default function Sidebar({ page, onNavigate, onLogout, open, onClose, email }) {
  return <>
    {open && <button className="mobile-scrim" aria-label="Close menu" onClick={onClose} />}
    <aside className={`sidebar ${open ? 'sidebar-open' : ''}`}>
      <div className="brand"><div className="brand-mark"><Activity size={22} strokeWidth={2.7} /></div><div><strong>Pulse<span>Fit</span></strong><small>FITNESS MANAGEMENT</small></div><button className="icon-button sidebar-close" onClick={onClose} aria-label="Close menu"><X size={18}/></button></div>
      <div className="workspace-pill"><span className="online-dot"/> Main workspace <span className="chevron">⌄</span></div>
      <nav className="nav-list">
        {items.map((item, i) => <div key={item.id}>
          {item.group && <div className="nav-group">{item.group}</div>}
          <button className={`nav-item ${page === item.id ? 'active' : ''}`} onClick={() => { onNavigate(item.id); onClose(); }}><item.icon size={18}/><span>{item.label}</span>{item.id === 'attendance' && <span className="nav-live-dot"/>}</button>
        </div>)}
      </nav>
      <div className="sidebar-bottom"><div className="help-card"><div className="help-icon">?</div><strong>Need a hand?</strong><p>Check your dashboard and manage your gym with ease.</p></div><div className="user-card"><div className="avatar avatar-green">{(email || 'A').slice(0,1).toUpperCase()}</div><div className="user-meta"><strong>{email || 'PulseFit Admin'}</strong><small>Signed in</small></div><button className="icon-button logout-icon" onClick={onLogout} title="Log out" aria-label="Log out"><LogOut size={17}/></button></div></div>
    </aside>
  </>;
}
