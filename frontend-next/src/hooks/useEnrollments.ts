// ==================== src/hooks/useEnrollments.ts ====================
import { useQuery, useMutation, useQueryClient } from 'react-query';
import { enrollmentService } from '@/lib/api/enrollment.service';
import toast from 'react-hot-toast';
import { useRouter } from 'next/navigation';

export function useEnrollments() {
  const queryClient = useQueryClient();
  const router = useRouter();

  const { data: enrollments, isLoading } = useQuery(
    'myEnrollments',
    () => enrollmentService.getMyEnrollments()
  );

  const createEnrollmentMutation = useMutation(
    enrollmentService.createEnrollment,
    {
      onSuccess: (data) => {
        queryClient.invalidateQueries('myEnrollments');
        toast.success('Inscription réussie!');
        router.push(`/enrollments/${data.id}/payment`);
      },
      onError: (error: any) => {
        toast.error(error.response?.data?.message || "Erreur d'inscription");
      }
    }
  );

  return {
    enrollments: enrollments || [],
    isLoading,
    createEnrollment: createEnrollmentMutation.mutate,
    isCreating: createEnrollmentMutation.isLoading,
  };
}
