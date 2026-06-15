import { useAuthStore } from '../store/authStore';
import { authService } from '../services/authService';
import { useNavigate } from 'react-router-dom';

export function useAuth() {
  const { setAuth, logout: storeLogout, token, fullName, role } = useAuthStore();
  const navigate = useNavigate();

  const login = async (username: string, password: string) => {
    const data = await authService.login(username, password);
    setAuth(data);
    navigate('/pos');
  };

  const logout = () => {
    storeLogout();
    navigate('/login');
  };

  return { login, logout, isAuthenticated: !!token, fullName, role };
}
