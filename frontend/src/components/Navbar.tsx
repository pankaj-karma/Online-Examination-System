import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
    const { isAuthenticated, logout } = useAuth();

    return (
        <nav className="bg-slate-900 text-white px-6 py-4 shadow-lg">
            <div className="max-w-7xl mx-auto flex justify-between items-center">
                <Link to="/" className="text-xl font-black tracking-wider text-indigo-400">EXAM<span className="text-white">OS</span></Link>
                <div className="flex gap-6 items-center font-medium">
                    <Link to="/dashboard" className="hover:text-indigo-400 transition-colors">Dashboard</Link>
                    {isAuthenticated ? (
                        <button onClick={logout} className="bg-red-500/10 text-red-400 border border-red-500/20 px-4 py-1.5 rounded-md hover:bg-red-500 hover:text-white transition-all">Logout</button>
                    ) : (
                        <Link to="/login" className="bg-indigo-600 hover:bg-indigo-500 text-white px-4 py-1.5 rounded-md transition-all">Sign In</Link>
                    )}
                </div>
            </div>
        </nav>
    );
}