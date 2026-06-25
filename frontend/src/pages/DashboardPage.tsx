import { useEffect, useState } from 'react';
import { api } from '../services/api';
import type { ApiResponse, Exam } from '../types';

export default function DashboardPage() {
    const [exams, setExams] = useState<Exam[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        api.get<ApiResponse<Exam[]>>('/exams')
            .then(res => setExams(res.data.data))
            .catch(err => console.error(err))
            .finally(() => setLoading(false));
    }, []);

    return (
        <div className="max-w-7xl mx-auto py-10 px-6">
            <h1 className="text-3xl font-bold text-slate-800 mb-8">Available Assessments</h1>

            {loading ? (
                <div className="flex gap-4 animate-pulse">
                    <div className="h-40 w-80 bg-slate-200 rounded-xl"></div>
                    <div className="h-40 w-80 bg-slate-200 rounded-xl"></div>
                </div>
            ) : (
                <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                    {exams.map(exam => (
                        <div key={exam.id} className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm hover:shadow-md transition-shadow flex flex-col justify-between">
                            <div>
                                <h3 className="font-bold text-lg text-slate-900 mb-2">{exam.title}</h3>
                                <p className="text-slate-600 text-sm mb-4">{exam.description}</p>
                            </div>
                            <div className="flex justify-between items-center pt-4 border-t border-slate-100">
                                <span className="text-xs font-semibold text-indigo-600 bg-indigo-50 px-2.5 py-1 rounded-full">{exam.durationMinutes} mins</span>
                                <button className="bg-slate-900 text-white text-sm px-4 py-2 rounded-lg hover:bg-indigo-600 transition-colors">Start Exam</button>
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
}