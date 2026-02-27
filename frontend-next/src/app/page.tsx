import Link from 'next/link';
import { Button } from '@/components/ui/Button';

export default function HomePage() {
  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20">
        <div className="text-center">
          <h1 className="text-6xl font-bold text-gray-900 mb-6">
            🎓 EduConnect Campus
          </h1>
          <p className="text-2xl text-gray-700 mb-12">
            La plateforme éducative qui transforme votre avenir
          </p>
          
          <div className="flex gap-4 justify-center">
            <Link href="/register">
              <Button size="lg">Commencer gratuitement</Button>
            </Link>
            <Link href="/courses">
              <Button variant="secondary" size="lg">
                Découvrir les cours
              </Button>
            </Link>
          </div>
        </div>

        {/* Features */}
        <div className="mt-20 grid grid-cols-1 md:grid-cols-3 gap-8">
          <div className="bg-white p-8 rounded-xl shadow-sm">
            <div className="text-4xl mb-4">📚</div>
            <h3 className="text-xl font-semibold mb-2">Catalogue de Cours</h3>
            <p className="text-gray-600">
              Des programmes de qualité pour tous les niveaux
            </p>
          </div>

          <div className="bg-white p-8 rounded-xl shadow-sm">
            <div className="text-4xl mb-4">💳</div>
            <h3 className="text-xl font-semibold mb-2">Paiements Sécurisés</h3>
            <p className="text-gray-600">
              Stripe et PayPal pour une sécurité maximale
            </p>
          </div>

          <div className="bg-white p-8 rounded-xl shadow-sm">
            <div className="text-4xl mb-4">🔔</div>
            <h3 className="text-xl font-semibold mb-2">Notifications</h3>
            <p className="text-gray-600">
              Restez informé en temps réel de vos inscriptions
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}