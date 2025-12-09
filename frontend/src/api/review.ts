import axios from './axios'
import type {
  User,
  ReviewCycle,
  Questionnaire,
  ReviewToken,
  ReviewSubmissionRequest,
  DashboardData,
  AggregatedResults
} from '../types'

export const reviewApi = {
  // 用户管理
  getUsers() {
    return axios.get<any, User[]>('/admin/users')
  },

  getUsersByRole(role: string) {
    return axios.get<any, User[]>(`/admin/users/role/${role}`)
  },

  // 评估周期
  getCycles() {
    return axios.get<any, ReviewCycle[]>('/admin/cycles')
  },

  createCycle(data: Partial<ReviewCycle>) {
    return axios.post<any, ReviewCycle>('/admin/cycles', data)
  },

  updateCycle(id: string, data: Partial<ReviewCycle>) {
    return axios.put<any, ReviewCycle>(`/admin/cycles/${id}`, data)
  },

  deleteCycle(id: string) {
    return axios.delete(`/admin/cycles/${id}`)
  },

  activateCycle(id: string) {
    return axios.post(`/admin/cycles/${id}/activate`)
  },

  closeCycle(id: string) {
    return axios.post(`/admin/cycles/${id}/close`)
  },

  // 问卷
  getQuestionnaires() {
    return axios.get<any, Questionnaire[]>('/admin/questionnaires')
  },

  getQuestionnaireById(id: string) {
    return axios.get<any, Questionnaire>(`/admin/questionnaires/${id}`)
  },

  createQuestionnaire(data: Partial<Questionnaire>) {
    return axios.post<any, Questionnaire>('/admin/questionnaires', data)
  },

  deleteQuestionnaire(id: string) {
    return axios.delete(`/admin/questionnaires/${id}`)
  },

  addQuestion(questionnaireId: string, data: any) {
    return axios.post(`/admin/questionnaires/${questionnaireId}/questions`, data)
  },

  updateQuestion(questionId: string, data: any) {
    return axios.put(`/admin/questionnaires/questions/${questionId}`, data)
  },

  deleteQuestion(questionId: string) {
    return axios.delete(`/admin/questionnaires/questions/${questionId}`)
  },

  // 评估关系
  addReviewer(revieweeId: string, cycleId: string, data: any) {
    return axios.post(`/admin/reviewees/${revieweeId}/cycles/${cycleId}/reviewers`, data)
  },

  getReviewers(revieweeId: string, cycleId: string) {
    return axios.get<any, ReviewToken[]>(`/admin/reviewees/${revieweeId}/cycles/${cycleId}/reviewers`)
  },

  removeReviewer(tokenId: string) {
    return axios.delete(`/admin/reviewees/tokens/${tokenId}`)
  },

  // 仪表板
  getDashboard(cycleId: string) {
    return axios.get<any, DashboardData>(`/admin/dashboard/${cycleId}`)
  },

  // 匿名评估
  getReviewForm(token: string) {
    return axios.get<any, Questionnaire>(`/public/review/${token}`)
  },

  submitReview(token: string, data: ReviewSubmissionRequest) {
    return axios.post(`/public/review/${token}`, data)
  },

  validateToken(token: string) {
    return axios.get(`/public/review/${token}/validate`)
  },

  // 报告
  getRevieweeReport(cycleId: string) {
    return axios.get<any, AggregatedResults>(`/reviewee/reports/${cycleId}`)
  },

  getAdminReport(cycleId: string) {
    return axios.get<any, AggregatedResults[]>(`/admin/reports/${cycleId}`)
  },

  // 新增：获取周期内用户参与信息
  getUsersWithParticipation(cycleId: string) {
    return axios.get<any, any[]>(`/admin/reviewees/cycles/${cycleId}/users`)
  },

  // 新增：更新用户问卷配置
  updateParticipationQuestionnaire(participationId: string, questionnaireId: string | null) {
    return axios.put(`/admin/reviewees/participations/${participationId}/questionnaire`, { questionnaireId })
  },

  // 新增：发送邮件
  sendReviewerEmail(tokenId: string) {
    return axios.post(`/admin/reviewees/tokens/${tokenId}/send-email`)
  },

  // 新增：批量发送周期内所有未发送邮件
  sendAllPendingEmails(cycleId: string) {
    return axios.post<any, { total: number; success: number; failed: number }>(`/admin/reviewees/cycles/${cycleId}/send-all-emails`)
  }
}
