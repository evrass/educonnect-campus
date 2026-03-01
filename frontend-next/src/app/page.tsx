// ==================== src/app/page.tsx ====================
import Link from 'next/link';
import { Button } from '@/components/ui/Button';
import {
  BookOpen, Shield, Bell, ArrowRight,
  Users, Star, TrendingUp, Award,
  ChevronRight, GraduationCap, Globe, Zap,
} from 'lucide-react';

const FEATURES = [
  {
    icon: BookOpen,
    title: 'Catalogue de Cours',
    description: 'Des programmes de qualité — Licence, Master et Doctorat — pensés pour votre réussite académique.',
    color: 'from-primary-500 to-primary-600',
    bg: 'bg-primary-50',
    iconColor: 'text-primary-600',
  },
  {
    icon: Shield,
    title: 'Paiements Sécurisés',
    description: 'Réglez vos frais de scolarité en toute confiance avec Stripe et PayPal, cryptés de bout en bout.',
    color: 'from-accent-500 to-accent-600',
    bg: 'bg-accent-50',
    iconColor: 'text-accent-600',
  },
  {
    icon: Bell,
    title: 'Notifications Temps Réel',
    description: 'Restez informé instantanément de vos inscriptions, paiements et actualités de la plateforme.',
    color: 'from-success-500 to-success-600',
    bg: 'bg-success-50',
    iconColor: 'text-success-600',
  },
  {
    icon: Globe,
    title: 'Ouverture Internationale',
    description: 'Rejoignez une communauté d\'étudiants de plus de 50 pays et développez votre réseau global.',
    color: 'from-amber-500 to-orange-500',
    bg: 'bg-amber-50',
    iconColor: 'text-amber-600',
  },
  {
    icon: Zap,
    title: 'Processus Rapide',
    description: 'Inscrivez-vous en quelques minutes et obtenez une confirmation immédiate de votre dossier.',
    color: 'from-sky-500 to-cyan-500',
    bg: 'bg-sky-50',
    iconColor: 'text-sky-600',
  },
  {
    icon: Award,
    title: 'Diplômes Reconnus',
    description: 'Des formations accréditées et reconnues par les entreprises du monde entier.',
    color: 'from-rose-500 to-pink-500',
    bg: 'bg-rose-50',
    iconColor: 'text-rose-600',
  },
];

const STATS = [
  { value: '12 000+', label: 'Étudiants actifs',   icon: Users },
  { value: '200+',    label: 'Programmes disponibles', icon: BookOpen },
  { value: '50+',     label: 'Nationalités',        icon: Globe },
  { value: '98%',     label: 'Satisfaction globale', icon: Star },
];

const TESTIMONIALS = [
  {
    name: 'Amara Diallo',
    program: 'Master en Gestion',
    country: '🇸🇳 Sénégal',
    text: 'EduConnect m\'a permis de m\'inscrire et de gérer mes paiements depuis Dakar sans aucun tracas. Un gain de temps considérable.',
    avatar: 'AD',
    gradient: 'from-primary-500 to-accent-500',
  },
  {
    name: 'Yuki Tanaka',
    program: 'Licence en Informatique',
    country: '🇯🇵 Japon',
    text: 'L\'interface est intuitive et les notifications en temps réel m\'ont aidé à ne jamais rater une échéance importante.',
    avatar: 'YT',
    gradient: 'from-accent-500 to-rose-500',
  },
  {
    name: 'Carlos Mendez',
    program: 'Doctorat en Sciences',
    country: '🇲🇽 Mexique',
    text: 'Paiements sécurisés, dossier simplifié — EduConnect révolutionne la gestion administrative universitaire.',
    avatar: 'CM',
    gradient: 'from-success-500 to-sky-500',
  },
];

export default function HomePage() {
  return (
    <div className="min-h-screen bg-neutral-50">

      {/* ── Hero ───────────────────────────────────────────── */}
      <section className="relative overflow-hidden">
        {/* Fond dégradé profond */}
        <div className="absolute inset-0 bg-[#0f0c2e]" />
        <div className="absolute inset-0 bg-gradient-to-br from-primary-950 via-primary-900 to-accent-900 opacity-90" />
        {/* Grille décorative */}
        <div className="absolute inset-0 bg-[linear-gradient(rgba(99,102,241,0.07)_1px,transparent_1px),linear-gradient(90deg,rgba(99,102,241,0.07)_1px,transparent_1px)] bg-[size:44px_44px]" />
        {/* Orbes lumineux */}
        <div className="absolute top-0 left-1/4 w-96 h-96 bg-primary-600/30 rounded-full blur-[120px] pointer-events-none" />
        <div className="absolute bottom-0 right-1/4 w-80 h-80 bg-accent-600/30 rounded-full blur-[100px] pointer-events-none" />

        <div className="relative max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-28 lg:py-36">
          <div className="text-center max-w-4xl mx-auto">
            {/* Pill badge */}
            <div className="inline-flex items-center gap-2 px-4 py-1.5 bg-white/10 border border-white/20 backdrop-blur-sm rounded-full text-sm text-white/80 font-medium mb-8">
              <span className="w-2 h-2 bg-success-400 rounded-full animate-pulse" />
              Plateforme éducative internationale — ouverte aux inscriptions
            </div>

            <h1 className="text-5xl sm:text-6xl lg:text-7xl font-bold text-white leading-[1.1] tracking-tight mb-6 text-balance">
              Gérez votre{' '}
              <span className="bg-gradient-to-r from-primary-300 via-accent-300 to-primary-300 bg-clip-text text-transparent">
                parcours académique
              </span>
              {' '}avec élégance
            </h1>

            <p className="text-xl text-white/70 leading-relaxed mb-10 max-w-2xl mx-auto text-balance">
              EduConnect Campus simplifie vos inscriptions, vos paiements et votre suivi académique.
              Rejoignez plus de 12 000 étudiants du monde entier.
            </p>

            <div className="flex flex-col sm:flex-row gap-4 justify-center">
              <Link href="/register">
                <Button size="xl" className="shadow-[0_4px_24px_rgba(99,102,241,0.5)] hover:shadow-[0_6px_32px_rgba(99,102,241,0.6)]">
                  Commencer gratuitement
                  <ArrowRight size={18} />
                </Button>
              </Link>
              <Link href="/courses">
                <Button
                  size="xl"
                  variant="secondary"
                  className="border-white/20 bg-white/10 text-white backdrop-blur-sm hover:bg-white/20 hover:border-white/30"
                >
                  Explorer les cours
                  <ChevronRight size={18} />
                </Button>
              </Link>
            </div>

            {/* Social proof */}
            <div className="mt-14 flex flex-wrap items-center justify-center gap-6 text-white/60 text-sm">
              <div className="flex -space-x-2">
                {['AD','YT','CM','NK','FS'].map((init, i) => (
                  <div
                    key={i}
                    className="w-8 h-8 rounded-full border-2 border-white/20 bg-gradient-to-br from-primary-500 to-accent-500 flex items-center justify-center text-xs font-bold text-white"
                    style={{ zIndex: 5 - i }}
                  >
                    {init}
                  </div>
                ))}
              </div>
              <span>
                <strong className="text-white">12 000+</strong> étudiants nous font confiance
              </span>
              <div className="flex items-center gap-1">
                {[...Array(5)].map((_, i) => (
                  <Star key={i} size={14} className="fill-amber-400 text-amber-400" />
                ))}
                <span className="ml-1"><strong className="text-white">4.9</strong>/5 satisfaction</span>
              </div>
            </div>
          </div>
        </div>

        {/* Vague de bas */}
        <div className="absolute bottom-0 left-0 right-0">
          <svg viewBox="0 0 1440 80" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M0 80L1440 80L1440 40C1200 0 960 80 720 40C480 0 240 80 0 40L0 80Z" fill="#f8fafc" />
          </svg>
        </div>
      </section>

      {/* ── Stats ──────────────────────────────────────────── */}
      <section className="py-12 border-b border-neutral-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-8">
            {STATS.map(({ value, label, icon: Icon }) => (
              <div key={label} className="text-center">
                <div className="inline-flex items-center justify-center w-11 h-11 bg-primary-50 rounded-2xl mb-3">
                  <Icon size={20} className="text-primary-600" />
                </div>
                <div className="text-3xl font-bold text-neutral-900">{value}</div>
                <div className="text-sm text-neutral-500 mt-1">{label}</div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* ── Features ───────────────────────────────────────── */}
      <section className="py-20 lg:py-28">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-16">
            <p className="text-xs font-bold uppercase tracking-widest text-primary-600 mb-3">Fonctionnalités</p>
            <h2 className="text-4xl font-bold text-neutral-900 text-balance">
              Tout ce qu'il vous faut pour réussir
            </h2>
            <p className="mt-4 text-lg text-neutral-500 max-w-2xl mx-auto text-balance">
              Une plateforme complète pensée pour les étudiants internationaux, simple et efficace.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {FEATURES.map(({ icon: Icon, title, description, bg, iconColor }) => (
              <div
                key={title}
                className="group bg-white rounded-2xl p-6 border border-neutral-200/80
                  shadow-[0_1px_3px_0_rgba(15,23,42,0.06)]
                  hover:shadow-[0_10px_25px_-3px_rgba(15,23,42,0.1),0_4px_6px_-4px_rgba(15,23,42,0.08)]
                  hover:-translate-y-1 transition-all duration-300"
              >
                <div className={`inline-flex items-center justify-center w-12 h-12 rounded-2xl ${bg} mb-5`}>
                  <Icon size={22} className={iconColor} />
                </div>
                <h3 className="text-base font-semibold text-neutral-900 mb-2">{title}</h3>
                <p className="text-sm text-neutral-500 leading-relaxed">{description}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* ── Témoignages ────────────────────────────────────── */}
      <section className="py-20 lg:py-28 bg-neutral-100/50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-14">
            <p className="text-xs font-bold uppercase tracking-widest text-primary-600 mb-3">Témoignages</p>
            <h2 className="text-4xl font-bold text-neutral-900 text-balance">
              Ce qu'en disent nos étudiants
            </h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            {TESTIMONIALS.map(({ name, program, country, text, avatar, gradient }) => (
              <div
                key={name}
                className="bg-white rounded-2xl p-6 border border-neutral-200/80
                  shadow-[0_1px_3px_0_rgba(15,23,42,0.06)]
                  hover:shadow-[0_10px_25px_-3px_rgba(15,23,42,0.08)] transition-shadow duration-300"
              >
                {/* Stars */}
                <div className="flex gap-0.5 mb-4">
                  {[...Array(5)].map((_, i) => (
                    <Star key={i} size={14} className="fill-amber-400 text-amber-400" />
                  ))}
                </div>
                <p className="text-sm text-neutral-600 leading-relaxed mb-5">"{text}"</p>
                <div className="flex items-center gap-3">
                  <div className={`w-9 h-9 rounded-xl bg-gradient-to-br ${gradient} flex items-center justify-center text-white text-xs font-bold`}>
                    {avatar}
                  </div>
                  <div>
                    <p className="text-sm font-semibold text-neutral-900">{name}</p>
                    <p className="text-xs text-neutral-500">{program} · {country}</p>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* ── CTA final ──────────────────────────────────────── */}
      <section className="py-20 lg:py-28">
        <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
          <div className="relative overflow-hidden rounded-3xl bg-gradient-to-br from-primary-600 via-primary-700 to-accent-700 p-12 lg:p-16">
            {/* Décoration */}
            <div className="absolute top-0 left-0 w-72 h-72 bg-white/5 rounded-full -translate-x-1/2 -translate-y-1/2 pointer-events-none" />
            <div className="absolute bottom-0 right-0 w-56 h-56 bg-white/5 rounded-full translate-x-1/3 translate-y-1/3 pointer-events-none" />

            <div className="relative">
              <div className="inline-flex items-center justify-center w-16 h-16 bg-white/10 rounded-2xl mb-6">
                <GraduationCap size={30} className="text-white" />
              </div>
              <h2 className="text-3xl lg:text-4xl font-bold text-white mb-4 text-balance">
                Prêt à écrire votre histoire académique ?
              </h2>
              <p className="text-white/70 text-lg mb-8 max-w-xl mx-auto text-balance">
                Rejoignez des milliers d'étudiants qui font confiance à EduConnect pour gérer leur parcours.
              </p>
              <div className="flex flex-col sm:flex-row gap-4 justify-center">
                <Link href="/register">
                  <Button size="lg" className="bg-white text-primary-700 hover:bg-neutral-50 shadow-[0_4px_16px_rgba(0,0,0,0.2)]">
                    Créer mon compte gratuitement
                    <ArrowRight size={16} />
                  </Button>
                </Link>
                <Link href="/courses">
                  <Button size="lg" variant="ghost" className="text-white hover:bg-white/10">
                    Voir les programmes
                    <ChevronRight size={16} />
                  </Button>
                </Link>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>
  );
}
