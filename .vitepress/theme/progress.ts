import { data, type Problem } from '../data/problems.data'

export { data }
export const STAGES: Record<number, string> = { 1: '1단계 Kotlin 기초', 2: '2단계 알고리즘 I', 3: '3단계 알고리즘 II', 4: '4단계 알고리즘 III' }

const accepted = new Set(data.accepted)
export const judged = (id: number) => data.judged[id]
export const isAccepted = (id: number) => accepted.has(id)
// 완료 기준: 저장소 채점 통과 또는 BOJ 맞음
export const isDone = (id: number) => judged(id) === 'pass' || accepted.has(id)

// 진행률 대상은 기본 문제(필수, 권장)이고 여러 강의에 있는 번호는 1회만 집계
export function progress(filter: (p: Problem) => boolean = () => true) {
  const ids = new Set(data.problems.filter((p) => p.group !== '응용' && filter(p)).map((p) => p.id))
  const done = [...ids].filter(isDone).length
  return { done, total: ids.size, rate: ids.size ? Math.round((done / ids.size) * 1000) / 10 : 0 }
}

// SSR과 브라우저 결과를 같게 하려고 toLocaleString 대신 UTC+9 직접 계산
export function kst(iso: string) {
  const d = new Date(Date.parse(iso) + 9 * 3600 * 1000).toISOString()
  return `${d.slice(0, 10)} ${d.slice(11, 16)} (KST)`
}
