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
