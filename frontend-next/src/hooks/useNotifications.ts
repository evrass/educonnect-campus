// ==================== src/hooks/useNotifications.ts ====================
import { useEffect, useState } from 'react';
import { io, Socket } from 'socket.io-client';
import { useAuthStore } from '@/store/authStore';
import toast from 'react-hot-toast';

const NOTIFICATION_URL = process.env.NEXT_PUBLIC_NOTIFICATION_URL || 'http://localhost:3001';

export function useNotifications() {
  const [socket, setSocket] = useState<Socket | null>(null);
  const [notifications, setNotifications] = useState<any[]>([]);
  const { user } = useAuthStore();

  useEffect(() => {
    if (!user) return;

    const newSocket = io(NOTIFICATION_URL);
    
    newSocket.on('connect', () => {
      console.log('🔌 WebSocket connecté');
      // Authentifier l'utilisateur
      newSocket.emit('authenticate', user.id);
    });

    newSocket.on('notification', (notification) => {
      console.log('🔔 Notification reçue:', notification);
      setNotifications((prev) => [notification, ...prev]);
      
      // Afficher un toast
      toast.success(notification.message, {
        duration: 5000,
      });
    });

    newSocket.on('disconnect', () => {
      console.log('👋 WebSocket déconnecté');
    });

    setSocket(newSocket);

    return () => {
      newSocket.disconnect();
    };
  }, [user]);

  return {
    notifications,
    isConnected: socket?.connected || false,
  };
}
