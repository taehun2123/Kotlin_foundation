import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'
import { defineConfig, type DefaultTheme } from 'vitepress'

const REPO = 'https://github.com/taehun2123/Kotlin_foundation'
const root = fileURLToPath(new URL('..', import.meta.url))

// GitHub와 같은 앵커 규칙: 문서의 #4-완료-조건 링크를 GitHub와 사이트에서 함께 사용
const slugify = (s: string) =>
  s.trim().toLowerCase().replace(/[^\p{L}\p{N}_\s-]/gu, '').replace(/\s/g, '-')

const title = (file: string) =>
  fs.readFileSync(file, 'utf8').match(/^# (.+)$/m)?.[1] ?? path.basename(file, '.md')

// 사이드바: stage-*/README.md와 lessons/*.md를 읽어 자동 생성
const stageSidebar = (): DefaultTheme.SidebarItem[] =>
  fs.readdirSync(root).filter((d) => d.startsWith('stage-')).sort().map((stage) => {
    const dir = path.join(root, stage, 'lessons')
    const lessons = fs.existsSync(dir) ? fs.readdirSync(dir).filter((f) => f.endsWith('.md')).sort() : []
    return {
      text: title(path.join(root, stage, 'README.md')),
      collapsed: lessons.length > 0 ? false : undefined,
      items: [
        { text: '개요', link: `/${stage}/README` },
        ...lessons.map((f) => ({ text: title(path.join(dir, f)), link: `/${stage}/lessons/${f.replace(/\.md$/, '')}` })),
      ],
    }
  })

export default defineConfig({
  lang: 'ko-KR',
  title: 'Kotlin_foundation',
  description: 'Kotlin 기초, C++ 알고리즘 패턴, C++과 Kotlin 비교, Spring Boot 20주 학습',
  base: '/Kotlin_foundation/',
  // README.md는 index.md에 포함되므로 별도 페이지에서 제외
  srcExclude: ['README.md', 'AGENTS.md', 'CLAUDE.md', '**/build/**', '**/node_modules/**', '.claude/**'],
  markdown: {
    anchor: { slugify },
    config(md) {
      // 소스 코드 링크(.kt, .cpp 등)는 사이트에 없는 파일이므로 GitHub 파일 보기로 변경
      const render = md.renderer.rules.link_open ?? ((t, i, o, _e, self) => self.renderToken(t, i, o))
      md.renderer.rules.link_open = (tokens, idx, options, env, self) => {
        const href = tokens[idx].attrGet('href')
        if (href && !/^[a-z]+:/i.test(href) && /\.(kt|kts|java|cpp|hpp|h|in|out|txt)$/.test(href)) {
          const file = path.posix.normalize(path.posix.join(path.posix.dirname(env.relativePath), href))
          tokens[idx].attrSet('href', `${REPO}/blob/main/${file}`)
        }
        return render(tokens, idx, options, env, self)
      }
    },
  },
  themeConfig: {
    nav: [
      { text: '홈', link: '/' },
      { text: '20주 계획', link: '/ROADMAP' },
      { text: '문제 현황', link: '/problems' },
    ],
    sidebar: [
      {
        text: '시작',
        items: [
          { text: '홈', link: '/' },
          { text: '20주 학습 계획', link: '/ROADMAP' },
          { text: '문제 현황', link: '/problems' },
        ],
      },
      ...stageSidebar(),
    ],
    socialLinks: [{ icon: 'github', link: REPO }],
    search: { provider: 'local' },
    outline: { level: [2, 3], label: '목차' },
    docFooter: { prev: '이전', next: '다음' },
    darkModeSwitchLabel: '화면 모드',
    sidebarMenuLabel: '메뉴',
    returnToTopLabel: '맨 위로',
  },
})
