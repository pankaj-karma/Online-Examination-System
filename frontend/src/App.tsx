import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Navbar from './components/Navbar';
import DashboardPage from './pages/DashboardPage';

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <div className="min-h-screen bg-slate-50">
          <Navbar />
          <Routes>
            <Route path="/" element={<div className="text-center py-32 font-bold text-2xl text-slate-400">Landing Page Placeholder</div>} />
            <Route path="/dashboard" element={<DashboardPage />} />
            <Route path="/login" element={<div className="text-center py-32 font-bold text-2xl text-slate-400">Login Page Placeholder</div>} />
          </Routes>
        </div>
      </BrowserRouter>
    </AuthProvider>
  );
}