import apiClient from './client';

export interface Course {
  id: number;
  courseCode: string;
  courseName: string;
  description: string;
  level: string;
  type: string;
  tuitionFees: number;
  currency: string;
  duration: number;
  maxCapacity: number;
  currentEnrollments: number;
  availableSeats: number;
  status: string;
  department: string;
  language: string;
  imageUrl?: string;
}

export const courseService = {
  async getAllCourses(page = 0, size = 20) {
    const response = await apiClient.get('/api/courses', {
      params: { page, size }
    });
    return response.data;
  },

  async getOpenCourses() {
    const response = await apiClient.get('/api/courses/open');
    return response.data;
  },

  async getCourseById(id: number): Promise<Course> {
    const response = await apiClient.get(`/api/courses/${id}`);
    return response.data;
  },

  async searchCourses(query: string, filters?: any) {
    const response = await apiClient.get('/api/courses/search', {
      params: { q: query, ...filters }
    });
    return response.data;
  }
};
