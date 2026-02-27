// ==================== src/hooks/useStudent.ts ====================
import { useQuery, useMutation, useQueryClient } from 'react-query';
import { studentService } from '@/lib/api/student.service';
import toast from 'react-hot-toast';

export function useStudent() {
  const queryClient = useQueryClient();

  const { data: profile, isLoading } = useQuery(
    'studentProfile',
    () => studentService.getMyProfile(),
    {
      retry: 1,
      onError: () => {
        // Profile doesn't exist yet
      }
    }
  );

  const createProfileMutation = useMutation(
    studentService.createProfile,
    {
      onSuccess: () => {
        queryClient.invalidateQueries('studentProfile');
        toast.success('Profil créé avec succès!');
      },
      onError: (error: any) => {
        toast.error(error.response?.data?.message || 'Erreur de création du profil');
      }
    }
  );

  const updateProfileMutation = useMutation(
    ({ id, data }: { id: number; data: any }) => studentService.updateProfile(id, data),
    {
      onSuccess: () => {
        queryClient.invalidateQueries('studentProfile');
        toast.success('Profil mis à jour!');
      },
      onError: (error: any) => {
        toast.error(error.response?.data?.message || 'Erreur de mise à jour');
      }
    }
  );

  return {
    profile,
    isLoading,
    createProfile: createProfileMutation.mutate,
    updateProfile: updateProfileMutation.mutate,
    isCreating: createProfileMutation.isLoading,
    isUpdating: updateProfileMutation.isLoading,
  };
}