// ==================== src/lib/api/enrollment.service.ts ====================
import apiClient from './client';

export interface Enrollment {
  id: number;
  enrollmentNumber: string;
  courseName: string;
  academicYear: string;
  status: string;
  totalAmount: number;
  amountPaid: number;
  amountDue: number;
  currency: string;
  paymentStatus: string;
  paymentPercentage: number;
  enrollmentDate: string;
}

export interface CreateEnrollmentData {
  courseId: number;
  academicYear: string;
  semester?: string;
  paymentMode: string;
  discountCode?: string;
}

export const enrollmentService = {
  async getMyEnrollments(): Promise<Enrollment[]> {
    const response = await apiClient.get('/api/enrollments/my-enrollments');
    return response.data;
  },

  async createEnrollment(data: CreateEnrollmentData): Promise<Enrollment> {
    const response = await apiClient.post('/api/enrollments', data);
    return response.data;
  },

  async getEnrollmentById(id: number): Promise<Enrollment> {
    const response = await apiClient.get(`/api/enrollments/${id}`);
    return response.data;
  },

  async getAllEnrollments(page = 0, size = 20) {
    const response = await apiClient.get('/api/enrollments', {
      params: { page, size }
    });
    return response.data;
  }
};