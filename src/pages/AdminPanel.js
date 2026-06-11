import React, { useState, useContext } from 'react';
import { AuthContext } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import { Plus, X, Save } from 'lucide-react';

const AdminPanel = () => {
    const { user } = useContext(AuthContext);
    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        title: '',
        description: '',
        topic: 'DSA',
        difficulty: 'EASY',
        language: '',
        tags: '',
        inputFormat: '',
        sampleInput: '',
        sampleOutput: '',
        expectedOutput: '',
    });
    const [testCases, setTestCases] = useState([]);
    const [message, setMessage] = useState('');

    if (user?.role !== 'ROLE_ADMIN') {
        return (
            <div className="flex justify-center items-center h-screen bg-slate-900 text-white">
                <div className="text-center">
                    <h1 className="text-4xl font-bold text-red-500 mb-4">Access Denied</h1>
                    <p>You do not have permission to view this page.</p>
                    <button onClick={() => navigate('/dashboard')} className="mt-6 px-4 py-2 bg-indigo-600 rounded text-white hover:bg-indigo-500">Go Back</button>
                </div>
            </div>
        );
    }

    const handleChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };

    const handleAddTestCase = () => {
        setTestCases([...testCases, { input: '', expectedOutput: '' }]);
    };

    const handleTestCaseChange = (index, field, value) => {
        const newTestCases = [...testCases];
        newTestCases[index][field] = value;
        setTestCases(newTestCases);
    };

    const handleRemoveTestCase = (index) => {
        const newTestCases = testCases.filter((_, i) => i !== index);
        setTestCases(newTestCases);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setMessage('');
        try {
            const payload = {
                ...formData,
                tags: formData.tags ? formData.tags.split(',').map(t => t.trim()) : [],
                language: formData.language || null,
                testCases: testCases.filter(tc => tc.input && tc.expectedOutput)
            };
            
            await api.post('/problem/create', payload);
            setMessage('Problem added successfully!');
            setFormData({
                title: '', description: '', topic: 'DSA', difficulty: 'EASY', language: '', tags: '', inputFormat: '', sampleInput: '', sampleOutput: '', expectedOutput: ''
            });
            setTestCases([]);
        } catch (error) {
            setMessage(error.response?.data || 'Failed to add problem.');
        }
    };

    return (
        <div className="min-h-[calc(100vh-4rem)] bg-slate-900 text-slate-100 p-8">
            <div className="max-w-4xl mx-auto">
                <h1 className="text-3xl font-bold text-transparent bg-clip-text bg-gradient-to-r from-indigo-400 to-purple-400 mb-8">Admin Panel - Add Problem</h1>

                {message && (
                    <div className={`p-4 mb-6 rounded ${message.includes('successfully') ? 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30' : 'bg-rose-500/20 text-rose-400 border border-rose-500/30'}`}>
                        {message}
                    </div>
                )}

                <form onSubmit={handleSubmit} className="space-y-6 bg-slate-800 p-8 rounded-2xl shadow-xl border border-slate-700">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div>
                            <label className="block text-sm font-medium text-slate-400 mb-2">Title</label>
                            <input required type="text" name="title" value={formData.title} onChange={handleChange} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-4 py-2 focus:ring-2 focus:ring-indigo-500 text-white" />
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-slate-400 mb-2">Topic (Battle Type)</label>
                            <select name="topic" value={formData.topic} onChange={handleChange} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-4 py-2 focus:ring-2 focus:ring-indigo-500 text-white">
                                <option value="DSA">DSA</option>
                                <option value="PROGRAMMING">Problem Solving</option>
                                <option value="SQL">SQL</option>
                            </select>
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-slate-400 mb-2">Difficulty</label>
                            <select name="difficulty" value={formData.difficulty} onChange={handleChange} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-4 py-2 focus:ring-2 focus:ring-indigo-500 text-white">
                                <option value="EASY">Easy</option>
                                <option value="MEDIUM">Medium</option>
                                <option value="HARD">Hard</option>
                            </select>
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-slate-400 mb-2">Language Constraint (Optional)</label>
                            <select name="language" value={formData.language} onChange={handleChange} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-4 py-2 focus:ring-2 focus:ring-indigo-500 text-white">
                                <option value="">Any (Or handled by Match)</option>
                                <option value="JAVA">Java</option>
                                <option value="PYTHON">Python</option>
                                <option value="SQL">SQL</option>
                            </select>
                        </div>
                        <div className="md:col-span-2">
                            <label className="block text-sm font-medium text-slate-400 mb-2">Tags (Comma separated)</label>
                            <input type="text" name="tags" value={formData.tags} onChange={handleChange} placeholder="e.g. arrays, sorting, greedy" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-4 py-2 focus:ring-2 focus:ring-indigo-500 text-white" />
                        </div>
                        <div className="md:col-span-2">
                            <label className="block text-sm font-medium text-slate-400 mb-2">Description</label>
                            <textarea required name="description" value={formData.description} onChange={handleChange} rows="5" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-4 py-2 focus:ring-2 focus:ring-indigo-500 text-white"></textarea>
                        </div>
                        <div className="md:col-span-2">
                            <label className="block text-sm font-medium text-slate-400 mb-2">Input Format</label>
                            <textarea name="inputFormat" value={formData.inputFormat} onChange={handleChange} rows="2" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-4 py-2 focus:ring-2 focus:ring-indigo-500 text-white"></textarea>
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-slate-400 mb-2">Sample Input</label>
                            <textarea required name="sampleInput" value={formData.sampleInput} onChange={handleChange} rows="3" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-4 py-2 focus:ring-2 focus:ring-indigo-500 text-white font-mono"></textarea>
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-slate-400 mb-2">Sample Output</label>
                            <textarea required name="sampleOutput" value={formData.sampleOutput} onChange={handleChange} rows="3" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-4 py-2 focus:ring-2 focus:ring-indigo-500 text-white font-mono"></textarea>
                        </div>
                    </div>

                    <div className="pt-6 border-t border-slate-700">
                        <div className="flex justify-between items-center mb-4">
                            <h3 className="text-xl font-bold text-white">Hidden Test Cases</h3>
                            <button type="button" onClick={handleAddTestCase} className="flex items-center gap-2 px-3 py-1.5 bg-indigo-500/20 text-indigo-400 rounded-lg hover:bg-indigo-500/30 transition-colors">
                                <Plus className="w-4 h-4" /> Add Test Case
                            </button>
                        </div>
                        
                        <div className="space-y-4">
                            {testCases.map((tc, idx) => (
                                <div key={idx} className="flex gap-4 items-start bg-slate-900 p-4 rounded-lg border border-slate-700 relative group">
                                    <div className="flex-1">
                                        <label className="block text-xs font-medium text-slate-500 mb-1">Input</label>
                                        <textarea value={tc.input} onChange={(e) => handleTestCaseChange(idx, 'input', e.target.value)} rows="2" className="w-full bg-slate-800 border border-slate-700 rounded md px-3 py-2 focus:ring-1 focus:ring-indigo-500 text-sm font-mono"></textarea>
                                    </div>
                                    <div className="flex-1">
                                        <label className="block text-xs font-medium text-slate-500 mb-1">Expected Output</label>
                                        <textarea value={tc.expectedOutput} onChange={(e) => handleTestCaseChange(idx, 'expectedOutput', e.target.value)} rows="2" className="w-full bg-slate-800 border border-slate-700 rounded md px-3 py-2 focus:ring-1 focus:ring-indigo-500 text-sm font-mono"></textarea>
                                    </div>
                                    <button type="button" onClick={() => handleRemoveTestCase(idx)} className="absolute -top-2 -right-2 bg-rose-500 text-white p-1 rounded-full opacity-0 group-hover:opacity-100 transition-opacity">
                                        <X className="w-3 h-3" />
                                    </button>
                                </div>
                            ))}
                        </div>
                    </div>

                    <div className="pt-6 border-t border-slate-700 flex justify-end">
                        <button type="submit" className="flex items-center gap-2 px-6 py-3 bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg font-bold transition-all shadow-lg shadow-indigo-500/30">
                            <Save className="w-5 h-5" /> Save Problem
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default AdminPanel;
