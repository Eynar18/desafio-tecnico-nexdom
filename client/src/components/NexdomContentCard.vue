<script setup lang="ts">
import Card from 'primevue/card'

defineProps<{
  class?: string
}>()
</script>

<template>
  <Card :class="['rounded-2xl overflow-auto shadow-md', $props.class]">
    <template v-if="$slots.title" #title>
      <slot name="title"></slot>
    </template>
    <template v-if="$slots.content" #content>
      <slot name="content"></slot>
    </template>
  </Card>
</template>

<style scoped></style>
