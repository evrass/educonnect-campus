// ==================== src/components/layout/Navbar.tsx ====================
'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { useAuth } from '@/hooks/useAuth';
import { useNotifications } from '@/hooks/useNotifications';
import { Bell, User, LogOut, BookOpen, LayoutDashboard, GraduationCap, ChevronDown, X } from 'lucide-react';
import { useState, useRef, useEffect } from 'react';
import { clsx } from 'clsx';

const NAV_LINKS = [
  { href: '/courses',     label: 'Cours',         icon: BookOpen },
  { href: '/dashboard',   label: 'Tableau de bord', icon: LayoutDashboard },
  { href: '/enrollments', label: 'Inscriptions',  icon: GraduationCap },
];

export function Navbar() {
  const { user, isAuthenticated, logout } = useAuth();
  const { notifications } = useNotifications();
  const pathname = usePathname();

  const [showNotifications, setShowNotifications] = useState(false);
  const [showUserMenu, setShowUserMenu] = useState(false);
  const [showMobile, setShowMobile] = useState(false);

  const notifRef = useRef<HTMLDivElement>(null);
  const userRef  = useRef<HTMLDivElement>(null);

  /* Fermer les menus au clic extérieur */
  useEffect(() => {
    function handleClick(e: MouseEvent) {
      if (notifRef.current && !notifRef.current.contains(e.target as Node)) {
        setShowNotifications(false);
      }
      if (userRef.current && !userRef.current.contains(e.target as Node)) {
        setShowUserMenu(false);
      }
    }
    document.addEventListener('mousedown', handleClick);
    return () => document.removeEventListener('mousedown', handleClick);
  }, []);

  const unreadCount = notifications.length;

  return (
    <>
      <nav className="sticky top-0 z-50 bg-white/90 backdrop-blur-md border-b border-neutral-200/80 shadow-[0_1px_0_0_rgba(15,23,42,0.08)]">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between h-16">

            {/* ── Logo ─────────────────────────────────────── */}
            <Link href="/" className="flex items-center gap-2.5 group">
              <div className="w-8 h-8 rounded-xl bg-gradient-to-br from-primary-600 to-accent-600 flex items-center justify-center shadow-[0_1px_3px_rgba(79,70,229,0.4)]">
                <GraduationCap size={18} className="text-white" />
              </div>
              <span className="text-base font-bold text-neutral-900 group-hover:text-primary-600 transition-colors">
                EduConnect
              </span>
            </Link>

            {/* ── Navigation centrale (desktop) ────────────── */}
            {isAuthenticated && (
              <div className="hidden md:flex items-center gap-1">
                {NAV_LINKS.map(({ href, label }) => {
                  const active = pathname === href || pathname.startsWith(href + '/');
                  return (
                    <Link
                      key={href}
                      href={href}
                      className={clsx(
                        'px-3.5 py-2 text-sm font-medium rounded-lg transition-all duration-150',
                        active
                          ? 'bg-primary-50 text-primary-700'
                          : 'text-neutral-600 hover:text-neutral-900 hover:bg-neutral-100',
                      )}
                    >
                      {label}
                    </Link>
                  );
                })}
              </div>
            )}

            {/* ── Actions droite ────────────────────────────── */}
            <div className="flex items-center gap-2">
              {isAuthenticated ? (
                <>
                  {/* Cloche */}
                  <div ref={notifRef} className="relative">
                    <button
                      onClick={() => { setShowNotifications(v => !v); setShowUserMenu(false); }}
                      className={clsx(
                        'relative p-2 rounded-lg transition-colors duration-150',
                        showNotifications
                          ? 'bg-primary-50 text-primary-600'
                          : 'text-neutral-500 hover:text-neutral-900 hover:bg-neutral-100',
                      )}
                      aria-label="Notifications"
                    >
                      <Bell size={20} />
                      {unreadCount > 0 && (
                        <span className="absolute top-1 right-1 h-4 w-4 text-[10px] font-bold
                          bg-gradient-to-br from-red-500 to-rose-600 text-white
                          rounded-full flex items-center justify-center
                          shadow-[0_1px_3px_rgba(220,38,38,0.5)]">
                          {unreadCount > 9 ? '9+' : unreadCount}
                        </span>
                      )}
                    </button>

                    {showNotifications && (
                      <div className="absolute right-0 mt-2 w-80 bg-white rounded-2xl shadow-[0_20px_40px_-4px_rgba(15,23,42,0.15),0_0_0_1px_rgba(15,23,42,0.05)] z-50 animate-slide-down overflow-hidden">
                        <div className="px-4 py-3 border-b border-neutral-100 flex items-center justify-between">
                          <h3 className="font-semibold text-neutral-900 text-sm">Notifications</h3>
                          {unreadCount > 0 && (
                            <span className="badge bg-primary-100 text-primary-700 text-xs px-2 py-0.5 rounded-full font-semibold">
                              {unreadCount} nouvelles
                            </span>
                          )}
                        </div>
                        <div className="max-h-80 overflow-y-auto divide-y divide-neutral-50">
                          {notifications.length > 0 ? (
                            notifications.map((notif, idx) => (
                              <div key={idx} className="px-4 py-3 hover:bg-neutral-50 transition-colors">
                                <div className="flex items-start gap-3">
                                  <div className="w-2 h-2 mt-1.5 rounded-full bg-primary-500 shrink-0" />
                                  <div>
                                    <p className="text-sm text-neutral-800">{notif.message}</p>
                                    <p className="text-xs text-neutral-400 mt-1">
                                      {new Date(notif.timestamp).toLocaleString('fr-FR')}
                                    </p>
                                  </div>
                                </div>
                              </div>
                            ))
                          ) : (
                            <div className="px-4 py-8 text-center">
                              <Bell size={32} className="mx-auto text-neutral-300 mb-2" />
                              <p className="text-sm text-neutral-500">Aucune notification</p>
                            </div>
                          )}
                        </div>
                      </div>
                    )}
                  </div>

                  {/* Avatar + menu */}
                  <div ref={userRef} className="relative">
                    <button
                      onClick={() => { setShowUserMenu(v => !v); setShowNotifications(false); }}
                      className={clsx(
                        'flex items-center gap-2 pl-2 pr-3 py-1.5 rounded-xl border transition-all duration-150',
                        showUserMenu
                          ? 'border-primary-300 bg-primary-50'
                          : 'border-neutral-200 hover:border-neutral-300 hover:bg-neutral-50',
                      )}
                    >
                      <div className="w-7 h-7 rounded-lg bg-gradient-to-br from-primary-500 to-accent-500 flex items-center justify-center text-white text-xs font-bold shadow-sm">
                        {user?.firstName?.[0]?.toUpperCase() ?? <User size={14} />}
                      </div>
                      <span className="text-sm font-medium text-neutral-700 hidden sm:block max-w-[120px] truncate">
                        {user?.firstName}
                      </span>
                      <ChevronDown size={14} className={clsx('text-neutral-400 transition-transform duration-150', showUserMenu && 'rotate-180')} />
                    </button>

                    {showUserMenu && (
                      <div className="absolute right-0 mt-2 w-52 bg-white rounded-2xl shadow-[0_20px_40px_-4px_rgba(15,23,42,0.15),0_0_0_1px_rgba(15,23,42,0.05)] z-50 animate-slide-down overflow-hidden">
                        <div className="px-4 py-3 border-b border-neutral-100">
                          <p className="text-sm font-semibold text-neutral-900 truncate">
                            {user?.firstName} {user?.lastName}
                          </p>
                          <p className="text-xs text-neutral-500 truncate">{user?.email}</p>
                        </div>
                        <div className="py-1">
                          {[
                            { href: '/dashboard',   label: 'Tableau de bord', icon: LayoutDashboard },
                            { href: '/profile',     label: 'Mon Profil',       icon: User },
                            { href: '/enrollments', label: 'Mes Inscriptions', icon: GraduationCap },
                          ].map(({ href, label, icon: Icon }) => (
                            <Link
                              key={href}
                              href={href}
                              onClick={() => setShowUserMenu(false)}
                              className={clsx(
                                'flex items-center gap-3 px-4 py-2.5 text-sm transition-colors',
                                pathname === href
                                  ? 'bg-primary-50 text-primary-700 font-medium'
                                  : 'text-neutral-700 hover:bg-neutral-50 hover:text-neutral-900',
                              )}
                            >
                              <Icon size={15} className="shrink-0" />
                              {label}
                            </Link>
                          ))}
                        </div>
                        <div className="border-t border-neutral-100 py-1">
                          <button
                            onClick={() => { setShowUserMenu(false); logout(); }}
                            className="w-full flex items-center gap-3 px-4 py-2.5 text-sm text-red-600 hover:bg-red-50 transition-colors"
                          >
                            <LogOut size={15} className="shrink-0" />
                            Déconnexion
                          </button>
                        </div>
                      </div>
                    )}
                  </div>
                </>
              ) : (
                <div className="flex items-center gap-2">
                  <Link
                    href="/login"
                    className="px-4 py-2 text-sm font-medium text-neutral-600 hover:text-neutral-900 rounded-lg hover:bg-neutral-100 transition-colors"
                  >
                    Connexion
                  </Link>
                  <Link
                    href="/register"
                    className="px-4 py-2 text-sm font-semibold text-white rounded-[10px]
                      bg-gradient-to-r from-primary-600 to-accent-600
                      shadow-[0_1px_2px_rgba(0,0,0,0.12),inset_0_1px_0_rgba(255,255,255,0.12)]
                      hover:from-primary-700 hover:to-accent-700
                      transition-all duration-150"
                  >
                    S'inscrire
                  </Link>
                </div>
              )}

              {/* Burger mobile */}
              <button
                className="md:hidden p-2 rounded-lg text-neutral-500 hover:bg-neutral-100 transition-colors"
                onClick={() => setShowMobile(v => !v)}
                aria-label="Menu"
              >
                {showMobile ? <X size={20} /> : (
                  <svg width="20" height="20" viewBox="0 0 20 20" fill="currentColor">
                    <rect y="3"  width="20" height="2" rx="1" />
                    <rect y="9"  width="20" height="2" rx="1" />
                    <rect y="15" width="20" height="2" rx="1" />
                  </svg>
                )}
              </button>
            </div>
          </div>
        </div>

        {/* ── Menu mobile ──────────────────────────────────── */}
        {showMobile && (
          <div className="md:hidden border-t border-neutral-100 bg-white animate-slide-down">
            <div className="px-4 py-3 space-y-1">
              {isAuthenticated ? (
                <>
                  {NAV_LINKS.map(({ href, label, icon: Icon }) => {
                    const active = pathname === href;
                    return (
                      <Link
                        key={href}
                        href={href}
                        onClick={() => setShowMobile(false)}
                        className={clsx(
                          'flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition-colors',
                          active
                            ? 'bg-primary-50 text-primary-700'
                            : 'text-neutral-700 hover:bg-neutral-100',
                        )}
                      >
                        <Icon size={17} />
                        {label}
                      </Link>
                    );
                  })}
                  <button
                    onClick={() => { setShowMobile(false); logout(); }}
                    className="w-full flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium text-red-600 hover:bg-red-50 transition-colors"
                  >
                    <LogOut size={17} />
                    Déconnexion
                  </button>
                </>
              ) : (
                <div className="flex flex-col gap-2 pb-2">
                  <Link href="/login"    onClick={() => setShowMobile(false)} className="btn-secondary text-center py-2.5">Connexion</Link>
                  <Link href="/register" onClick={() => setShowMobile(false)} className="btn-primary  text-center py-2.5">S'inscrire</Link>
                </div>
              )}
            </div>
          </div>
        )}
      </nav>
    </>
  );
}
