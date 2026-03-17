<script setup lang="ts">
import { RouterView, useRouter } from 'vue-router'
import Menubar from 'primevue/menubar'
import { ref } from 'vue'

const router = useRouter()

const items = ref([
  {
    label: 'Produtos',
    icon: 'pi pi-box',
    command: () => router.push('/produtos'),
  },
  {
    label: 'Movimentações',
    icon: 'pi pi-arrow-right-arrow-left',
    command: () => router.push('/movimentacoes'),
  },
  {
    label: 'Relatórios',
    icon: 'pi pi-chart-line',
    command: () => router.push('/relatorios'),
  },
])
</script>

<template>
  <div class="min-h-screen">
    <Menubar :model="items">
      <template #start>
        <span
          class="!font-bold text-xl mr-4 cursor-pointer text-[var(--p-primary-color)]"
          @click="router.push('/')"
        >
          NEXDOM
        </span>
      </template>
    </Menubar>

    <main class="p-4 max-w-[100vw] mx-auto">
      <RouterView />
    </main>
  </div>
</template>

<style>
body {
  margin: 0;
  padding: 0;
}
</style>
