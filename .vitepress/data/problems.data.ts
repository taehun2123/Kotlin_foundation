import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

export interface Lecture { id: string; title: string; url: string; stage: number }
export interface Problem { id: number; title: string; lecture: string; group: '필수' | '권장' | '응용'; star?: boolean }
export interface Data {
  lectures: Lecture[]
  problems: Problem[]
  judged: Record<number, 'pass' | 'fail'> // 저장소 채점 결과
  accepted: number[] // accepted.txt의 BOJ 맞음 번호
  solutions: Record<number, string> // 풀이 파일 경로
  builtAt: string
}

declare const data: Data
export { data }

const root = fileURLToPath(new URL('../../', import.meta.url))
const read = (p: string) => fs.readFileSync(path.join(root, p), 'utf8')

// 채점 테스트 이름 "boj.p1000/1.in" 기준, 케이스가 하나라도 실패하면 문제 전체 실패
export function parseJudgeXml(xml: string, judged: Data['judged']) {
  const re = /<testcase name="boj\.p(\d+)\/[^"]*"[^>]*?(?:\/>|>([\s\S]*?)<\/testcase>)/g
  for (const m of xml.matchAll(re)) {
    const id = Number(m[1])
    const failed = /<(failure|error)\b/.test(m[2] ?? '')
    judged[id] = failed || judged[id] === 'fail' ? 'fail' : 'pass'
  }
}

export default {
  watch: ['./problems.json', '../../accepted.txt'],
  load(): Data {
    const { lectures, problems } = JSON.parse(read('.vitepress/data/problems.json'))
    const accepted = read('accepted.txt').split('\n')
      .map((line) => line.replace(/#.*/, '').trim()).filter(Boolean).map(Number).filter(Number.isInteger)
    const judged: Data['judged'] = {}
    const solutions: Data['solutions'] = {}
    for (const module of fs.readdirSync(root)) {
      const xml = path.join(root, module, 'build/test-results/test/TEST-JudgeTest.xml')
      if (fs.existsSync(xml)) parseJudgeXml(fs.readFileSync(xml, 'utf8'), judged)
      // Kotlin 풀이 boj/p<번호>/Main.kt (1단계), C++ 풀이 boj/p<번호>.cpp (2~4단계)
      const kt = path.join(root, module, 'src/main/kotlin/boj')
      if (fs.existsSync(kt)) {
        for (const pkg of fs.readdirSync(kt)) {
          const id = Number(pkg.replace(/^p/, ''))
          if (Number.isInteger(id) && fs.existsSync(path.join(kt, pkg, 'Main.kt'))) solutions[id] = `${module}/src/main/kotlin/boj/${pkg}/Main.kt`
        }
      }
      const cpp = path.join(root, module, 'src/main/cpp/boj')
      if (fs.existsSync(cpp)) {
        for (const file of fs.readdirSync(cpp)) {
          const id = Number(file.replace(/^p(\d+)\.cpp$/, '$1'))
          if (Number.isInteger(id)) solutions[id] = `${module}/src/main/cpp/boj/${file}`
        }
      }
    }
    return { lectures, problems, judged, accepted, solutions, builtAt: new Date().toISOString() }
  },
}
