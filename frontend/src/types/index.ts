export interface Exam {
    id: number;
    title: string;
    description: string;
    durationMinutes: number;
    totalMarks: number;
}

export interface ApiResponse<T> {
    status: 'SUCCESS' | 'ERROR';
    message: string;
    data: T;
}