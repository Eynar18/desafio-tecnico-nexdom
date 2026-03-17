<script setup lang="ts">
import { useEstoqueStore } from '../stores/estoque'
import { TipoProduto, type NexdomTableColumn } from '../types'
import NexdomContentCard from '@/components/NexdomContentCard.vue'
import NexdomTable from '@/components/NexdomTable.vue'
import Tabs from 'primevue/tabs'
import TabList from 'primevue/tablist'
import Tab from 'primevue/tab'
import TabPanels from 'primevue/tabpanels'
import TabPanel from 'primevue/tabpanel'

const store = useEstoqueStore()

const columnsTipo: NexdomTableColumn[] = [
  { field: 'tipo', header: 'Tipo de Produto', sortable: true },
  { field: 'totalSaida', header: 'Total Saídas (Qtd)', sortable: true },
  { field: 'totalDisponivel', header: 'Disponível em Estoque', sortable: true },
]

const columnsLucro: NexdomTableColumn[] = [
  { field: 'descricao', header: 'Produto', sortable: true },
  { field: 'quantidadeSaida', header: 'Qtd. Total Saída', sortable: true },
  { field: 'lucroTotal', header: 'Lucro Total (Venda - Forn.)', sortable: true },
]

const formatCurrency = (value: number) => {
  return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(value)
}

const statsPorTipo = Object.values(TipoProduto).map((tipo) => {
  const produtosDoTipo = store.produtosComStats.filter((p) => p.tipo === tipo)
  const totalSaida = produtosDoTipo.reduce((sum, p) => sum + p.quantidadeSaida, 0)
  const totalDisponivel = produtosDoTipo.reduce((sum, p) => sum + p.quantidadeEstoque, 0)
  return { tipo, totalSaida, totalDisponivel }
})
</script>

<template>
  <div class="p-4">
    <NexdomContentCard>
      <template #title>Relatórios</template>
      <template #content>
        <Tabs value="0">
          <TabList>
            <Tab value="0" icon="pi pi-th-large" label="Estoque por Tipo" />
            <Tab value="1" icon="pi pi-money-bill" label="Análise de Lucro" />
          </TabList>
          <TabPanels>
            <TabPanel value="0">
              <NexdomTable
                :value="statsPorTipo"
                :columns="columnsTipo"
                class="p-datatable-sm mt-4"
                striped-rows
                :showExport="true"
                :showColumnSelection="false"
                :showFilters="false"
                storageKey="consultas-tipo-columns"
              />
            </TabPanel>
            <TabPanel value="1">
              <NexdomTable
                :value="store.produtosComStats"
                :columns="columnsLucro"
                stripedRows
                class="p-datatable-sm mt-4"
                :showExport="true"
                storageKey="consultas-lucro-columns"
              >
                <template #col-descricao="{ data }">
                  {{ data.descricao }} ({{ data.codigo }})
                </template>
                <template #col-lucroTotal="{ data }">
                  <span
                    :class="
                      data.lucroTotal >= 0 ? 'text-success font-bold' : 'text-danger font-bold'
                    "
                  >
                    {{ formatCurrency(data.lucroTotal) }}
                  </span>
                </template>
                <template #empty> Sem dados para exibição. </template>
              </NexdomTable>
            </TabPanel>
          </TabPanels>
        </Tabs>
      </template>
    </NexdomContentCard>
  </div>
</template>
