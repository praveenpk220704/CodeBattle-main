import React, { useContext, useEffect, useState } from 'react';
import { AuthContext } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import WebSocketService from '../websocket/StompClient';
import api from '../services/api';
import { Swords, Activity, Trophy, Search, Code2, Database, Globe, BrainCircuit, ChevronRight, XCircle, Bot } from 'lucide-react';
import BattleSelectModal from '../components/BattleSelectModal';
import MatchFoundModal from '../components/MatchFoundModal';

const Dashboard = () => {
    const { user } = useContext(AuthContext);
    const navigate = useNavigate();
    const [findingMatch, setFindingMatch] = useState(false);
    const [selectedCategory, setSelectedCategory] = useState(null);
    const [selectedDifficulty, setSelectedDifficulty] = useState(null);
    const [leaderboard, setLeaderboard] = useState([]);
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [foundMatch, setFoundMatch] = useState(null);
    const [searchTimeout, setSearchTimeout] = useState(false);
    const [matchError, setMatchError] = useState(null);

    useEffect(() => {
        api.get('/leaderboard').then(res => {
            setLeaderboard(res.data.slice(0, 5));
        }).catch(err => console.error(err));

        WebSocketService.connect(() => {
            if (user) {
                WebSocketService.subscribe(`/topic/match-status/${user.username}`, (match) => {
                    if (match && match.status === 'FOUND') {
                        setFoundMatch(match);
                        setFindingMatch(false);
                    } else if (match && match.status === 'IN_PROGRESS') {
                        setFoundMatch(null);
                        navigate(`/battle/${user.username}`, { state: { match } });
                    }
                });
            }
        });

    }, [user, navigate]);

    useEffect(() => {
        let timer;
        if (findingMatch) {
            timer = setTimeout(() => {
                setSearchTimeout(true);
            }, 30000);
        } else {
            setSearchTimeout(false);
        }
        return () => clearTimeout(timer);
    }, [findingMatch]);

    const handleStartMatch = async (battleType, difficulty, language) => {
        setIsModalOpen(false);
        setSelectedCategory(battleType);
        setSelectedDifficulty(difficulty);
        setFindingMatch(true);
        setSearchTimeout(false);
        setMatchError(null);
        try {
            const res = await api.post('/match/create', { battleType, difficulty, language });
            if (res.data.status === 'IN_PROGRESS') {
                navigate(`/battle/${user.username}`, { state: { match: res.data } });
            } else if (res.data.status === 'FOUND') {
                setFoundMatch(res.data);
                setFindingMatch(false);
            }
        } catch (error) {
            console.error("Failed to start match", error);
            const msg = error?.response?.data?.message || error?.response?.data || 'Failed to start match. Please try again.';
            setMatchError(typeof msg === 'string' ? msg : 'No problems available for this battle type. Please ask an admin to add questions.');
            setFindingMatch(false);
            setSelectedCategory(null);
            setSelectedDifficulty(null);
        }
    };

    const handleAcceptMatch = async (matchId) => {
        try {
            const res = await api.post('/match/accept', { matchId });
            if (res.data.status === 'IN_PROGRESS') {
                setFoundMatch(null);
                navigate(`/battle/${user.username}`, { state: { match: res.data } });
            } else {
                setFoundMatch(res.data);
            }
        } catch (err) {
            console.error(err);
        }
    };

    const totalBattles = (user?.wins || 0) + (user?.losses || 0);
    const winRate = totalBattles > 0 ? Math.round(((user?.wins || 0) / totalBattles) * 100) : 0;

    return (
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">

                {/* Left Column: Profile & Battle Selection */}
                <div className="lg:col-span-2 space-y-8">
                    {/* Welcome Card */}
                    <div className="bg-slate-800 rounded-2xl p-8 border border-slate-700 shadow-xl relative overflow-hidden">
                        <div className="absolute top-0 right-0 -mt-4 -mr-4 w-40 h-40 bg-indigo-500/10 rounded-full blur-3xl"></div>
                        <h1 className="text-3xl font-bold text-white mb-1">Welcome back, <span className="text-indigo-400">{user?.username}</span>!</h1>
                        <p className="text-slate-400 mb-8">Enter the arena, choose your topic, and challenge opponent.</p>

                        <div className="grid grid-cols-3 gap-4">
                            <div className="bg-slate-900/50 rounded-xl p-4 border border-slate-700/50">
                                <div className="text-slate-400 text-sm mb-1 flex items-center gap-2"><Trophy className="h-4 w-4 text-indigo-400"/>Rating</div>
                                <div className="text-2xl font-bold text-white">{user?.rating || 1000}</div>
                            </div>
                            <div className="bg-slate-900/50 rounded-xl p-4 border border-slate-700/50">
                                <div className="text-slate-400 text-sm mb-1 flex items-center gap-2"><Swords className="h-4 w-4 text-emerald-400"/>Battles</div>
                                <div className="text-2xl font-bold text-white">{totalBattles}</div>
                            </div>
                            <div className="bg-slate-900/50 rounded-xl p-4 border border-slate-700/50">
                                <div className="text-slate-400 text-sm mb-1 flex items-center gap-2"><Activity className="h-4 w-4 text-blue-400"/>Win Rate</div>
                                <div className="text-2xl font-bold text-white">{winRate}%</div>
                            </div>
                        </div>
                    </div>

                    {/* Battle Start CTA Banner */}
                    <div className="bg-gradient-to-r from-slate-800 to-indigo-950/40 rounded-2xl p-8 border border-slate-700 shadow-2xl relative overflow-hidden flex flex-col md:flex-row items-center justify-between gap-6">
                        <div className="absolute top-0 left-0 w-full h-full bg-[radial-gradient(ellipse_at_center,_var(--tw-gradient-stops))] from-indigo-500/10 via-transparent to-transparent pointer-events-none"></div>
                        <div className="space-y-2 relative z-10">
                            <h2 className="text-2xl font-black text-white flex items-center gap-2">
                                <Swords className="h-6 w-6 text-indigo-400 animate-pulse" />
                                Ready to Enter the Arena?
                            </h2>
                            <p className="text-slate-400 text-sm max-w-md">
                                Challenge other coders in real-time. Pick your topic, choose your difficulty, and prove your programming supremacy!
                            </p>
                        </div>
                        <button
                            onClick={() => setIsModalOpen(true)}
                            disabled={findingMatch}
                            className="group relative px-8 py-4 bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-500 hover:to-purple-500 text-white font-extrabold text-lg rounded-xl shadow-lg hover:shadow-indigo-550/30 transform hover:-translate-y-0.5 transition-all duration-300 disabled:opacity-50 disabled:cursor-not-allowed z-10 flex items-center gap-2 whitespace-nowrap"
                        >
                            {findingMatch ? (
                                <>
                                    <div className="w-5 h-5 border-2 border-white border-t-transparent rounded-full animate-spin"></div>
                                    Finding Opponent...
                                </>
                            ) : (
                                <>
                                    ⚔️ Start Battle
                                </>
                            )}
                        </button>
                    </div>

                    {matchError && (
                        <div className="bg-rose-500/10 border border-rose-500/30 rounded-2xl p-5 flex items-start gap-4">
                            <div className="text-rose-400 mt-0.5">⚠️</div>
                            <div>
                                <p className="text-rose-300 font-bold text-sm">Battle Setup Failed</p>
                                <p className="text-rose-400/80 text-xs mt-1">{matchError}</p>
                            </div>
                            <button onClick={() => setMatchError(null)} className="ml-auto text-rose-400 hover:text-white text-lg leading-none">✕</button>
                        </div>
                    )}

                    {findingMatch && (
                        <div className="bg-slate-850 border border-indigo-500/20 rounded-2xl p-8 text-center shadow-2xl space-y-4 relative overflow-hidden">
                            <div className="absolute inset-0 bg-gradient-to-r from-indigo-500/5 to-purple-500/5 animate-pulse pointer-events-none"></div>
                            
                            {!searchTimeout ? (
                                <>
                                    <div className="flex justify-center">
                                        <div className="relative">
                                            <div className="w-16 h-16 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin"></div>
                                            <div className="absolute inset-0 flex items-center justify-center">
                                                <Swords className="h-6 w-6 text-indigo-400 animate-bounce" />
                                            </div>
                                        </div>
                                    </div>
                                    <div>
                                        <h3 className="text-xl font-extrabold text-white">Searching for Opponent...</h3>
                                        <p className="text-slate-400 text-xs mt-1">
                                            Matching you for <span className="text-indigo-400 font-bold">{selectedCategory?.replace('_', ' ')}</span> battle at <span className="text-purple-400 font-bold">{selectedDifficulty}</span> difficulty.
                                        </p>
                                    </div>
                                    <button 
                                        onClick={() => {
                                            setFindingMatch(false);
                                            setSelectedCategory(null);
                                            setSelectedDifficulty(null);
                                        }}
                                        className="px-5 py-2 bg-slate-800 hover:bg-slate-750 text-slate-350 hover:text-white border border-slate-700/60 rounded-xl text-xs font-semibold transition-all hover:scale-105"
                                    >
                                        Cancel Search
                                    </button>
                                </>
                            ) : (
                                <div className="space-y-6">
                                    <div>
                                        <h3 className="text-xl font-extrabold text-white">No Opponent Found</h3>
                                        <p className="text-slate-400 text-xs mt-1">
                                            Matchmaking is taking longer than expected.
                                        </p>
                                    </div>
                                    
                                    <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                                        <button 
                                            onClick={() => setSearchTimeout(false)}
                                            className="px-4 py-3 bg-indigo-600 hover:bg-indigo-500 text-white rounded-xl text-sm font-bold transition-all flex items-center justify-center gap-2"
                                        >
                                            <Search className="w-4 h-4" /> Keep Searching
                                        </button>
                                        <button 
                                            onClick={() => {
                                                alert("Bot opponent feature coming soon!");
                                            }}
                                            className="px-4 py-3 bg-purple-600 hover:bg-purple-500 text-white rounded-xl text-sm font-bold transition-all flex items-center justify-center gap-2"
                                        >
                                            <Bot className="w-4 h-4" /> Play AI Bot
                                        </button>
                                        <button 
                                            onClick={() => {
                                                setFindingMatch(false);
                                                setSelectedCategory(null);
                                                setSelectedDifficulty(null);
                                            }}
                                            className="px-4 py-3 bg-slate-700 hover:bg-slate-600 text-white rounded-xl text-sm font-bold transition-all flex items-center justify-center gap-2"
                                        >
                                            <XCircle className="w-4 h-4" /> Cancel
                                        </button>
                                    </div>
                                </div>
                            )}
                        </div>
                    )}
                </div>

                {/* Right Column: Leaderboard */}
                <div className="space-y-6">
                    <div className="bg-slate-800 rounded-2xl p-6 border border-slate-700 shadow-xl">
                        <h3 className="text-lg font-bold text-white mb-4 flex items-center gap-2">
                            <Trophy className="h-5 w-5 text-yellow-400" />
                            Top Players
                        </h3>
                        <div className="space-y-4">
                            {leaderboard.map((player, idx) => (
                                <div key={idx} className="flex items-center justify-between p-3 rounded-lg bg-slate-900/50 border border-slate-700/50">
                                    <div className="flex items-center gap-3">
                                        <span className={`font-bold text-sm w-6 ${idx === 0 ? 'text-yellow-400' : idx === 1 ? 'text-slate-300' : idx === 2 ? 'text-amber-600' : 'text-slate-500'}`}>
                                            #{idx + 1}
                                        </span>
                                        <span className="font-medium text-gray-200">{player.user?.username || 'Unknown'}</span>
                                    </div>
                                    <span className="text-indigo-400 font-bold">{player.rating || player.score || 0}</span>
                                </div>
                            ))}
                        </div>
                    </div>
                </div>
            </div>
            
            <BattleSelectModal 
                isOpen={isModalOpen} 
                onClose={() => setIsModalOpen(false)} 
                onStartMatch={handleStartMatch} 
            />

            <MatchFoundModal 
                isOpen={!!foundMatch}
                match={foundMatch}
                currentUser={user}
                onAccept={handleAcceptMatch}
            />
        </div>
    );
};

export default Dashboard;
