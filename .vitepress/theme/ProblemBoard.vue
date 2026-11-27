<script setup lang="ts">
import { computed, ref } from 'vue'
import { data, STAGES, progress, judged, isAccepted, isDone } from './progress'

const REPO = 'https://github.com/taehun2123/Kotlin_foundation/blob/main/'
const groups = ref<string[]>(['필수', '권장'])
const todoOnly = ref(false)

const board = computed(() =>
  Object.entries(STAGES).map(([stage, name]) => ({
    stage,
    name,
    lectures: data.lectures
      .filter((l) => l.stage === Number(stage))
      .map((l) => ({
        ...l,
        ...progress((p) => p.lecture === l.id),
        problems: data.problems.filter(
          (p) => p.lecture === l.id && groups.value.includes(p.group) && !(todoOnly.value && isDone(p.id)),
        ),
      }))
      .filter((l) => l.problems.length > 0),
  })),
)
</script>

<template>
  <div class="kf-board">
    <div class="kf-tools">
      <label v-for="g in ['필수', '권장', '응용']" :key="g"><input v-model="groups" type="checkbox" :value="g" /> {{ g }}</label>
      <label><input v-model="todoOnly" type="checkbox" /> 미완료만</label>
    </div>
    <!-- 아이콘: Lucide circle-check, circle-x, circle, square-check (ISC License) -->
    <p class="kf-legend">
      <span class="pass"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="10" /><path d="m9 12 2 2 4-4" /></svg> 저장소 채점 통과</span>
      <span class="fail"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="10" /><path d="m15 9-6 6" /><path d="m9 9 6 6" /></svg> 채점 실패</span>
      <span class="boj"><svg viewBox="0 0 24 24" aria-hidden="true"><rect width="18" height="18" x="3" y="3" rx="2" /><path d="m9 12 2 2 4-4" /></svg> BOJ 맞음 (accepted.txt)</span>
    </p>

    <section v-for="s in board" :key="s.stage">
      <h2 :id="`stage-${s.stage}`">{{ s.name }}</h2>
      <p v-if="s.lectures.length === 0" class="kf-empty">조건에 맞는 문제 없음</p>
      <div v-for="l in s.lectures" :key="l.id" class="kf-lecture">
        <div class="kf-lecture-head">
          <a :href="l.url" target="_blank" rel="noopener"><code>{{ l.id }}</code> {{ l.title }}</a>
          <span v-if="l.total" class="kf-count">{{ l.done }} / {{ l.total }}</span>
        </div>
        <div v-if="l.total" class="kf-bar"><div :style="{ width: l.rate + '%' }" /></div>
        <ul>
          <li v-for="p in l.problems" :key="p.id" :class="{ done: isDone(p.id) }">
            <span class="kf-icons">
              <svg v-if="judged(p.id) === 'pass'" class="pass" viewBox="0 0 24 24" role="img" aria-label="저장소 채점 통과"><circle cx="12" cy="12" r="10" /><path d="m9 12 2 2 4-4" /></svg>
              <svg v-else-if="judged(p.id) === 'fail'" class="fail" viewBox="0 0 24 24" role="img" aria-label="채점 실패"><circle cx="12" cy="12" r="10" /><path d="m15 9-6 6" /><path d="m9 9 6 6" /></svg>
              <svg v-else class="none" viewBox="0 0 24 24" role="img" aria-label="채점 기록 없음"><circle cx="12" cy="12" r="10" /></svg>
              <svg v-if="isAccepted(p.id)" class="boj" viewBox="0 0 24 24" role="img" aria-label="BOJ 맞음"><rect width="18" height="18" x="3" y="3" rx="2" /><path d="m9 12 2 2 4-4" /></svg>
            </span>
            <a :href="`https://www.acmicpc.net/problem/${p.id}`" target="_blank" rel="noopener" class="kf-id">{{ p.id }}</a>
            <span class="kf-title">{{ p.title }}</span>
            <span :class="['kf-tag', `g-${p.group}`]">{{ p.group }}{{ p.star ? ' 추천' : '' }}</span>
            <a v-if="data.solutions[p.id]" :href="REPO + data.solutions[p.id]" target="_blank" rel="noopener" class="kf-sol">풀이</a>
          </li>
        </ul>
      </div>
    </section>
  </div>
</template>

<style scoped>
.kf-tools { display: flex; flex-wrap: wrap; gap: 16px; padding: 12px 16px; border: 1px solid var(--vp-c-divider); border-radius: 10px; background: var(--vp-c-bg-soft); }
.kf-tools label { display: inline-flex; align-items: center; gap: 6px; cursor: pointer; }
.kf-legend { display: flex; flex-wrap: wrap; gap: 16px; font-size: 14px; color: var(--vp-c-text-2); }
.kf-legend span { display: inline-flex; align-items: center; gap: 4px; }
svg { width: 18px; height: 18px; fill: none; stroke: currentColor; stroke-width: 2; stroke-linecap: round; stroke-linejoin: round; flex: none; }
.pass { color: var(--kf-pass); }
.fail { color: var(--kf-fail); }
.boj { color: var(--kf-boj); }
.none { color: var(--vp-c-divider); }
.kf-lecture { margin: 16px 0 24px; }
.kf-lecture-head { display: flex; justify-content: space-between; align-items: baseline; font-weight: 600; }
.kf-count { font-size: 14px; color: var(--vp-c-text-2); }
.kf-bar { height: 6px; margin: 6px 0 8px; border-radius: 3px; background: var(--vp-c-divider); overflow: hidden; }
.kf-bar > div { height: 100%; background: var(--vp-c-brand-1); }
ul { list-style: none; padding: 0 !important; margin: 0 !important; }
li { display: flex; align-items: center; gap: 10px; padding: 4px 0 !important; margin: 0 !important; border-bottom: 1px solid var(--vp-c-divider); font-size: 14px; }
li.done .kf-title { color: var(--vp-c-text-2); }
.kf-icons { display: inline-flex; gap: 2px; width: 40px; }
.kf-id { font-family: var(--vp-font-family-mono); min-width: 48px; }
.kf-title { flex: 1; }
.kf-tag { font-size: 12px; padding: 0 8px; border-radius: 10px; line-height: 20px; }
.g-필수 { background: var(--vp-c-brand-soft); color: var(--vp-c-brand-1); }
.g-권장 { background: var(--vp-c-default-soft); color: var(--vp-c-text-2); }
.g-응용 { background: var(--vp-c-warning-soft); color: var(--vp-c-warning-1); }
.kf-sol { font-size: 13px; }
.kf-empty { color: var(--vp-c-text-2); }
</style>
