export enum TipoProduto {
  Eletronico = 'Eletrônico',
  Eletrodomestico = 'Eletrodoméstico',
  Movel = 'Móvel',
}

export enum TipoMovimentacao {
  Entrada = 'Entrada',
  Saida = 'Saída',
}

export interface Produto {
  id?: number
  codigo: string
  descricao: string
  tipo: TipoProduto
  valorFornecedor: number
  quantidadeEstoque: number
}

export interface MovimentoEstoque {
  id?: number
  produtoId: number
  produtoDescricao?: string
  tipo: TipoMovimentacao
  valorVenda: number
  dataVenda: string
  quantidadeMovimentada: number
}

export interface NexdomTableColumn {
  field: string
  header: string
  sortable?: boolean
  filterMatchMode?: string
  allowedFilterModes?: string[]
  type?: 'text' | 'number' | 'select' | 'multi' | 'date' | 'boolean'
  options?: any[]
  optionLabel?: string
  globalFilter?: boolean
  [key: string]: unknown
}

export interface NexdomTableFilter {
  value: unknown
  matchMode: string
}

export type NexdomTableFilters = Record<string, NexdomTableFilter>

export interface NexdomTableFetchParams {
  page: number
  rows: number
  sortField?: string
  sortOrder?: number | null
  filters: NexdomTableFilters
  globalSearch?: string
}

export interface NexdomTableFetchResult<T> {
  data: T[]
  total: number
}

export type NexdomTableFetchData<T> = (
  params: NexdomTableFetchParams,
) => Promise<NexdomTableFetchResult<T>>
