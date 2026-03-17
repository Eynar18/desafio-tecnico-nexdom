<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useEstoqueStore } from '../stores/estoque'
import { TipoProduto, type Produto } from '@/types'
import NexdomContentCard from '@/components/NexdomContentCard.vue'
import NexdomTable from '@/components/NexdomTable.vue'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import InputNumber from 'primevue/inputnumber'
import Select from 'primevue/select'
import Dialog from 'primevue/dialog'

import type { NexdomTableColumn } from '@/types'

const store = useEstoqueStore()
const isEditing = ref(false)
const showDialog = ref(false)
const currentId = ref<number | null>(null)

import { FilterMatchMode } from '@primevue/core/api'

const columns: NexdomTableColumn[] = [
  {
    field: 'codigo',
    header: 'Código',
    sortable: true,
    type: 'number',
  },
  {
    field: 'descricao',
    header: 'Descrição',
    sortable: true,
    allowedFilterModes: [FilterMatchMode.CONTAINS, FilterMatchMode.STARTS_WITH],
  },
  {
    field: 'tipo',
    header: 'Tipo',
    sortable: true,
    allowedFilterModes: [FilterMatchMode.EQUALS],
  },
  {
    field: 'valorFornecedor',
    header: 'Valor (Forn.)',
    sortable: true,
    allowedFilterModes: [FilterMatchMode.EQUALS],
  },
  {
    field: 'quantidadeEstoque',
    header: 'Estoque',
    sortable: true,
    allowedFilterModes: [FilterMatchMode.EQUALS],
  },
]

const form = reactive<Omit<Produto, 'id'>>({
  codigo: '',
  descricao: '',
  tipo: TipoProduto.Eletronico,
  valorFornecedor: 0,
  quantidadeEstoque: 0,
})

const tipos = Object.values(TipoProduto)

function resetForm() {
  form.codigo = ''
  form.descricao = ''
  form.tipo = TipoProduto.Eletronico
  form.valorFornecedor = 0
  form.quantidadeEstoque = 0
  isEditing.value = false
  currentId.value = null
  showDialog.value = false
}

function openNew() {
  resetForm()
  showDialog.value = true
}

function handleSubmit() {
  if (isEditing.value && currentId.value !== null) {
    store.updateProduto(currentId.value, { ...form })
  } else {
    store.addProduto({ ...form })
  }
  resetForm()
}

function editProduto(produto: Produto) {
  isEditing.value = true
  currentId.value = produto.id!
  form.codigo = produto.codigo
  form.descricao = produto.descricao
  form.tipo = produto.tipo
  form.valorFornecedor = produto.valorFornecedor
  form.quantidadeEstoque = produto.quantidadeEstoque
  showDialog.value = true
}

function deleteProduto(id: number) {
  if (confirm('Deseja realmente excluir este produto?')) {
    store.deleteProduto(id)
  }
}

const formatCurrency = (value: number) => {
  return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(value)
}
</script>

<template>
  <div class="p-4">
    <NexdomContentCard>
      <template #title>
        <div class="flex justify-between items-center">
          <span>Produtos</span>
          <Button label="Novo Produto" icon="pi pi-plus" @click="openNew" />
        </div>
      </template>
      <template #content>
        <NexdomTable
          :value="store.produtos"
          :columns="columns"
          :emptyMessage="'Nenhum produto cadastrado.'"
          storageKey="produtos-table-columns"
          :lazy="true"
        >
          <template #col-valorFornecedor="{ data }">
            {{ formatCurrency(data.valorFornecedor) }}
          </template>
          <template #actions="{ data }">
            <div class="flex gap-2 justify-center">
              <Button icon="pi pi-pencil" severity="secondary" rounded @click="editProduto(data)" />
              <Button
                icon="pi pi-trash"
                severity="danger"
                rounded
                @click="deleteProduto(data.id)"
              />
            </div>
          </template>
        </NexdomTable>
      </template>
    </NexdomContentCard>

    <Dialog
      v-model:visible="showDialog"
      :header="isEditing ? 'Editar Produto' : 'Novo Produto'"
      class="w-[450px]"
      modal
    >
      <div class="flex flex-col gap-4">
        <div class="flex flex-col gap-1">
          <label for="codigo" class="font-bold">Código</label>
          <InputText
            id="codigo"
            v-model="form.codigo"
            required
            autofocus
            placeholder="Ex: PROD-001"
          />
        </div>
        <div class="flex flex-col gap-1">
          <label for="descricao" class="font-bold">Descrição</label>
          <InputText
            id="descricao"
            v-model="form.descricao"
            required
            placeholder="Descrição do produto"
          />
        </div>
        <div class="flex flex-col gap-1">
          <label for="tipo" class="font-bold">Tipo</label>
          <Select id="tipo" v-model="form.tipo" :options="tipos" placeholder="Selecione um tipo" />
        </div>
        <div class="grid grid-cols-2 gap-4">
          <div class="flex flex-col gap-1">
            <label for="valor" class="font-bold">Valor Fornecedor</label>
            <InputNumber
              id="valor"
              v-model="form.valorFornecedor"
              mode="currency"
              currency="BRL"
              locale="pt-BR"
              :min="0"
            />
          </div>
          <div class="flex flex-col gap-1">
            <label for="quantidade" class="font-bold">Qtd. Inicial</label>
            <InputNumber
              id="quantidade"
              v-model="form.quantidadeEstoque"
              :disabled="isEditing"
              :min="0"
            />
          </div>
        </div>
      </div>
      <template #footer>
        <Button label="Cancelar" icon="pi pi-times" text @click="showDialog = false" />
        <Button label="Salvar" icon="pi pi-check" @click="handleSubmit" />
      </template>
    </Dialog>
  </div>
</template>
