import React, { useState } from 'react';
import { 
    BrainCircuit, 
    Swords, 
    Database, 
    HelpCircle, 
    Coffee, 
    Terminal, 
    Code, 
    Shuffle, 
    X,
    Sparkles,
    Flame,
    Zap,
    ArrowLeft
} from 'lucide-react';
import './BattleSelectModal.css';

const BATTLE_TYPES = [
    {
        id: 'DSA',
        title: 'DSA Battle',
        icon: BrainCircuit,
        description: 'Algorithms, data structures, and complexity challenges.',
        gradient: 'from-violet-600 via-indigo-600 to-blue-600',
        glow: 'shadow-indigo-500/30'
    },
    {
        id: 'PROBLEM_SOLVING',
        title: 'Problem Solving',
        icon: Swords,
        description: 'General logic, programming constructs, and puzzles.',
        gradient: 'from-emerald-600 via-teal-600 to-green-500',
        glow: 'shadow-teal-500/30'
    },
    {
        id: 'SQL',
        title: 'SQL Battle',
        icon: Database,
        description: 'Database queries, joins, filters, and operations.',
        gradient: 'from-amber-600 via-orange-600 to-yellow-500',
        glow: 'shadow-orange-500/30'
    },
    {
        id: 'JAVA',
        title: 'Java Battle',
        icon: Coffee,
        description: 'Java programming tasks and language features.',
        gradient: 'from-red-600 via-orange-500 to-amber-500',
        glow: 'shadow-red-500/30'
    },
    {
        id: 'PYTHON',
        title: 'Python Battle',
        icon: Terminal,
        description: 'Python scripts, standard library, and lists.',
        gradient: 'from-blue-500 via-cyan-500 to-teal-500',
        glow: 'shadow-blue-500/30'
    },
    {
        id: 'PYTHON',
        title: 'Python Battle',
        icon: Terminal,
        description: 'Python scripts, standard library, and lists.',
        gradient: 'from-blue-500 via-cyan-500 to-teal-500',
        glow: 'shadow-blue-500/30'
    },
    {
        id: 'MIXED',
        title: 'Mixed Battle',
        icon: Shuffle,
        description: 'Randomized problems spanning all categories.',
        gradient: 'from-indigo-600 via-purple-600 to-pink-600',
        glow: 'shadow-purple-500/30'
    }
];

const DIFFICULTIES = [
    {
        id: 'EASY',
        title: 'Easy',
        color: 'text-emerald-400 bg-emerald-500/10 border-emerald-500/30 hover:border-emerald-400/60 hover:bg-emerald-500/20',
        badgeColor: 'bg-emerald-500/20 text-emerald-300',
        glow: 'shadow-emerald-500/20',
        icon: Sparkles,
        description: 'Great for warming up and simple solutions.'
    },
    {
        id: 'MEDIUM',
        title: 'Medium',
        color: 'text-amber-400 bg-amber-500/10 border-amber-500/30 hover:border-amber-400/60 hover:bg-amber-500/20',
        badgeColor: 'bg-amber-500/20 text-amber-300',
        glow: 'shadow-amber-500/20',
        icon: Zap,
        description: 'Standard conceptual challenges.'
    },
    {
        id: 'HARD',
        title: 'Hard',
        color: 'text-rose-400 bg-rose-500/10 border-rose-500/30 hover:border-rose-400/60 hover:bg-rose-500/20',
        badgeColor: 'bg-rose-500/20 text-rose-300',
        glow: 'shadow-rose-500/20',
        icon: Flame,
        description: 'Complex optimizations and logic.'
    }
];

const BattleSelectModal = ({ isOpen, onClose, onStartMatch }) => {
    const [step, setStep] = useState(1);
    const [selectedType, setSelectedType] = useState(null);
    const [selectedDifficulty, setSelectedDifficulty] = useState(null);

    if (!isOpen) return null;

    const handleTypeSelect = (type) => {
        setSelectedType(type);
        setStep(2);
    };

    const handleDifficultySelect = (difficulty) => {
        setSelectedDifficulty(difficulty);
        if (selectedType === 'SQL') {
            onStartMatch(selectedType, difficulty, 'SQL');
            resetState();
        } else if (selectedType === 'JAVA') {
            onStartMatch(selectedType, difficulty, 'JAVA');
            resetState();
        } else if (selectedType === 'PYTHON') {
            onStartMatch(selectedType, difficulty, 'PYTHON');
            resetState();
        } else {
            setStep(3); // Language selection for DSA, PS, Mixed
        }
    };

    const handleLanguageSelect = (language) => {
        onStartMatch(selectedType, selectedDifficulty, language);
        resetState();
    };

    const resetState = () => {
        setStep(1);
        setSelectedType(null);
        setSelectedDifficulty(null);
    };

    const handleBack = () => {
        if (step === 2) setStep(1);
        if (step === 3) setStep(2);
    };

    return (
        <div className="battle-modal-overlay">
            <div className="battle-modal-container bg-slate-900 border border-slate-800 shadow-2xl relative overflow-hidden">
                <div className="absolute top-0 right-0 -mt-10 -mr-10 w-48 h-48 bg-indigo-500/10 rounded-full blur-3xl"></div>
                <div className="absolute bottom-0 left-0 -mb-10 -ml-10 w-48 h-48 bg-purple-500/10 rounded-full blur-3xl"></div>
                
                {/* Header */}
                <div className="flex justify-between items-center p-6 border-b border-slate-800">
                    <div className="flex items-center gap-3">
                        {step > 1 && (
                            <button onClick={handleBack} className="p-2 hover:bg-slate-800 text-slate-400 hover:text-white rounded-lg transition-colors">
                                <ArrowLeft className="h-5 w-5" />
                            </button>
                        )}
                        <h2 className="text-2xl font-extrabold text-transparent bg-clip-text bg-gradient-to-r from-indigo-400 to-purple-400">
                            {step === 1 ? 'Configure Battle' : step === 2 ? 'Choose Difficulty' : 'Choose Language'}
                        </h2>
                    </div>
                    <button onClick={onClose} className="p-2 hover:bg-slate-800 text-slate-400 hover:text-white rounded-lg transition-colors">
                        <X className="h-5 w-5" />
                    </button>
                </div>

                {/* Content */}
                <div className="p-6 overflow-y-auto max-h-[75vh]">
                    {step === 1 ? (
                        <div>
                            <p className="text-slate-400 mb-6 text-sm">Select the type of coding battle you want to start. You will be matched with an opponent for this topic.</p>
                            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                                {BATTLE_TYPES.map((type) => {
                                    const Icon = type.icon;
                                    return (
                                        <button
                                            key={type.id}
                                            onClick={() => handleTypeSelect(type.id)}
                                            className="group relative text-left p-5 rounded-2xl border border-slate-800 bg-slate-800/40 hover:bg-slate-800 hover:border-slate-700/80 transition-all duration-300 hover:shadow-xl hover:shadow-indigo-500/5"
                                        >
                                            <div className={`absolute inset-0 rounded-2xl bg-gradient-to-br ${type.gradient} opacity-0 group-hover:opacity-5 transition-opacity duration-300`}></div>
                                            
                                            <div className="flex items-center gap-4 mb-3">
                                                <div className={`p-3 rounded-xl bg-gradient-to-br ${type.gradient} shadow-lg ${type.glow}`}>
                                                    <Icon className="h-6 w-6 text-white" />
                                                </div>
                                                <span className="font-extrabold text-white text-lg">{type.title}</span>
                                            </div>
                                            <p className="text-slate-400 text-xs leading-relaxed">{type.description}</p>
                                        </button>
                                    );
                                })}
                            </div>
                        </div>
                    ) : step === 2 ? (
                        <div>
                            <div className="flex items-center gap-2 mb-6">
                                <span className="text-sm text-slate-400">Selected Type:</span>
                                <span className="text-xs px-2.5 py-1 rounded-full font-bold bg-indigo-500/20 text-indigo-300 uppercase">
                                    {selectedType?.replace('_', ' ')}
                                </span>
                            </div>
                            
                            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                                {DIFFICULTIES.map((diff) => {
                                    const Icon = diff.icon;
                                    return (
                                        <button
                                            key={diff.id}
                                            onClick={() => handleDifficultySelect(diff.id)}
                                            className={`group relative text-center p-6 rounded-2xl border bg-slate-800/40 transition-all duration-300 hover:shadow-2xl ${diff.color} ${diff.glow}`}
                                        >
                                            <div className="flex justify-center mb-4">
                                                <div className="p-4 rounded-full bg-slate-900 border border-slate-800 group-hover:scale-110 transition-transform duration-300">
                                                    <Icon className="h-8 w-8" />
                                                </div>
                                            </div>
                                            
                                            <h3 className="font-extrabold text-xl text-white mb-2">{diff.title}</h3>
                                            <p className="text-slate-400 text-xs mb-4">{diff.description}</p>
                                            
                                            <span className={`inline-block text-xs px-3 py-1 rounded-full font-semibold ${diff.badgeColor}`}>
                                                Select {diff.title}
                                            </span>
                                        </button>
                                    );
                                })}
                            </div>
                        </div>
                    ) : (
                        <div>
                            <div className="flex items-center gap-2 mb-6">
                                <span className="text-sm text-slate-400">Selected:</span>
                                <span className="text-xs px-2.5 py-1 rounded-full font-bold bg-indigo-500/20 text-indigo-300 uppercase">
                                    {selectedType?.replace('_', ' ')}
                                </span>
                                <span className="text-xs px-2.5 py-1 rounded-full font-bold bg-amber-500/20 text-amber-300 uppercase">
                                    {selectedDifficulty}
                                </span>
                            </div>
                            <div className="grid grid-cols-1 sm:grid-cols-2 gap-6">
                                <button
                                    onClick={() => handleLanguageSelect('JAVA')}
                                    className="group relative text-center p-6 rounded-2xl border bg-slate-800/40 transition-all duration-300 hover:shadow-2xl text-red-400 border-red-500/30 hover:border-red-400/60 shadow-red-500/20"
                                >
                                    <Coffee className="h-10 w-10 mx-auto mb-4" />
                                    <h3 className="font-extrabold text-xl text-white mb-2">Java</h3>
                                </button>
                                <button
                                    onClick={() => handleLanguageSelect('PYTHON')}
                                    className="group relative text-center p-6 rounded-2xl border bg-slate-800/40 transition-all duration-300 hover:shadow-2xl text-blue-400 border-blue-500/30 hover:border-blue-400/60 shadow-blue-500/20"
                                >
                                    <Terminal className="h-10 w-10 mx-auto mb-4" />
                                    <h3 className="font-extrabold text-xl text-white mb-2">Python</h3>
                                </button>
                            </div>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
};

export default BattleSelectModal;
