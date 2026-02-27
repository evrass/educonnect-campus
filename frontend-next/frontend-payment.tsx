// ==================== src/components/payment/StripePayment.tsx ====================
'use client';

import { useState } from 'react';
import { loadStripe } from '@stripe/stripe-js';
import { Elements, PaymentElement, useStripe, useElements } from '@stripe/react-stripe-js';
import { Button } from '@/components/ui/Button';
import toast from 'react-hot-toast';

const stripePromise = loadStripe(process.env.NEXT_PUBLIC_STRIPE_PUBLISHABLE_KEY!);

interface CheckoutFormProps {
  enrollmentId: number;
  amount: number;
  currency: string;
  onSuccess: () => void;
}

function CheckoutForm({ enrollmentId, amount, currency, onSuccess }: CheckoutFormProps) {
  const stripe = useStripe();
  const elements = useElements();
  const [isProcessing, setIsProcessing] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!stripe || !elements) {
      return;
    }

    setIsProcessing(true);

    try {
      const { error } = await stripe.confirmPayment({
        elements,
        confirmParams: {
          return_url: `${window.location.origin}/enrollments/${enrollmentId}/payment/success`,
        },
      });

      if (error) {
        toast.error(error.message || 'Erreur lors du paiement');
      }
    } catch (error: any) {
      toast.error('Une erreur est survenue');
      console.error(error);
    } finally {
      setIsProcessing(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-6">
      <PaymentElement />
      
      <div className="pt-4">
        <Button
          type="submit"
          className="w-full"
          isLoading={isProcessing}
          disabled={!stripe || isProcessing}
        >
          Payer {amount} {currency}
        </Button>
      </div>

      <p className="text-xs text-gray-500 text-center">
        🔒 Paiement sécurisé par Stripe. Vos données bancaires ne sont pas stockées.
      </p>
    </form>
  );
}

interface StripePaymentProps {
  clientSecret: string;
  enrollmentId: number;
  amount: number;
  currency: string;
  onSuccess: () => void;
}

export function StripePayment({ 
  clientSecret, 
  enrollmentId, 
  amount, 
  currency, 
  onSuccess 
}: StripePaymentProps) {
  const options = {
    clientSecret,
    appearance: {
      theme: 'stripe' as const,
      variables: {
        colorPrimary: '#3b82f6',
      },
    },
  };

  return (
    <Elements stripe={stripePromise} options={options}>
      <CheckoutForm
        enrollmentId={enrollmentId}
        amount={amount}
        currency={currency}
        onSuccess={onSuccess}
      />
    </Elements>
  );
}

// ==================== src/app/enrollments/[id]/payment/page.tsx ====================
'use client';

import { useState, useEffect } from 'react';
import { useParams, useRouter } from 'next/navigation';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { LoadingSpinner } from '@/components/layout/LoadingSpinner';
import { StripePayment } from '@/components/payment/StripePayment';
import { enrollmentService } from '@/lib/api/enrollment.service';
import { paymentService } from '@/lib/api/payment.service';
import { useAuthStore } from '@/store/authStore';
import { CreditCard, CheckCircle } from 'lucide-react';
import toast from 'react-hot-toast';

export default function PaymentPage() {
  const params = useParams();
  const router = useRouter();
  const { user } = useAuthStore();
  const enrollmentId = Number(params.id);

  const [enrollment, setEnrollment] = useState<any>(null);
  const [clientSecret, setClientSecret] = useState<string | null>(null);
  const [paymentMethod, setPaymentMethod] = useState<'stripe' | 'paypal'>('stripe');
  const [isLoading, setIsLoading] = useState(true);
  const [isInitiating, setIsInitiating] = useState(false);

  useEffect(() => {
    loadEnrollment();
  }, [enrollmentId]);

  const loadEnrollment = async () => {
    try {
      const data = await enrollmentService.getEnrollmentById(enrollmentId);
      setEnrollment(data);
      setIsLoading(false);
    } catch (error) {
      toast.error('Erreur lors du chargement');
      setIsLoading(false);
    }
  };

  const initiateStripePayment = async () => {
    if (!enrollment || !user) return;

    setIsInitiating(true);
    try {
      const response = await paymentService.createStripePayment(
        enrollment.amountDue,
        enrollment.currency,
        enrollment.id,
        user.id
      );

      if (response.success) {
        setClientSecret(response.clientSecret);
        toast.success('Paiement initialisé');
      } else {
        toast.error('Erreur lors de l\'initialisation du paiement');
      }
    } catch (error) {
      toast.error('Erreur lors de l\'initialisation');
    } finally {
      setIsInitiating(false);
    }
  };

  const initiatePayPalPayment = async () => {
    if (!enrollment || !user) return;

    setIsInitiating(true);
    try {
      const response = await paymentService.createPayPalPayment(
        enrollment.amountDue,
        enrollment.currency,
        enrollment.id,
        user.id
      );

      if (response.success && response.approvalUrl) {
        window.location.href = response.approvalUrl;
      } else {
        toast.error('Erreur lors de l\'initialisation PayPal');
      }
    } catch (error) {
      toast.error('Erreur lors de l\'initialisation');
    } finally {
      setIsInitiating(false);
    }
  };

  if (isLoading) {
    return <LoadingSpinner />;
  }

  if (!enrollment) {
    return <div>Inscription non trouvée</div>;
  }

  const isFullyPaid = enrollment.paymentStatus === 'PAID';

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Payment Form */}
          <div className="lg:col-span-2">
            <Card>
              <h1 className="text-2xl font-bold mb-6">Paiement de l'inscription</h1>

              {isFullyPaid ? (
                <div className="text-center py-12">
                  <CheckCircle className="mx-auto text-green-500 mb-4" size={64} />
                  <h2 className="text-xl font-semibold text-gray-900 mb-2">
                    Paiement complet
                  </h2>
                  <p className="text-gray-600">
                    Vous avez payé l'intégralité des frais d'inscription.
                  </p>
                  <Button
                    onClick={() => router.push('/enrollments')}
                    className="mt-6"
                  >
                    Retour aux inscriptions
                  </Button>
                </div>
              ) : (
                <>
                  {/* Payment Method Selection */}
                  {!clientSecret && (
                    <div className="mb-6">
                      <h3 className="font-semibold mb-3">Méthode de paiement</h3>
                      <div className="grid grid-cols-2 gap-4">
                        <button
                          onClick={() => setPaymentMethod('stripe')}
                          className={`p-4 border-2 rounded-lg transition-colors ${
                            paymentMethod === 'stripe'
                              ? 'border-primary-600 bg-primary-50'
                              : 'border-gray-200 hover:border-gray-300'
                          }`}
                        >
                          <CreditCard className="mx-auto mb-2" size={32} />
                          <p className="font-medium">Carte bancaire</p>
                          <p className="text-xs text-gray-500">Stripe</p>
                        </button>

                        <button
                          onClick={() => setPaymentMethod('paypal')}
                          className={`p-4 border-2 rounded-lg transition-colors ${
                            paymentMethod === 'paypal'
                              ? 'border-primary-600 bg-primary-50'
                              : 'border-gray-200 hover:border-gray-300'
                          }`}
                        >
                          <div className="mx-auto mb-2 text-2xl">💳</div>
                          <p className="font-medium">PayPal</p>
                          <p className="text-xs text-gray-500">Compte PayPal</p>
                        </button>
                      </div>
                    </div>
                  )}

                  {/* Stripe Payment Form */}
                  {clientSecret ? (
                    <StripePayment
                      clientSecret={clientSecret}
                      enrollmentId={enrollment.id}
                      amount={enrollment.amountDue}
                      currency={enrollment.currency}
                      onSuccess={() => {
                        toast.success('Paiement réussi!');
                        router.push('/enrollments');
                      }}
                    />
                  ) : (
                    <Button
                      onClick={
                        paymentMethod === 'stripe'
                          ? initiateStripePayment
                          : initiatePayPalPayment
                      }
                      className="w-full"
                      isLoading={isInitiating}
                    >
                      Continuer vers le paiement
                    </Button>
                  )}
                </>
              )}
            </Card>
          </div>

          {/* Summary */}
          <div>
            <Card>
              <h3 className="font-semibold mb-4">Récapitulatif</h3>

              <div className="space-y-3">
                <div>
                  <p className="text-sm text-gray-600">Cours</p>
                  <p className="font-medium">{enrollment.courseName}</p>
                </div>

                <div>
                  <p className="text-sm text-gray-600">Numéro d'inscription</p>
                  <p className="font-medium">{enrollment.enrollmentNumber}</p>
                </div>

                <div>
                  <p className="text-sm text-gray-600">Année académique</p>
                  <p className="font-medium">{enrollment.academicYear}</p>
                </div>

                <div className="pt-3 border-t">
                  <div className="flex justify-between mb-2">
                    <span className="text-gray-600">Montant total</span>
                    <span className="font-medium">
                      {enrollment.totalAmount} {enrollment.currency}
                    </span>
                  </div>
                  <div className="flex justify-between mb-2">
                    <span className="text-gray-600">Déjà payé</span>
                    <span className="text-green-600 font-medium">
                      {enrollment.amountPaid} {enrollment.currency}
                    </span>
                  </div>
                  <div className="flex justify-between pt-2 border-t">
                    <span className="font-semibold">Reste à payer</span>
                    <span className="font-bold text-xl">
                      {enrollment.amountDue} {enrollment.currency}
                    </span>
                  </div>
                </div>

                <div className="pt-3 border-t">
                  <Badge
                    variant={enrollment.paymentStatus === 'PAID' ? 'success' : 'warning'}
                  >
                    {enrollment.paymentStatus}
                  </Badge>
                  <p className="text-xs text-gray-500 mt-2">
                    Paiement: {enrollment.paymentPercentage?.toFixed(0)}% complété
                  </p>
                </div>
              </div>
            </Card>

            {/* Security Badge */}
            <div className="mt-4 p-4 bg-green-50 border border-green-200 rounded-lg">
              <p className="text-sm text-green-800">
                🔒 Paiement 100% sécurisé. Vos données sont protégées par un chiffrement SSL.
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
