import DefaultTheme from 'vitepress/theme'
import type { Theme } from 'vitepress'
import ProblemBoard from './ProblemBoard.vue'
import ProgressSummary from './ProgressSummary.vue'
import './custom.css'

export default {
  extends: DefaultTheme,
  enhanceApp({ app }) {
    app.component('ProblemBoard', ProblemBoard)
    app.component('ProgressSummary', ProgressSummary)
  },
} satisfies Theme
