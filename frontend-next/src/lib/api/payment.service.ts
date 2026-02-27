// ==================== src/lib/api/payment.service.ts ====================
import axios from 'axios';

const PAYMENT_URL = process.env.NEXT_PUBLIC_PAYMENT_URL || 'http://localhost:3002';

export const paymentService = {
  async createStripePayment(amount: number, currency: string, enrollmentId: number, studentId: number) {
    const response = await axios.post(`${PAYMENT_URL}/api/payments/stripe/create`, {
      amount,
      currency,
      enrollmentId,
      studentId
    });
    return response.data;
  },

  async createPayPalPayment(amount: number, currency: string, enrollmentId: number, studentId: number) {
    const response = await axios.post(`${PAYMENT_URL}/api/payments/paypal/create`, {
      amount,
      currency,
      enrollmentId,
      studentId
    });
    return response.data;
  },

  async getTransactions(studentId?: number) {
    const response = await axios.get(`${PAYMENT_URL}/api/payments/transactions`, {
      params: { studentId }
    });
    return response.data;
  }
};
