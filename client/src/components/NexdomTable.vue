<template>
  <div class="nexdom-table-container">
    <DataTable
      v-bind="$attrs"
      v-model:filters="filters"
      v-model:selection="selection"
      :value="lazy ? registros : value"
      :lazy="lazy"
      :paginator="showPaginator"
      :rows="linhasPorPagina"
      :totalRecords="lazy ? totalRegistros : value ? value.length : 0"
      :loading="carregando || loading"
      :dataKey="dataKey"
      :filterDisplay="filterDisplay"
      :scrollable="scrollable"
      :globalFilterFields="camposFiltroGlobal"
      @page="aoPaginar"
      @sort="aoOrdenar"
      @filter="aoFiltrar"
      removableSort
    >
      <template #header v-if="showHeader">
        <div class="flex flex-wrap justify-between items-center gap-3 w-full">
          <div class="flex flex-wrap items-center gap-3">
            <slot name="header-start"></slot>

            <IconField v-if="showGlobalFilter" class="w-full sm:w-auto">
              <InputIcon>
                <i class="pi pi-search" />
              </InputIcon>

              <InputText
                v-model="pesquisaGlobal"
                :placeholder="globalSearchPlaceholder"
                class="w-full sm:w-auto"
              />
            </IconField>

            <Button
              v-if="showFilterClear"
              icon="pi pi-filter-slash"
              :label="clearFilterLabel"
              variant="outlined"
              @click="limparFiltros"
              class="w-full sm:w-auto"
            />

            <slot name="header-middle"></slot>
          </div>

          <div class="flex flex-wrap items-center gap-3 ml-auto w-full md:w-auto justify-end">
            <Button
              v-if="showExport"
              icon="pi pi-download"
              :label="exportLabel"
              variant="outlined"
              @click="exportarCSV"
              class="w-full sm:w-auto"
            />

            <MultiSelect
              v-if="showColumnSelection"
              v-model="colunasVisiveis"
              :options="colunasParaSelecao"
              optionLabel="header"
              display="chip"
              :placeholder="columnSelectionPlaceholder"
              class="w-full sm:w-64"
            />

            <slot name="header-end"></slot>
          </div>
        </div>
      </template>

      <template #empty>
        <slot name="empty">{{ emptyMessage }}</slot>
      </template>

      <!-- SELEÇÃO -->
      <Column v-if="selectable" selectionMode="multiple" class="w-12" />

      <!-- COLUNAS -->
      <Column v-for="col in colunasFiltradas" :key="col.field" v-bind="col">
        <!-- BODY -->
        <template #body="slotProps">
          <slot v-if="slots[`col-${col.field}`]" :name="`col-${col.field}`" v-bind="slotProps" />
          <span v-else>
            {{ resolverCampo(slotProps.data, col.field) }}
          </span>
        </template>

        <template #filter="{ filterModel, filterCallback }" v-if="showFilters">
          <slot
            v-if="slots[`filter-${col.field}`]"
            :name="`filter-${col.field}`"
            :model="filterModel"
            v-bind="{ filterModel, filterCallback }"
          />

          <component
            v-else
            :is="getFilterComponent(col)"
            v-model="filterModel.value"
            :options="col.options"
            class="w-full"
          />
        </template>
      </Column>

      <!-- AÇÕES (Legacy Support) -->
      <Column
        v-if="slots.actions || slots['col-acoes']"
        class="w-20 text-center"
        header="Ações"
        :sortable="false"
        :exportable="false"
        :frozen="true"
        alignFrozen="right"
      >
        <template #body="slotProps">
          <slot v-if="$slots.actions" name="actions" v-bind="slotProps" />
          <slot v-else name="col-acoes" v-bind="slotProps" />
        </template>
      </Column>

      <!-- SKELETON LOADING -->
      <template #loading>
        <div class="flex flex-col gap-3 p-4">
          <Skeleton height="2rem" v-for="i in 6" :key="i" />
        </div>
      </template>

      <!-- Pass-through slots -->
      <template v-for="(_, name) in slots" #[name]="slotProps">
        <slot
          v-if="
            !name.startsWith('col-') &&
            !name.startsWith('filter-') &&
            name !== 'actions' &&
            name !== 'header' &&
            name !== 'empty' &&
            name !== 'loading' &&
            name !== 'body' &&
            name !== 'filter'
          "
          :name="name"
          v-bind="slotProps"
        ></slot>
      </template>
    </DataTable>
  </div>
</template>

<script setup lang="ts" generic="T">
import { computed, onMounted, onUnmounted, reactive, ref, useSlots, watch } from 'vue'
import { FilterMatchMode } from '@primevue/core/api'
import { Subject, debounceTime, distinctUntilChanged } from 'rxjs'
import DataTable, {
  type DataTablePageEvent,
  type DataTableSortEvent,
  type DataTableFilterEvent,
} from 'primevue/datatable'
import Column from 'primevue/column'
import Button from 'primevue/button'
import MultiSelect from 'primevue/multiselect'
import InputText from 'primevue/inputtext'
import InputNumber from 'primevue/inputnumber'
import IconField from 'primevue/iconfield'
import InputIcon from 'primevue/inputicon'
import Skeleton from 'primevue/skeleton'
import Select from 'primevue/select'
import type {
  NexdomTableColumn,
  NexdomTableFetchData,
  NexdomTableFilter,
  NexdomTableFilters,
} from '@/types'
import { Calendar, Checkbox } from 'primevue'

defineOptions({
  inheritAttrs: false,
})

interface Props<T = unknown> {
  value?: T[]
  fetchData?: NexdomTableFetchData<T>
  columns: NexdomTableColumn[]
  dataKey?: string
  lazy?: boolean
  showPaginator?: boolean
  showFilters?: boolean
  showGlobalFilter?: boolean
  showColumnSelection?: boolean
  showExport?: boolean
  showFilterClear?: boolean
  selectable?: boolean
  loading?: boolean
  rows?: number
  emptyMessage?: string
  globalSearchPlaceholder?: string
  columnSelectionPlaceholder?: string
  clearFilterLabel?: string
  exportLabel?: string
  filterPlaceholder?: string
  filterDisplay?: 'menu' | 'row'
  scrollable?: boolean
  storageKey?: string
}

const props = withDefaults(defineProps<Props<T>>(), {
  value: () => [] as T[],
  fetchData: undefined,
  dataKey: 'id',
  lazy: false,
  showPaginator: true,
  showFilters: true,
  showGlobalFilter: true,
  showColumnSelection: true,
  showExport: true,
  showFilterClear: true,
  selectable: false,
  rows: 10,
  emptyMessage: 'Nenhum registro encontrado',
  globalSearchPlaceholder: 'Pesquisar...',
  columnSelectionPlaceholder: 'Selecionar colunas',
  clearFilterLabel: 'Limpar filtros',
  exportLabel: 'Exportar CSV',
  filterPlaceholder: 'Pesquisar',
  filterDisplay: 'menu',
  scrollable: true,
  storageKey: 'nexdom-table-columns',
})

const emit = defineEmits<{
  (e: 'update:selection', value: T[]): void
  (e: 'page', event: DataTablePageEvent): void
  (e: 'sort', event: DataTableSortEvent): void
  (e: 'filter', event: DataTableFilterEvent): void
}>()

const slots = useSlots()

const registros = ref<T[]>([])
const carregando = ref(false)
const totalRegistros = ref(0)
const linhasPorPagina = ref(props.rows)

const pagina = ref(0)
const campoOrdenacao = ref<string>('')
const ordemOrdenacao = ref<number | null>(null)

const filters = reactive(criarFilters())
const selection = ref<T[]>([])

const pesquisaGlobal = ref('')
const colunasVisiveis = ref<NexdomTableColumn[]>([])

const searchSubject = new Subject<string>()
const searchSubscription = searchSubject
  .pipe(debounceTime(400), distinctUntilChanged())
  .subscribe(() => {
    if (props.lazy) {
      carregarDados()
    }
  })

function getFilterComponent(col: NexdomTableColumn) {
  switch (col.type) {
    case 'number':
      return InputNumber

    case 'select':
      return Select

    case 'date':
      return Calendar

    case 'boolean':
      return Checkbox

    case 'text':
    default:
      return InputText
  }
}

const colunasParaSelecao = computed(() => {
  return props.columns.filter((c) => c.field !== 'acoes' && c.field !== 'actions')
})

const colunasFiltradas = computed(() => {
  return colunasVisiveis.value.filter((c) => c.field !== 'acoes' && c.field !== 'actions')
})

const showHeader = computed(() => {
  return (
    props.showFilters || props.showGlobalFilter || props.showColumnSelection || props.showExport
  )
})

const camposFiltroGlobal = computed(() => {
  return props.columns.filter((c) => c.globalFilter !== false).map((c) => c.field)
})

function resolverCampo(obj: T, caminho: string): unknown {
  if (!caminho) return ''
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  return caminho.split('.').reduce((o, i) => (o as any)?.[i], obj)
}

async function carregarDados() {
  if (!props.lazy || !props.fetchData) return

  carregando.value = true
  try {
    const resultado = await props.fetchData({
      page: pagina.value,
      rows: linhasPorPagina.value,
      sortField: campoOrdenacao.value,
      sortOrder: ordemOrdenacao.value,
      filters: filters.value,
      globalSearch: pesquisaGlobal.value,
    })

    registros.value = resultado.data
    totalRegistros.value = resultado.total
  } catch (error) {
    console.error('Erro ao carregar dados da NexdomTable:', error)
  } finally {
    carregando.value = false
  }
}

function aoPaginar(event: DataTablePageEvent) {
  pagina.value = event.page
  linhasPorPagina.value = event.rows
  if (props.lazy) carregarDados()
  emit('page', event)
}

function aoOrdenar(event: DataTableSortEvent) {
  campoOrdenacao.value = (event.sortField as string) ?? ''
  ordemOrdenacao.value = event.sortOrder ?? null
  if (props.lazy) carregarDados()
  emit('sort', event)
}

function aoFiltrar(event: DataTableFilterEvent) {
  pagina.value = 0
  if (props.lazy) carregarDados()
  emit('filter', event)
}

function criarFilters() {
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const obj: any = {}
  colunasVisiveis.value.forEach((col) => {
    obj[col.field] = {
      value: null,
      matchMode: 'contains',
    }
  })

  return obj
}

function limparFiltros() {
  Object.keys(filters).forEach((key) => {
    filters[key].value = null
  })
  pesquisaGlobal.value = ''
  if (props.lazy) carregarDados()
}

function exportarCSV() {
  const dataToExport = props.lazy ? registros.value : props.value
  const csv = dataToExport.map((r) =>
    props.columns.map((c) => String(resolverCampo(r as T, c.field))).join(','),
  )

  const headers = props.columns.map((c) => c.header).join(',')
  const blob = new Blob([[headers, ...csv].join('\n')], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)

  const a = document.createElement('a')
  a.href = url
  a.download = `exportacao_${new Date().getTime()}.csv`
  a.click()
  URL.revokeObjectURL(url)
}

// Watchers
watch(pesquisaGlobal, (val) => {
  if (props.lazy) {
    searchSubject.next(val)
  } else {
    ;(filters.value.global as NexdomTableFilter).value = val
  }
})

watch(colunasVisiveis, (v) => {
  if (props.storageKey) {
    localStorage.setItem(props.storageKey, JSON.stringify(v.map((c) => c.field)))
  }
})

watch(
  () => props.rows,
  (newVal) => {
    linhasPorPagina.value = newVal
  },
)

watch(selection, (newVal) => {
  emit('update:selection', newVal as T[])
})

// Lifecycle
onMounted(() => {
  const initialColumns = props.columns.filter((c) => c.field !== 'acoes' && c.field !== 'actions')

  if (props.storageKey) {
    const saved = localStorage.getItem(props.storageKey)
    if (saved) {
      const savedFields = JSON.parse(saved)
      colunasVisiveis.value = initialColumns.filter((c) => savedFields.includes(c.field))
    } else {
      colunasVisiveis.value = [...initialColumns]
    }
  } else {
    colunasVisiveis.value = [...initialColumns]
  }

  if (props.lazy) {
    carregarDados()
  }
})

onUnmounted(() => {
  searchSubscription.unsubscribe()
})
</script>

<style scoped></style>
