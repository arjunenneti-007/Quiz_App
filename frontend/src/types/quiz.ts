export type QuizStatus = 'DRAFT' | 'PUBLISHED' | 'CLOSED' | 'ARCHIVED';
export type QuestionType =
  | 'MCQ'
  | 'MULTI_SELECT'
  | 'SINGLE_CHOICE'
  | 'MULTIPLE_CHOICE'
  | 'TRUE_FALSE'
  | 'SHORT_ANSWER'
  | 'LONG_ANSWER'
  | 'FILL_IN_THE_BLANK'
  | 'MATCH_THE_FOLLOWING'
  | 'NUMERICAL_ANSWER'
  | 'IMAGE_BASED';
export type DifficultyLevel = 'EASY' | 'MEDIUM' | 'HARD';
export type EvaluationStatus = 'FINAL' | 'PENDING_MANUAL' | 'PARTIAL';
export type ResultReleasePolicy = 'IMMEDIATE' | 'AFTER_CLOSE' | 'MANUAL';
export type AttemptStatus = 'IN_PROGRESS' | 'SUBMITTED' | 'AUTO_SUBMITTED';

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface QuestionOption {
  id: number;
  optionText: string;
  displayOrder: number;
  isCorrect: boolean | null;
}

export interface Question {
  id: number;
  questionText: string;
  questionType: QuestionType;
  marks: number;
  explanation: string | null;
  displayOrder: number;
  difficulty?: DifficultyLevel;
  negativeMarks?: number;
  requiredQuestion?: boolean;
  imageUrl?: string | null;
  imageAlt?: string | null;
  partialMarking?: boolean;
  autoEvaluate?: boolean;
  caseSensitive?: boolean;
  maxWords?: number | null;
  numericalAnswer?: number | null;
  numericalTolerance?: number | null;
  numericalUnit?: string | null;
  questionConfigJson?: string | null;
  options: QuestionOption[];
}

export interface QuizSummary {
  id: number;
  title: string;
  description: string | null;
  subject: string | null;
  facultyId: number;
  facultyName: string;
  durationMinutes: number;
  totalMarks: number;
  passingMarks: number;
  questionCount: number;
  startAt: string | null;
  endAt: string | null;
  maxAttempts: number;
  negativeMarking: boolean;
  negativeMarkPerWrong: number;
  resultsReleased: boolean;
  audienceDomain: string | null;
  leaderboardEnabled?: boolean;
  leaderboardAnonymous?: boolean;
  certificateEnabled?: boolean;
  certificateMinPercentage?: number;
  status: QuizStatus;
  resultReleasePolicy: ResultReleasePolicy;
  attemptCount: number;
  myAttemptsUsed: number;
  availabilityStatus: string;
  createdAt: string;
}

export interface QuizDetail {
  id: number;
  title: string;
  description: string | null;
  instructions: string | null;
  subject: string | null;
  facultyId: number;
  facultyName: string;
  durationMinutes: number;
  totalMarks: number;
  passingMarks: number;
  startAt: string | null;
  endAt: string | null;
  maxAttempts: number;
  negativeMarking: boolean;
  negativeMarkPerWrong: number;
  shuffleQuestions: boolean;
  shuffleOptions: boolean;
  resultsReleased: boolean;
  audienceDomain: string | null;
  leaderboardEnabled?: boolean;
  leaderboardAnonymous?: boolean;
  certificateEnabled?: boolean;
  certificateMinPercentage?: number;
  resultReleasePolicy: ResultReleasePolicy;
  status: QuizStatus;
  myAttemptsUsed: number;
  availabilityStatus: string;
  eligibleToAttempt: boolean;
  questions: Question[];
  createdAt: string;
}

export interface SavedAnswer {
  questionId: number;
  selectedOptionId: number | null;
  markedForReview: boolean;
  selectedOptionIdsJson?: string | null;
  textAnswer?: string | null;
  structuredAnswerJson?: string | null;
  manualMarksAwarded?: number | null;
  facultyFeedback?: string | null;
  answeredAt: string | null;
}

export interface Attempt {
  id: number;
  quizId: number;
  quizTitle: string;
  studentId: number;
  studentName: string;
  studentEmail: string;
  attemptNumber: number;
  startedAt: string;
  expiresAt: string;
  submittedAt: string | null;
  status: AttemptStatus;
  timeTakenSeconds: number;
  remainingSeconds: number;
  questions: Question[];
  savedAnswers: SavedAnswer[];
}

export interface AttemptSummary {
  id: number;
  quizId: number;
  quizTitle: string;
  subject: string | null;
  studentId: number;
  studentName: string;
  studentEmail: string;
  attemptNumber: number;
  startedAt: string;
  submittedAt: string | null;
  status: AttemptStatus;
  timeTakenSeconds: number;
  resultReleased: boolean;
  obtainedMarks: number | null;
  totalMarks: number | null;
  percentage: number | null;
  passed: boolean | null;
}

export interface Result {
  id: number;
  attemptId: number;
  quizId: number;
  quizTitle: string;
  studentId: number;
  studentName: string;
  studentEmail: string;
  obtainedMarks: number | null;
  autoMarks?: number | null;
  manualMarks?: number | null;
  totalMarks: number;
  percentage: number | null;
  passed: boolean;
  correctCount: number;
  incorrectCount: number;
  unansweredCount: number;
  timeTakenSeconds: number;
  released: boolean;
  pendingManualGrading?: boolean;
  evaluationStatus?: EvaluationStatus;
  calculatedAt: string;
}

export interface PendingGradingItem {
  attemptAnswerId: number;
  attemptId: number;
  quizId: number;
  quizTitle: string;
  studentId: number;
  studentName: string;
  studentEmail: string;
  questionId: number;
  questionText: string;
  questionType: QuestionType;
  maxMarks: number;
  textAnswer: string | null;
  manualMarksAwarded: number | null;
  facultyFeedback: string | null;
  submittedAt: string | null;
}

export interface LeaderboardEntry {
  rank: number;
  studentId: number;
  displayName: string;
  obtainedMarks: number;
  totalMarks: number;
  percentage: number;
  timeTakenSeconds: number;
}

export interface Achievement {
  id: number;
  code: string;
  title: string;
  description: string;
  earnedAt: string;
}

export interface Certificate {
  id: number;
  certificateUid: string;
  studentId: number;
  studentName: string;
  quizId: number;
  quizTitle: string;
  institutionName: string;
  percentage: number;
  issuedAt: string;
  revoked: boolean;
  revocationReason: string | null;
}

export interface PublicCertificateVerify {
  certificateUid: string;
  valid: boolean;
  studentName: string;
  quizTitle: string;
  institutionName: string;
  percentage: number;
  issuedAt: string;
  revoked: boolean;
  revocationReason: string | null;
}

export interface StudentDashboard {
  totalAvailableQuizzes: number;
  upcomingQuizzesCount: number;
  totalAttempts: number;
  completedAttempts: number;
  averagePercentage: number;
  upcomingQuizzes: QuizSummary[];
  recentActivity: AttemptSummary[];
  recentResults: Result[];
}

export interface StudentAnalytics {
  completedQuizzesCount: number;
  averagePercentage: number;
  highestPercentage: number;
  lowestPercentage: number;
  scoreTrend: { quizTitle: string; percentage: number; date: string }[];
  quizPerformance: {
    quizId: number;
    quizTitle: string;
    obtainedMarks: number;
    totalMarks: number;
    percentage: number;
    passed: boolean;
  }[];
}

export interface FacultyDashboard {
  totalQuizzes: number;
  publishedQuizzes: number;
  draftQuizzes: number;
  closedOrArchivedQuizzes: number;
  activeQuizzesNow: number;
  totalStudentAttempts: number;
  averageStudentPercentage: number;
  recentQuizzes: QuizSummary[];
  recentAttempts: AttemptSummary[];
}

export interface FacultyQuizMonitoring {
  quizId: number;
  quizTitle: string;
  subject: string | null;
  status: QuizStatus;
  startAt: string | null;
  endAt: string | null;
  totalStarted: number;
  inProgressCount: number;
  submittedCount: number;
  autoSubmittedCount: number;
}

export interface FacultyAnalytics {
  totalQuizzes: number;
  totalCompletedAttempts: number;
  overallAveragePercentage: number;
  passPercentage: number;
  failPercentage: number;
  quizBreakdown: {
    quizId: number;
    quizTitle: string;
    attemptCount: number;
    completedCount: number;
    averagePercentage: number;
    highestPercentage: number;
    lowestPercentage: number;
    passPercentage: number;
  }[];
  frequentlyMissedQuestions: {
    questionId: number;
    quizId: number;
    quizTitle: string;
    questionText: string;
    totalAnswered: number;
    incorrectCount: number;
    missRatePercentage: number;
  }[];
}

export interface QuestionBankItem {
  id: number;
  subject: string | null;
  questionText: string;
  questionType: QuestionType;
  marks: number;
  explanation: string | null;
  options: QuestionOption[];
  createdAt: string;
}
