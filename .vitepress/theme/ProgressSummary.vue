<script setup lang="ts">
import { withBase } from 'vitepress'
import { data, STAGES, progress, judged, kst } from './progress'

const total = progress()
const stages = Object.entries(STAGES).map(([stage, name]) => {
  const lectureIds = new Set(data.lectures.filter((l) => l.stage === Number(stage)).map((l) => l.id))
  return { name, ...progress((p) => lectureIds.has(p.lecture)) }
})
const ids = Object.keys(data.judged).map(Number)
const passCount = ids.filter((id) => judged(id) === 'pass').length
const failCount = ids.length - passCount
</script>

<template>
  <div class="kf-summary">
    <div class="kf-head">
      <strong>기본 문제 진행률</strong>
      <span>{{ total.done }} / {{ total.total }}문제, {{ total.rate }}%</span>
    </div>
    <div class="kf-bar" role="progressbar" :aria-valuenow="total.rate" aria-valuemin="0" aria-valuemax="100" aria-label="기본 문제 진행률">
      <div :style="{ width: total.rate + '%' }" />
    </div>
    <table>
      <thead><tr><th>단계</th><th>완료</th><th>진행률</th></tr></thead>
      <tbody>
        <tr v-for="s in stages" :key="s.name">
          <td>{{ s.name }}</td>
          <td>{{ s.done }} / {{ s.total }}</td>
          <td><div class="kf-bar kf-small"><div :style="{ width: s.rate + '%' }" /></div></td>
        </tr>
      </tbody>
    </table>
    <p class="kf-meta">
      저장소 채점 통과 {{ passCount }}문제, 채점 실패 {{ failCount }}문제, BOJ 맞음 {{ data.accepted.length }}문제.
      기준 시각 {{ kst(data.builtAt) }}.
      <a :href="withBase('/problems')">문제 현황 보기</a>
    </p>
  </div>
</template>

<style scoped>
.kf-summary { margin: 24px 0; padding: 20px 24px; border: 1px solid var(--vp-c-divider); border-radius: 12px; background: var(--vp-c-bg-soft); }
.kf-head { display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 8px; }
.kf-bar { height: 10px; border-radius: 5px; background: var(--vp-c-divider); overflow: hidden; }
.kf-bar > div { height: 100%; background: var(--vp-c-brand-1); }
.kf-small { height: 8px; min-width: 120px; }
table { margin: 16px 0 8px; display: table; width: 100%; }
.kf-meta { font-size: 14px; color: var(--vp-c-text-2); margin: 0; }
</style>
