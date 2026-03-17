<script setup lang="ts">
import Card from 'primevue/card'
import Button from 'primevue/button'

defineProps<{
  title: string
  icon: string
  content: string
  buttonLabel: string
  buttonAction: () => void
  class?: string
}>()
</script>

<template>
  <Card
    :class="[
      'menu-card h-full transition-transform duration-200 hover:-translate-y-1',
      $props.class,
    ]"
  >
    <template #header>
      <div class="flex justify-center pt-6">
        <i :class="['text-[var(--p-primary-color)] !text-6xl', icon]"></i>
      </div>
    </template>
    <template #title>{{ title }}</template>
    <template #content>
      <p class="m-0">{{ content }}</p>
    </template>
    <template #footer>
      <Button :label="buttonLabel" icon="pi pi-arrow-right" class="w-full" @click="buttonAction" />
    </template>
  </Card>
</template>

<style scoped></style>
