import React, { useContext } from 'react';
import { Link } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';
import { Code, LogOut, User, Trophy, LayoutDashboard, Settings } from 'lucide-react';

const Navbar = () => {
    const { user, logout } = useContext(AuthContext);

    return (
        <nav className="bg-slate-900 border-b border-slate-800 sticky top-0 z-50">
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                <div className="flex items-center justify-between h-16">
                    <div className="flex items-center">
                        <Link to="/" className="flex items-center gap-2 text-indigo-400 font-bold text-xl tracking-tight">
                            <Code className="h-6 w-6" />
                            <span>CodeBattle</span>
                        </Link>
                    </div>
                    
                    {user && (
                        <div className="hidden md:block">
                            <div className="ml-10 flex items-baseline space-x-8">
                                <Link to="/dashboard" className="text-gray-300 hover:text-white px-3 py-2 rounded-md text-sm font-medium flex items-center gap-2 transition-colors">
                                    <LayoutDashboard className="h-4 w-4" /> Dashboard
                                </Link>
                                <Link to="/leaderboard" className="text-gray-300 hover:text-white px-3 py-2 rounded-md text-sm font-medium flex items-center gap-2 transition-colors">
                                    <Trophy className="h-4 w-4" /> Leaderboard
                                </Link>
                                {user.role === 'ROLE_ADMIN' && (
                                    <Link to="/admin" className="text-gray-300 hover:text-white px-3 py-2 rounded-md text-sm font-medium flex items-center gap-2 transition-colors">
                                        <Settings className="h-4 w-4" /> Admin Panel
                                    </Link>
                                )}
                            </div>
                        </div>
                    )}

                    <div className="flex items-center gap-4">
                        {user ? (
                            <>
                                <div className="flex items-center gap-2 bg-slate-800 px-3 py-1.5 rounded-full border border-slate-700">
                                    <User className="h-4 w-4 text-indigo-400" />
                                    <span className="text-sm font-medium text-gray-200">{user.username}</span>
                                    <span className="text-xs font-bold text-emerald-400 bg-emerald-400/10 px-2 py-0.5 rounded-full">{user.rating}</span>
                                </div>
                                <button onClick={logout} className="text-gray-400 hover:text-red-400 p-2 rounded-full transition-colors">
                                    <LogOut className="h-5 w-5" />
                                </button>
                            </>
                        ) : (
                            <div className="flex gap-4">
                                <Link to="/login" className="text-gray-300 hover:text-white px-3 py-2 text-sm font-medium transition-colors">Log In</Link>
                                <Link to="/register" className="bg-indigo-600 hover:bg-indigo-500 text-white px-4 py-2 rounded-lg text-sm font-medium transition-colors">Sign Up</Link>
                            </div>
                        )}
                    </div>
                </div>
            </div>
        </nav>
    );
};

export default Navbar;
