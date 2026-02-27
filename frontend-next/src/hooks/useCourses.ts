// ==================== src/hooks/useCourses.ts ====================
import { useQuery } from 'react-query';
import { courseService } from '@/lib/api/course.service';

export function useCourses() {
  const { data: courses, isLoading } = useQuery(
    'openCourses',
    () => courseService.getOpenCourses()
  );

  return {
    courses: courses || [],
    isLoading,
  };
}

export function useCourse(id: number) {
  const { data: course, isLoading } = useQuery(
    ['course', id],
    () => courseService.getCourseById(id),
    {
      enabled: !!id,
    }
  );

  return {
    course,
    isLoading,
  };
}