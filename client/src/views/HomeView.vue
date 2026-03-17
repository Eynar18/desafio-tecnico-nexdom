<script setup lang="ts">
import NexdomItemCard from '@/components/NexdomItemCard.vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const navigateTo = (path: string) => {
  router.push(path)
}
</script>

<template>
  <div class="py-8">
    <div class="text-center mb-8 pb-8">
      <h1 class="text-4xl font-bold! mb-4">Controle de Estoque Nexdom</h1>
      <p class="text-xl text-[var(--p-text-muted-color)]">
        Gerencie seus produtos e movimentações de forma simples e eficiente.
      </p>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <NexdomItemCard
        title="Produtos"
        icon="pi pi-box"
        content="Cadastre, edite e gerencie seu catálogo de produtos."
        buttonLabel="Acessar"
        :buttonAction="() => navigateTo('/produtos')"
      />

      <NexdomItemCard
        title="Movimentações"
        icon="pi pi-arrow-right-arrow-left"
        content="Registre entradas e saídas de estoque com validação de saldo."
        buttonLabel="Acessar"
        :buttonAction="() => navigateTo('/movimentacoes')"
      />

      <NexdomItemCard
        title="Relatórios"
        icon="pi pi-chart-line"
        content="Analise o estoque por tipo e veja o lucro por produto."
        buttonLabel="Acessar"
        :buttonAction="() => navigateTo('/relatorios')"
      />
    </div>
  </div>
</template>

<style scoped></style>
