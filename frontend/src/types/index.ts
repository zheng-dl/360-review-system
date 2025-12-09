export interface User {
  id: string
  username: string
  email: string
  role: 'ADMIN' | 'REVIEWEE'
}

export interface LoginRequest {
  username: string
  password: string
}

export interface AuthResponse {
  token: string
  username: string
  role: string
  expiresIn: number
}

export interface ReviewCycle {
  id: string
  name: string
  description: string
  startDate: string
  endDate: string
  status: 'DRAFT' | 'ACTIVE' | 'CLOSED'
  createdAt: string
  defaultQuestionnaireId?: string
  defaultQuestionnaireName?: string
}

export interface Questionnaire {
  id: string
  name: string
  description: string
  questions: Question[]
}

export interface Question {
  id: string
  text: string
  type: 'RATING' | 'TEXT' | 'MULTIPLE_CHOICE'
  dimension: string
  minScore?: number
  maxScore?: number
  required: boolean
  orderNum: number
  options?: string[]
}

export interface ReviewToken {
  id: string
  token: string
  relationshipType: 'SUPERVISOR' | 'PEER' | 'SUBORDINATE' | 'SELF'
  isUsed: boolean
  expiresAt: string
  reviewerEmail?: string
  emailSent: boolean
}

export interface AnswerRequest {
  questionId: string
  textValue?: string
  scoreValue?: number
  multipleChoiceValues?: string[]
}

export interface ReviewSubmissionRequest {
  answers: AnswerRequest[]
}

export interface DashboardData {
  cycleId: string
  cycleName: string
  totalReviewees: number
  completedReviews: number
  totalReviews: number
  completionRate: number
  revieweeStatuses: RevieweeStatus[]

  // 新增评分统计
  averageScore?: number
  maxScore?: number
  minScore?: number
  totalReviewers?: number

  // 关系类型统计
  relationshipStats?: RelationshipTypeStats[]

  // 维度统计
  dimensionStats?: DimensionStats[]
}

export interface RevieweeStatus {
  revieweeId: string
  revieweeName: string
  totalReviewers: number
  completedReviewers: number
  completionRate: number
  averageScore?: number
  rank?: number
}

export interface RelationshipTypeStats {
  relationshipType: string
  relationshipTypeName: string
  count: number
  averageScore?: number
}

export interface DimensionStats {
  dimension: string
  averageScore: number
  count: number
}

export interface AggregatedResults {
  revieweeId: string
  revieweeName: string
  cycleId: string
  cycleName: string
  byRelationship: Record<string, RelationshipData>
  overallScores: DimensionScore[]
}

export interface RelationshipData {
  relationshipType: string
  count: number
  dimensionScores: DimensionScore[]
  textFeedback: string[]
  shouldHide: boolean
}

export interface DimensionScore {
  dimension: string
  averageScore: number
  count: number
  distribution: Record<number, number>
}
