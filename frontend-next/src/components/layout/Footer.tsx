// ==================== src/components/layout/Footer.tsx ====================
import Link from 'next/link';
import { GraduationCap, Mail, MapPin, Phone, ExternalLink } from 'lucide-react';

const LINKS = {
  Platform: [
    { label: 'Catalogue de cours', href: '/courses' },
    { label: 'Tableau de bord',    href: '/dashboard' },
    { label: 'Mes inscriptions',   href: '/enrollments' },
    { label: 'Mon profil',         href: '/profile' },
  ],
  Compte: [
    { label: 'Se connecter',       href: '/login' },
    { label: 'Créer un compte',    href: '/register' },
    { label: 'Compléter le profil',href: '/profile/complete' },
  ],
  Légal: [
    { label: 'Conditions d\'utilisation', href: '#' },
    { label: 'Politique de confidentialité', href: '#' },
    { label: 'Cookies',            href: '#' },
  ],
};

const CONTACT = [
  { icon: Mail,    label: 'contact@educonnect.campus' },
  { icon: Phone,   label: '+33 1 23 45 67 89' },
  { icon: MapPin,  label: 'Paris, France' },
];

export function Footer() {
  const year = new Date().getFullYear();

  return (
    <footer className="bg-neutral-900 text-neutral-400">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">

        {/* ── Haut du footer ─────────────────────────────── */}
        <div className="py-14 grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-10 border-b border-neutral-800">

          {/* Brand */}
          <div className="lg:col-span-2">
            <Link href="/" className="inline-flex items-center gap-2.5 mb-5 group">
              <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-primary-500 to-accent-500 flex items-center justify-center shadow-[0_2px_8px_rgba(99,102,241,0.4)]">
                <GraduationCap size={18} className="text-white" />
              </div>
              <span className="text-base font-bold text-white group-hover:text-primary-400 transition-colors">
                EduConnect Campus
              </span>
            </Link>
            <p className="text-sm leading-relaxed text-neutral-500 mb-6 max-w-xs">
              La plateforme éducative internationale qui simplifie vos inscriptions, paiements et suivi académique.
            </p>

            {/* Contact */}
            <div className="space-y-2.5">
              {CONTACT.map(({ icon: Icon, label }) => (
                <div key={label} className="flex items-center gap-3 text-sm">
                  <Icon size={14} className="text-neutral-600 shrink-0" />
                  <span className="text-neutral-500">{label}</span>
                </div>
              ))}
            </div>
          </div>

          {/* Liens */}
          {Object.entries(LINKS).map(([category, links]) => (
            <div key={category}>
              <h3 className="text-xs font-bold uppercase tracking-widest text-neutral-300 mb-4">
                {category}
              </h3>
              <ul className="space-y-2.5">
                {links.map(({ label, href }) => (
                  <li key={label}>
                    <Link
                      href={href}
                      className="text-sm text-neutral-500 hover:text-white transition-colors duration-150"
                    >
                      {label}
                    </Link>
                  </li>
                ))}
              </ul>
            </div>
          ))}
        </div>

        {/* ── Bas du footer ──────────────────────────────── */}
        <div className="py-6 flex flex-col sm:flex-row items-center justify-between gap-3">
          <p className="text-xs text-neutral-600">
            © {year} EduConnect Campus. Tous droits réservés.
          </p>
          <div className="flex items-center gap-1 text-xs text-neutral-600">
            <span>Propulsé par</span>
            <span className="text-primary-400 font-medium">Next.js</span>
            <span>·</span>
            <span className="text-primary-400 font-medium">Spring Boot</span>
            <span>·</span>
            <span className="flex items-center gap-1 text-neutral-500">
              <ExternalLink size={10} />
              SSL sécurisé
            </span>
          </div>
        </div>
      </div>
    </footer>
  );
}
