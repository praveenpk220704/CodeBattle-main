import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { Trophy, Swords, Crosshair, Medal } from 'lucide-react';

const Leaderboard = () => {
    const [leaderboard, setLeaderboard] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchLeaderboard = async () => {
            try {
                const res = await api.get('/leaderboard');
                setLeaderboard(res.data);
            } catch (err) {
                console.error(err);
            } finally {
                setLoading(false);
            }
        };
        fetchLeaderboard();
    }, []);

    if (loading) return <div className="p-8 text-white text-center">Loading rankings...</div>;

    return (
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
            <div className="flex items-center gap-4 mb-8">
                <div className="p-3 bg-yellow-500/20 rounded-xl">
                    <Trophy className="h-8 w-8 text-yellow-400" />
                </div>
                <div>
                    <h1 className="text-3xl font-bold text-white">Global Leaderboard</h1>
                    <p className="text-slate-400">Top ranked developers worldwide</p>
                </div>
            </div>

            <div className="bg-slate-800 rounded-2xl border border-slate-700 overflow-hidden shadow-xl">
                <div className="overflow-x-auto">
                    <table className="w-full text-left text-sm text-slate-300">
                        <thead className="bg-slate-900/50 text-xs uppercase text-slate-400 border-b border-slate-700">
                            <tr>
                                <th className="px-6 py-4">Rank</th>
                                <th className="px-6 py-4">Developer</th>
                                <th className="px-6 py-4">Rating</th>
                                <th className="px-6 py-4">Battles</th>
                                <th className="px-6 py-4">Win Rate</th>
                            </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-700/50">
                            {leaderboard.map((row, idx) => (
                                <tr key={idx} className="hover:bg-slate-700/30 transition-colors">
                                    <td className="px-6 py-4">
                                        <div className="flex items-center gap-2">
                                            {idx < 3 ? <Medal className={`h-5 w-5 ${idx === 0 ? 'text-yellow-400' : idx === 1 ? 'text-slate-300' : 'text-amber-600'}`} /> : <span className="text-slate-500 ml-2 font-mono">#{idx + 1}</span>}
                                        </div>
                                    </td>
                                    <td className="px-6 py-4 font-bold text-white">{row.user?.username || 'Unknown'}</td>
                                    <td className="px-6 py-4">
                                        <span className="text-indigo-400 font-bold bg-indigo-400/10 px-3 py-1 rounded-full">{row.rating || 1000}</span>
                                    </td>
                                    <td className="px-6 py-4">
                                        <div className="flex items-center gap-2 text-slate-300">
                                            <Swords className="h-4 w-4 text-slate-500"/> {row.totalBattles}
                                        </div>
                                    </td>
                                    <td className="px-6 py-4">
                                        <div className="flex items-center gap-2 text-slate-300">
                                            <Crosshair className="h-4 w-4 text-emerald-400"/> {row.winRate ? row.winRate.toFixed(1) : 0}%
                                        </div>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    );
};

export default Leaderboard;
