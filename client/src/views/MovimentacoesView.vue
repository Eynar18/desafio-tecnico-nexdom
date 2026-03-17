<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useEstoqueStore } from '../stores/estoque'
import { TipoMovimentacao, type MovimentoEstoque } from '@/types'
import NexdomContentCard from '@/components/NexdomContentCard.vue'
import NexdomTable from '@/components/NexdomTable.vue'
import Button from 'primevue/button'
import Select from 'primevue/select'
import InputNumber from 'primevue/inputnumber'
import DatePicker from 'primevue/datepicker'
import Tag from 'primevue/tag'
import Message from 'primevue/message'

import type { NexdomTableColumn } from '@/types'

const store = useEstoqueStore()
const errorMsg = ref('')

const columns: NexdomTableColumn[] = [
  { field: 'dataVenda', header: 'Data' },
  { field: 'produtoDescricao', header: 'Produto' },
  { field: 'tipo', header: 'Tipo' },
  { field: 'quantidadeMovimentada', header: 'Qtd.' },
  { field: 'valorVenda', header: 'Vlr. Venda' },
]

const form = reactive({
  produtoId: 0,
  tipo: TipoMovimentacao.Entrada,
  valorVenda: 0,
  dataVenda: new Date(),
  quantidadeMovimentada: 0,
})

const tiposMovimentacao = [
  { label: 'Entrada', value: TipoMovimentacao.Entrada },
  { label: 'Saída', value: TipoMovimentacao.Saida },
]

const produtosOptions = computed(() =>
  store.produtos.map((p) => ({
    label: `${p.codigo} - ${p.descricao} (Saldo: ${p.quantidadeEstoque})`,
    value: p.id,
  })),
)

function handleSubmit() {
  errorMsg.value = ''
  try {
    if (form.produtoId === 0) {
      errorMsg.value = 'Selecione um produto'
      return
    }

    const isoDate = form.dataVenda.toISOString().split('T')[0]
    const mov: Omit<MovimentoEstoque, 'id' | 'produtoDescricao'> = {
      produtoId: form.produtoId,
      tipo: form.tipo,
      valorVenda: form.valorVenda,
      dataVenda: isoDate as string,
      quantidadeMovimentada: form.quantidadeMovimentada,
    }

    store.registrarMovimentacao(mov)
    // Reset parciais
    form.quantidadeMovimentada = 0
    form.valorVenda = 0
  } catch (e: unknown) {
    if (e instanceof Error) {
      errorMsg.value = e.message
    } else {
      errorMsg.value = String(e)
    }
  }
}

const formatCurrency = (value: number) => {
  return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(value)
}
</script>

<template>
  <div class="p-4 flex flex-col gap-6">
    <NexdomContentCard>
      <template #title>Registrar Entrada ou Saída</template>
      <template #content>
        <form @submit.prevent="handleSubmit" class="flex flex-col gap-4">
          <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-4 items-end">
            <div class="flex flex-col gap-1">
              <label class="font-bold">Produto</label>
              <Select
                v-model="form.produtoId"
                :options="produtosOptions"
                optionLabel="label"
                optionValue="value"
                placeholder="Selecione um produto"
                class="w-full"
              />
            </div>
            <div class="flex flex-col gap-1">
              <label class="font-bold">Tipo</label>
              <Select
                v-model="form.tipo"
                :options="tiposMovimentacao"
                optionLabel="label"
                optionValue="value"
                class="w-full"
              />
            </div>
            <div class="flex flex-col gap-1">
              <label class="font-bold">Quantidade</label>
              <InputNumber v-model="form.quantidadeMovimentada" :min="1" class="w-full" />
            </div>
            <div class="flex flex-col gap-1" v-if="form.tipo === TipoMovimentacao.Saida">
              <label class="font-bold">Valor de Venda (Un.)</label>
              <InputNumber
                v-model="form.valorVenda"
                mode="currency"
                currency="BRL"
                locale="pt-BR"
                :min="0"
                class="w-full"
              />
            </div>
            <div class="flex flex-col gap-1">
              <label class="font-bold">Data</label>
              <DatePicker v-model="form.dataVenda" dateFormat="dd/mm/yy" class="w-full" />
            </div>
          </div>

          <div class="flex justify-end mt-2">
            <Button type="submit" label="Registrar Movimentação" icon="pi pi-check" />
          </div>

          <Message v-if="errorMsg" severity="error" closable @close="errorMsg = ''">{{
            errorMsg
          }}</Message>
        </form>
      </template>
    </NexdomContentCard>

    <NexdomContentCard>
      <template #title>Histórico de Movimentações</template>
      <template #content>
        <NexdomTable
          :value="store.movimentacoes"
          :columns="columns"
          stripedRows
          class="p-datatable-sm"
          :rows="10"
          :showExport="false"
          :showColumnSelection="false"
        >
          <template #col-tipo="{ data }">
            <Tag
              :value="data.tipo"
              :severity="data.tipo === TipoMovimentacao.Entrada ? 'success' : 'danger'"
            />
          </template>
          <template #col-valorVenda="{ data }">
            {{ data.tipo === TipoMovimentacao.Saida ? formatCurrency(data.valorVenda) : '-' }}
          </template>
          <template #empty> Nenhuma movimentação registrada. </template>
        </NexdomTable>
      </template>
    </NexdomContentCard>
  </div>
</template>
