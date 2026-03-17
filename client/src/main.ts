import './assets/main.css'
import 'primeicons/primeicons.css'

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import PrimeVue from 'primevue/config'
import Aura from '@primevue/themes/aura'

import App from './App.vue'
import router from './router/router.ts'

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(PrimeVue, {
  theme: {
    preset: Aura,
    options: {
      darkModeSelector: 'none',
    },
  },
  locale: {
    startsWith: 'Começa com',
    contains: 'Contém',
    notContains: 'Não contém',
    equals: 'Igual',
    notEquals: 'Diferente',
    noFilter: 'Sem filtro',
    filter: 'Filtrar',
    clear: 'Limpar',
    apply: 'Aplicar',
    matchAll: 'Combinar todos',
    matchAny: 'Combinar qualquer',
  },
})

app.mount('#app')
