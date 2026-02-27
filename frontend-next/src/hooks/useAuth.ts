// ==================== src/hooks/useAuth.ts ====================
import { useAuthStore } from '@/store/authStore';
import { authService, LoginData, RegisterData } from '@/lib/api/auth.service';
import { useRouter } from 'next/navigation';
import toast from 'react-hot-toast';

export function useAuth() {
  const { user, isAuthenticated, setAuth, logout } = useAuthStore();
  const router = useRouter();

  const login = async (data: LoginData) => {
    try {
      const response = await authService.login(data);
      setAuth(
        {
          id: response.userId,
          email: response.email,
          firstName: response.firstName,
          lastName: response.lastName,
          role: response.role,
        },
        response.token
      );
      localStorage.setItem('refreshToken', response.refreshToken);
      toast.success('Connexion réussie!');
      router.push('/dashboard');
    } catch (error: any) {
      toast.error(error.response?.data?.message || 'Erreur de connexion');
      throw error;
    }
  };

  const register = async (data: RegisterData) => {
    try {
      const response = await authService.register(data);
      setAuth(
        {
          id: response.userId,
          email: response.email,
          firstName: response.firstName,
          lastName: response.lastName,
          role: response.role,
        },
        response.token
      );
      localStorage.setItem('refreshToken', response.refreshToken);
      toast.success(response.message || 'Inscription réussie!');
      router.push('/profile/complete');
    } catch (error: any) {
      toast.error(error.response?.data?.message || "Erreur d'inscription");
      throw error;
    }
  };

  const signOut = () => {
    authService.logout();
    logout();
    router.push('/login');
    toast.success('Déconnexion réussie');
  };

  return {
    user,
    isAuthenticated,
    login,
    register,
    logout: signOut,
  };
}