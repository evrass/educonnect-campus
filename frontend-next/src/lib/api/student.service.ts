import apiClient from './client';

export interface StudentProfile {
  id: number;
  studentNumber: string;
  email: string;
  firstName: string;
  lastName: string;
  fullName: string;
  dateOfBirth: string;
  nationality: string;
  status: string;
  currentStudyLevel: string;
  phoneNumber?: string;
}

export interface CreateStudentData {
  dateOfBirth: string;
  gender: string;
  nationality: string;
  countryOfResidence: string;
  city: string;
  address?: string;
  passportNumber?: string;
  passportExpiryDate?: string;
  currentStudyLevel: string;
  specialization?: string;
  emergencyContactName: string;
  emergencyContactPhone: string;
  emergencyContactRelation: string;
}

export const studentService = {
  async getMyProfile(): Promise<StudentProfile> {
    const response = await apiClient.get('/api/students/me');
    return response.data;
  },

  async createProfile(data: CreateStudentData): Promise<StudentProfile> {
    const response = await apiClient.post('/api/students', data);
    return response.data;
  },

  async updateProfile(id: number, data: Partial<CreateStudentData>): Promise<StudentProfile> {
    const response = await apiClient.put(`/api/students/${id}`, data);
    return response.data;
  },

  async getAllStudents(page = 0, size = 20) {
    const response = await apiClient.get('/api/students', {
      params: { page, size }
    });
    return response.data;
  },

  async searchStudents(query: string, page = 0, size = 20) {
    const response = await apiClient.get('/api/students/search', {
      params: { q: query, page, size }
    });
    return response.data;
  }
};