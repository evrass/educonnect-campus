import type { Metadata } from 'next';
import { Inter } from 'next/font/google';
import { Toaster } from 'react-hot-toast';
import { QueryClient, QueryClientProvider } from 'react-query';
import { Navbar } from '@/components/layout/Navbar';
import '@/styles/globals.css';

const inter = Inter({ subsets: ['latin'] });
const queryClient = new QueryClient();

export const metadata: Metadata = {
  title: 'EduConnect Campus',
  description: 'Plateforme de gestion éducative',
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="fr">
      <body className={inter.className}>
        <QueryClientProvider client={queryClient}>
          <Navbar />
          {children}
          <Toaster position="top-right" />
        </QueryClientProvider>
      </body>
    </html>
  );
}