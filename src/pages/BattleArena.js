import React, { useState, useEffect, useContext } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import Editor from '@monaco-editor/react';
import api from '../services/api';
import { AuthContext } from '../context/AuthContext';
import WebSocketService from '../websocket/StompClient';
import { Play, Send, Clock, Trophy, Target, AlertCircle } from 'lucide-react';

/**
 * Returns the correct starter code for a problem given the active language.
 * If the stored starterCode is Java but the user is coding in Python (or vice-versa),
 * a sensible language-specific template is generated instead.
 */
const getStarterCode = (problem, lang) => {
    if (!problem) return '';
    const stored = problem.starterCode || '';
    const storedLang = stored.includes('import java') || stored.includes('class Solution')
        ? 'java'
        : stored.startsWith('--') || stored.toUpperCase().includes('SELECT')
            ? 'sql'
            : 'python';

    const normalLang = (lang || 'java').toLowerCase();

    // SQL problems always use their own starter
    if (normalLang === 'sql' || problem.topic === 'SQL') return stored || '-- Write your SQL query here\n';

    // If stored starter matches the target language, use it
    if (storedLang === normalLang) return stored;

    // Otherwise generate the right template
    if (normalLang === 'python') {
        return `# ${problem.title}\n# Read input below and implement your solution\nimport sys\ninput = sys.stdin.readline\n\n# Write your Python solution here\n`;
    }

    // Java fallback
    return `import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        // Write your solution here\n    }\n}`;
};

const BattleArena = () => {
    const { user } = useContext(AuthContext);
    const location = useLocation();
    const navigate = useNavigate();
    const match = location.state?.match;
    
    const [problems, setProblems] = useState([]);
    const [currentProblemIdx, setCurrentProblemIdx] = useState(0);
    const [code, setCode] = useState('');
    const [language, setLanguage] = useState(match?.language?.toLowerCase() || 'java');
    const [output, setOutput] = useState(null);
    const [loading, setLoading] = useState(false);
    const [matchStatus, setMatchStatus] = useState('WAITING');
    
    // New States
    const [countdown, setCountdown] = useState(3);
    const [timeLeft, setTimeLeft] = useState(30 * 60); // 30 mins
    const [myProgress, setMyProgress] = useState({ score: 0, problemsSolved: 0, testCasesPassed: 0 });
    const [opponentProgress, setOpponentProgress] = useState({ score: 0, problemsSolved: 0, testCasesPassed: 0 });
    const [winnerMsg, setWinnerMsg] = useState('');

    const problemsRef = React.useRef(problems);
    const currentProblemIdxRef = React.useRef(currentProblemIdx);

    useEffect(() => {
        problemsRef.current = problems;
        currentProblemIdxRef.current = currentProblemIdx;
    }, [problems, currentProblemIdx]);

    useEffect(() => {
        if (!match) {
            navigate('/dashboard');
            return;
        }
        
        const fetchProblems = async () => {
            const promises = match.problemIds.map(id => api.get(`/problem/${id}`));
            const results = await Promise.all(promises);
            setProblems(results.map(res => res.data));
            if (results.length > 0) {
                const firstProblem = results[0].data;
                const activeLang = firstProblem.topic === 'SQL'
                    ? 'sql'
                    : (match?.language?.toLowerCase() || 'java');
                setLanguage(activeLang);
                setCode(getStarterCode(firstProblem, activeLang));
            }
        };
        fetchProblems();
    }, [match, navigate]);

    useEffect(() => {
        if (!match) return;

        WebSocketService.connect(() => {
            WebSocketService.subscribe(`/topic/match/${match.battleId}`, (msg) => {
                if (typeof msg === 'string' && msg.includes('Completed')) {
                    setMatchStatus('COMPLETED');
                    setWinnerMsg(msg);
                }
            });
            WebSocketService.subscribe(`/topic/match/${match.battleId}/progress`, (progress) => {
                try {
                    const data = typeof progress === 'string' ? JSON.parse(progress) : progress;
                    console.log('Progress update received:', data);
                    if (data.username === user.username) {
                        setMyProgress(data);
                    } else {
                        setOpponentProgress(data);
                    }
                } catch(e) { console.error('Progress parse error:', e); }
            });
            WebSocketService.subscribe(`/topic/user/${user.username}/submission`, (msg) => {
                try {
                    const data = typeof msg === 'string' ? JSON.parse(msg) : msg;
                    console.log('Submission result received via WebSocket:', data);
                    setOutput(data);
                    setLoading(false);
                    if (data.status === 'ACCEPTED') {
                        const curIdx = currentProblemIdxRef.current;
                        const probs = problemsRef.current;
                        if (curIdx < probs.length - 1) {
                            setTimeout(() => {
                                const nextProb = probs[curIdx + 1];
                                const nextLang = nextProb.topic === 'SQL'
                                    ? 'sql'
                                    : (match?.language?.toLowerCase() || 'java');
                                setCurrentProblemIdx(curIdx + 1);
                                setLanguage(nextLang);
                                setCode(getStarterCode(nextProb, nextLang));
                                setOutput(null);
                            }, 2000);
                        }
                    }
                } catch (e) {
                    console.error('Failed to parse submission response', e);
                    setLoading(false);
                }
            });
        });

    }, [match, user.username]);

    // Countdown and Timer logic
    useEffect(() => {
        if (countdown > 0) {
            const timer = setTimeout(() => setCountdown(countdown - 1), 1000);
            return () => clearTimeout(timer);
        } else if (countdown === 0 && matchStatus === 'WAITING') {
            setMatchStatus('IN_PROGRESS');
        }
    }, [countdown, matchStatus]);

    useEffect(() => {
        if (matchStatus !== 'IN_PROGRESS') return;
        
        const timer = setInterval(() => {
            setTimeLeft(prev => {
                if (prev <= 1) {
                    clearInterval(timer);
                    // Call timeout endpoint
                    api.post('/match/timeout', { matchId: match.id }).catch(console.error);
                    return 0;
                }
                return prev - 1;
            });
        }, 1000);
        return () => clearInterval(timer);
    }, [matchStatus, match.id]);

    const formatTime = (seconds) => {
        const m = Math.floor(seconds / 60);
        const s = seconds % 60;
        return `${m}:${s < 10 ? '0' : ''}${s}`;
    };

    const handleRun = async () => {
        setLoading(true);
        setOutput({ status: 'PENDING', message: 'Compiling and running... (Java may take a few seconds on first run)' });
        try {
            // /run is synchronous — result comes back directly in the HTTP response
            const res = await api.post('/submission/run', {
                matchId: match.id,
                problemId: problems[currentProblemIdx].id,
                code,
                language
            });
            setOutput(res.data);
        } catch (err) {
            console.error(err);
            setOutput({ status: 'RUNTIME_ERROR', message: 'Server error. Please try again.' });
        } finally {
            setLoading(false);
        }
    };

    const handleSubmit = async () => {
        setLoading(true);
        setOutput({ status: 'PENDING', message: 'Submitting and running all test cases... (Java may take a few seconds)' });
        try {
            // /submit is async — HTTP returns PENDING, final result arrives via WebSocket
            await api.post('/submission/submit', {
                matchId: match.id,
                problemId: problems[currentProblemIdx].id,
                code,
                language
            });
            // loading stays true — the WebSocket subscription (line ~75) will call setLoading(false)
        } catch (err) {
            console.error(err);
            setOutput({ status: 'RUNTIME_ERROR', message: 'Server error. Please try again.' });
            setLoading(false);
        }
    };

    if (match.problemIds?.length === 0) {
        return (
            <div className="flex justify-center items-center h-[calc(100vh-4rem)] bg-slate-900 text-white text-xl p-8 text-center flex-col gap-4">
                <AlertCircle className="w-16 h-16 text-rose-500 mb-2" />
                No problems available for this battle type or language combination!
                <span className="text-sm text-slate-400">Please ask an admin to add questions with the required tags.</span>
                <button onClick={() => navigate('/dashboard')} className="mt-4 px-6 py-2 bg-indigo-600 rounded text-white hover:bg-indigo-500 transition-colors">
                    Back to Dashboard
                </button>
            </div>
        );
    }

    if (!problems.length) return <div className="flex justify-center items-center h-[calc(100vh-4rem)] bg-slate-900 text-white text-xl p-8">Loading battle arena...</div>;

    const currentProblem = problems[currentProblemIdx];
    const opponent = match.player1?.username === user.username ? match.player2 : match.player1;

    return (
        <div className="h-[calc(100vh-4rem)] flex flex-col bg-slate-900 relative">
            
            {/* Live Dashboard Header */}
            <div className="h-16 bg-slate-800 border-b border-slate-700 flex items-center justify-between px-6 shrink-0">
                <div className="flex items-center gap-6">
                    <div className="flex flex-col">
                        <span className="text-xs text-slate-400 font-bold uppercase">You</span>
                        <div className="flex items-center gap-3">
                            <span className="text-emerald-400 font-bold">{myProgress.score} pts</span>
                            <span className="text-xs px-2 py-0.5 bg-emerald-500/10 text-emerald-400 rounded border border-emerald-500/20">{myProgress.problemsSolved}/{problems.length} solved</span>
                        </div>
                    </div>
                </div>

                <div className="flex flex-col items-center">
                    <div className={`flex items-center gap-2 text-xl font-black ${timeLeft < 300 ? 'text-red-500 animate-pulse' : 'text-white'}`}>
                        <Clock className="w-5 h-5" />
                        {formatTime(timeLeft)}
                    </div>
                </div>

                <div className="flex items-center gap-6 text-right">
                    <div className="flex flex-col items-end">
                        <span className="text-xs text-slate-400 font-bold uppercase">{opponent?.username || 'Opponent'}</span>
                        <div className="flex items-center gap-3">
                            <span className="text-xs px-2 py-0.5 bg-rose-500/10 text-rose-400 rounded border border-rose-500/20">{opponentProgress.problemsSolved}/{problems.length} solved</span>
                            <span className="text-rose-400 font-bold">{opponentProgress.score} pts</span>
                        </div>
                    </div>
                </div>
            </div>

            <div className="flex-1 flex flex-col md:flex-row overflow-hidden">
                {/* Left Panel: Problem Description */}
            <div className="w-full md:w-1/3 border-r border-slate-800 flex flex-col overflow-hidden bg-slate-900">
                <div className="p-4 border-b border-slate-800 bg-slate-800/50 flex justify-between items-center">
                    <div className="flex gap-2">
                        {problems.map((p, idx) => (
                            <button 
                                key={idx}
                onClick={() => {
                                    const prob = problems[idx];
                                    const lang = prob.topic === 'SQL'
                                        ? 'sql'
                                        : (match?.language?.toLowerCase() || 'java');
                                    setCurrentProblemIdx(idx);
                                    setLanguage(lang);
                                    setCode(getStarterCode(prob, lang));
                                    setOutput(null);
                                }}
                                className={`w-8 h-8 rounded-full flex items-center justify-center font-bold text-sm transition-colors ${currentProblemIdx === idx ? 'bg-indigo-600 text-white' : 'bg-slate-700 text-slate-300 hover:bg-slate-600'}`}
                            >
                                {idx + 1}
                            </button>
                        ))}
                    </div>
                    <span className={`text-xs px-2 py-1 rounded font-bold ${currentProblem.difficulty === 'EASY' ? 'text-emerald-400 bg-emerald-400/10' : currentProblem.difficulty === 'MEDIUM' ? 'text-yellow-400 bg-yellow-400/10' : 'text-red-400 bg-red-400/10'}`}>
                        {currentProblem.difficulty}
                    </span>
                </div>
                
                <div className="flex-1 overflow-y-auto p-6 scrollbar-thin scrollbar-thumb-slate-700">
                    <h2 className="text-2xl font-bold text-white mb-4">{currentProblem.title}</h2>
                    <div className="prose prose-invert max-w-none text-slate-300 whitespace-pre-line">
                        <p>{currentProblem.description}</p>
                        
                        {match.topic !== 'QUIZ' && (
                            <>
                                <h4 className="text-white font-bold mt-6 mb-2">Input Format</h4>
                                <pre className="bg-slate-800 p-3 rounded-lg text-sm font-mono text-indigo-300">{currentProblem.inputFormat || 'N/A'}</pre>
                                
                                <h4 className="text-white font-bold mt-6 mb-2">Sample Input</h4>
                                <pre className="bg-slate-800 p-3 rounded-lg text-sm font-mono text-emerald-300">{currentProblem.sampleInput}</pre>
                                
                                <h4 className="text-white font-bold mt-6 mb-2">Sample Output</h4>
                                <pre className="bg-slate-800 p-3 rounded-lg text-sm font-mono text-emerald-300">{currentProblem.sampleOutput}</pre>
                            </>
                        )}
                    </div>
                </div>
            </div>

            {/* Right Panel: Editor & Output or Quiz Panel */}
            {match.topic === 'QUIZ' ? (
                <div className="w-full md:w-2/3 flex flex-col justify-center items-center p-8 bg-slate-900 overflow-y-auto">
                    <div className="max-w-md w-full bg-slate-800 rounded-2xl border border-slate-700/80 p-8 shadow-2xl space-y-6 relative overflow-hidden">
                        <div className="absolute top-0 right-0 -mt-8 -mr-8 w-32 h-32 bg-indigo-500/10 rounded-full blur-2xl"></div>
                        
                        <div className="text-center">
                            <span className="text-xs px-2.5 py-1 rounded-full font-bold bg-indigo-500/20 text-indigo-300 uppercase tracking-wider">
                                Concept Quiz
                            </span>
                            <h3 className="text-xl font-extrabold text-white mt-3">Select your Answer</h3>
                            <p className="text-slate-400 text-xs mt-1">Read the question on the left panel carefully before selecting an option.</p>
                        </div>

                        <div className="grid grid-cols-2 gap-4">
                            {['A', 'B', 'C', 'D'].map((option) => (
                                <button
                                    key={option}
                                    onClick={() => setCode(option)}
                                    disabled={loading || matchStatus === 'COMPLETED'}
                                    className={`py-4 rounded-xl font-bold border transition-all duration-200 text-lg ${
                                        code === option 
                                            ? 'bg-indigo-600 text-white border-indigo-500 shadow-lg shadow-indigo-500/20 scale-105' 
                                            : 'bg-slate-900 border-slate-800 text-slate-350 hover:bg-slate-800 hover:border-slate-755'
                                    }`}
                                >
                                    Option {option}
                                </button>
                            ))}
                        </div>

                        <button
                            onClick={handleSubmit}
                            disabled={loading || !code || matchStatus === 'COMPLETED'}
                            className="w-full py-4 bg-emerald-600 hover:bg-emerald-500 text-white font-extrabold rounded-xl shadow-lg hover:shadow-emerald-600/30 transform hover:-translate-y-0.5 transition-all duration-200 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2"
                        >
                            {loading ? (
                                <>
                                    <div className="w-5 h-5 border-2 border-white border-t-transparent rounded-full animate-spin"></div>
                                    Submitting Option...
                                </>
                            ) : (
                                <>
                                    Submit Answer
                                </>
                            )}
                        </button>

                        {output && (
                            <div className={`p-4 rounded-xl text-sm border font-medium ${
                                output.status === 'ACCEPTED' 
                                    ? 'bg-emerald-500/10 border-emerald-500/30 text-emerald-400' 
                                    : 'bg-rose-500/10 border-rose-500/30 text-rose-400'
                            }`}>
                                <div className="font-bold flex items-center gap-2">
                                    {output.status === 'ACCEPTED' ? '✅ Correct Answer!' : '❌ Wrong Answer'}
                                </div>
                                <div className="text-xs text-slate-300 mt-1">{output.message}</div>
                            </div>
                        )}
                    </div>
                </div>
            ) : (
                <div className="w-full md:w-2/3 flex flex-col h-full relative">
                    {/* Editor Header */}
                    <div className="h-14 border-b border-slate-800 bg-slate-900 flex items-center justify-between px-4">
                        <select 
                            value={language} 
                            onChange={(e) => setLanguage(e.target.value)}
                            disabled={currentProblem.topic === 'SQL' || !!match.language}
                            className="bg-slate-800 text-white text-sm rounded-md px-3 py-1.5 border border-slate-700 focus:outline-none focus:ring-1 focus:ring-indigo-500 disabled:opacity-50"
                        >
                            <option value="java">Java</option>
                            <option value="python">Python</option>
                            <option value="sql">SQL</option>
                        </select>

                        <div className="flex gap-3">
                            <button 
                                onClick={handleRun}
                                disabled={loading || matchStatus === 'COMPLETED'}
                                className="flex items-center gap-2 bg-slate-700 hover:bg-slate-600 text-white px-4 py-1.5 rounded-md text-sm font-medium transition-colors"
                            >
                                <Play className="h-4 w-4" /> Run
                            </button>
                            <button 
                                onClick={handleSubmit}
                                disabled={loading || matchStatus === 'COMPLETED'}
                                className="flex items-center gap-2 bg-emerald-600 hover:bg-emerald-500 text-white px-4 py-1.5 rounded-md text-sm font-medium transition-colors"
                            >
                                <Send className="h-4 w-4" /> Submit
                            </button>
                        </div>
                    </div>

                    {/* Editor Area */}
                    <div className="flex-1 min-h-[50%]">
                        <Editor
                            height="100%"
                            language={language}
                            theme="vs-dark"
                            value={code}
                            onChange={(val) => setCode(val)}
                            options={{
                                minimap: { enabled: false },
                                fontSize: 14,
                                padding: { top: 16 },
                                scrollBeyondLastLine: false,
                            }}
                        />
                    </div>

                    {/* Output Console */}
                    <div className="h-1/3 border-t border-slate-800 bg-slate-900 overflow-y-auto">
                        <div className="p-2 border-b border-slate-800 bg-slate-800/50 text-xs font-bold text-slate-400 uppercase tracking-wider">
                            Execution Console
                        </div>
                        <div className="p-4 font-mono text-sm">
                            {output ? (
                                <div className="space-y-2">
                                    <div className="flex items-center gap-2">
                                        <span className="text-slate-400">Status:</span>
                                        <span className={`font-bold ${
                                            output.status === 'ACCEPTED' || output.status === 'EXECUTED_SUCCESSFULLY' ? 'text-emerald-400' 
                                            : output.status === 'PENDING' ? 'text-blue-400 animate-pulse'
                                            : 'text-red-400'
                                        }`}>
                                            {output.status}
                                        </span>
                                        {output.status === 'PENDING' && (
                                            <div className="w-4 h-4 border-2 border-blue-400 border-t-transparent rounded-full animate-spin"></div>
                                        )}
                                    </div>
                                    {output.executionTime > 0 && <div className="text-slate-400">Time: <span className="text-white">{output.executionTime}ms</span></div>}
                                    <div className="mt-4 p-3 rounded bg-slate-800 text-slate-300 whitespace-pre-wrap">
                                        {output.message || 'No output available.'}
                                    </div>
                                </div>
                            ) : (
                                <span className="text-slate-500">Run code to see output...</span>
                            )}
                        </div>
                    </div>
                </div>
            )}
            </div>

            {/* Countdown Overlay */}
            {countdown > 0 && matchStatus === 'WAITING' && (
                <div className="absolute inset-0 z-50 flex items-center justify-center bg-slate-900/90 backdrop-blur-sm">
                    <div className="text-9xl font-black text-transparent bg-clip-text bg-gradient-to-r from-indigo-500 to-purple-500 animate-ping">
                        {countdown}
                    </div>
                </div>
            )}

            {/* Results Modal */}
            {matchStatus === 'COMPLETED' && (
                <div className="absolute inset-0 z-50 flex items-center justify-center bg-slate-900/95 backdrop-blur-md">
                    <div className="bg-slate-800 border border-indigo-500/30 rounded-2xl p-10 max-w-lg w-full shadow-[0_0_50px_rgba(99,102,241,0.2)] text-center relative overflow-hidden">
                        <div className="absolute top-0 right-0 -mt-10 -mr-10 w-40 h-40 bg-indigo-500/20 rounded-full blur-3xl"></div>
                        <div className="absolute bottom-0 left-0 -mb-10 -ml-10 w-40 h-40 bg-purple-500/20 rounded-full blur-3xl"></div>
                        
                        <Trophy className="w-24 h-24 mx-auto text-yellow-400 mb-6 drop-shadow-[0_0_15px_rgba(250,204,21,0.5)]" />
                        
                        <h2 className="text-4xl font-black text-white mb-2">{winnerMsg.includes('draw') ? "It's a Draw!" : "Battle Ended!"}</h2>
                        <p className="text-xl text-indigo-300 font-bold mb-8">{winnerMsg}</p>

                        <div className="grid grid-cols-2 gap-4 mb-8">
                            <div className="bg-slate-900/50 rounded-xl p-4 border border-emerald-500/20">
                                <span className="text-xs text-slate-400 uppercase font-bold">Your Score</span>
                                <div className="text-2xl font-bold text-emerald-400">{myProgress.score}</div>
                            </div>
                            <div className="bg-slate-900/50 rounded-xl p-4 border border-rose-500/20">
                                <span className="text-xs text-slate-400 uppercase font-bold">Opponent</span>
                                <div className="text-2xl font-bold text-rose-400">{opponentProgress.score}</div>
                            </div>
                        </div>

                        <button 
                            onClick={() => navigate('/dashboard')}
                            className="w-full py-4 bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-500 hover:to-purple-500 text-white font-black text-lg rounded-xl shadow-lg hover:shadow-indigo-500/25 transition-all transform hover:-translate-y-0.5"
                        >
                            Return to Dashboard
                        </button>
                    </div>
                </div>
            )}
        </div>
    );
};

export default BattleArena;
