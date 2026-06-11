import React, { useEffect, useState } from 'react';
import { UserPlus, Code2, Swords, Timer, Check, X } from 'lucide-react';

const MatchFoundModal = ({ isOpen, match, currentUser, onAccept }) => {
    const [timeLeft, setTimeLeft] = useState(15);
    
    useEffect(() => {
        if (!isOpen) {
            setTimeLeft(15);
            return;
        }

        const timer = setInterval(() => {
            setTimeLeft(prev => {
                if (prev <= 1) {
                    clearInterval(timer);
                    // Could auto-decline here if needed
                    return 0;
                }
                return prev - 1;
            });
        }, 1000);

        return () => clearInterval(timer);
    }, [isOpen]);

    if (!isOpen || !match) return null;

    const isPlayer1 = match.player1?.username === currentUser?.username;
    const opponent = isPlayer1 ? match.player2 : match.player1;
    const hasAccepted = isPlayer1 ? match.player1Accepted : match.player2Accepted;

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/80 backdrop-blur-sm">
            <div className="bg-slate-800 border border-indigo-500/30 rounded-2xl p-8 max-w-md w-full shadow-2xl relative overflow-hidden animate-in fade-in zoom-in duration-300">
                <div className="absolute top-0 left-0 w-full h-1 bg-slate-700">
                    <div 
                        className="h-full bg-gradient-to-r from-indigo-500 to-purple-500 transition-all duration-1000 ease-linear"
                        style={{ width: `${(timeLeft / 15) * 100}%` }}
                    />
                </div>
                
                <div className="absolute -top-10 -right-10 w-32 h-32 bg-indigo-500/20 rounded-full blur-2xl"></div>
                <div className="absolute -bottom-10 -left-10 w-32 h-32 bg-purple-500/20 rounded-full blur-2xl"></div>

                <div className="relative z-10 text-center space-y-6">
                    <div className="inline-flex items-center justify-center w-20 h-20 rounded-full bg-indigo-500/10 border-2 border-indigo-500/50 mb-2 shadow-[0_0_15px_rgba(99,102,241,0.5)]">
                        <Swords className="w-10 h-10 text-indigo-400 animate-bounce" />
                    </div>

                    <div>
                        <h2 className="text-3xl font-black text-white tracking-tight">Match Found!</h2>
                        <p className="text-slate-400 mt-2">Get ready to prove your skills</p>
                    </div>

                    <div className="bg-slate-900/50 rounded-xl p-6 border border-slate-700/50">
                        <div className="flex flex-col items-center gap-4">
                            <div className="w-16 h-16 rounded-full bg-slate-700 flex items-center justify-center border-2 border-slate-600">
                                <span className="text-2xl font-bold text-white">
                                    {opponent?.username?.charAt(0).toUpperCase()}
                                </span>
                            </div>
                            <div>
                                <h3 className="text-xl font-bold text-white">{opponent?.username}</h3>
                                <div className="text-sm text-indigo-400 font-medium">Rating: {opponent?.rating || 1000}</div>
                            </div>
                        </div>

                        <div className="mt-6 pt-6 border-t border-slate-700/50 grid grid-cols-2 gap-4 text-left">
                            <div>
                                <span className="text-xs text-slate-500 uppercase font-bold tracking-wider">Type</span>
                                <div className="text-white font-medium flex items-center gap-2 mt-1">
                                    <Code2 className="w-4 h-4 text-indigo-400" />
                                    {match.battleType?.replace('_', ' ')}
                                </div>
                            </div>
                            <div>
                                <span className="text-xs text-slate-500 uppercase font-bold tracking-wider">Difficulty</span>
                                <div className="text-white font-medium flex items-center gap-2 mt-1">
                                    <Timer className="w-4 h-4 text-purple-400" />
                                    {match.difficulty}
                                </div>
                            </div>
                        </div>
                    </div>

                    <div className="pt-2">
                        {hasAccepted ? (
                            <div className="py-3 px-4 rounded-xl bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 font-bold flex items-center justify-center gap-2">
                                <Check className="w-5 h-5" />
                                Waiting for opponent...
                            </div>
                        ) : (
                            <button
                                onClick={() => onAccept(match.id)}
                                className="w-full py-4 rounded-xl bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-500 hover:to-purple-500 text-white font-black text-lg shadow-lg hover:shadow-indigo-500/25 transition-all transform hover:-translate-y-0.5 active:translate-y-0"
                            >
                                Accept Challenge
                            </button>
                        )}
                    </div>
                </div>
            </div>
        </div>
    );
};

export default MatchFoundModal;
