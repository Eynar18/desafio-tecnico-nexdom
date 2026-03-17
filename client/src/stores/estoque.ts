import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { type Produto, type MovimentoEstoque, TipoMovimentacao } from '@/types'

export const useEstoqueStore = defineStore('estoque', () => {
  const produtos = ref<Produto[]>([])
  const movimentacoes = ref<MovimentoEstoque[]>([])
  let nextIdProduto = 1
  let nextIdMovimento = 1

  // Produtos CRUD
  function addProduto(produto: Omit<Produto, 'id'>) {
    const newProduto = { ...produto, id: nextIdProduto++ }
    produtos.value.push(newProduto)
    return newProduto
  }

  function updateProduto(id: number, updatedData: Partial<Produto>) {
    const index = produtos.value.findIndex((p) => p.id === id)
    if (index !== -1) {
      produtos.value[index] = { ...produtos.value[index], ...updatedData } as Produto
    }
  }

  function deleteProduto(id: number) {
    produtos.value = produtos.value.filter((p) => p.id !== id)
    movimentacoes.value = movimentacoes.value.filter((m) => m.produtoId !== id)
  }

  // Movimentações
  function registrarMovimentacao(mov: Omit<MovimentoEstoque, 'id'>) {
    const produto = produtos.value.find((p) => p.id === mov.produtoId)
    if (!produto) throw new Error('Produto não encontrado')

    if (mov.tipo === TipoMovimentacao.Saida) {
      if (produto.quantidadeEstoque < mov.quantidadeMovimentada) {
        throw new Error('Quantidade insuficiente em estoque')
      }
      produto.quantidadeEstoque -= mov.quantidadeMovimentada
    } else {
      produto.quantidadeEstoque += mov.quantidadeMovimentada
    }

    const newMov = {
      ...mov,
      id: nextIdMovimento++,
      produtoDescricao: produto.descricao,
    }
    movimentacoes.value.push(newMov)
  }

  // Consultas
  const produtosComStats = computed(() => {
    return produtos.value.map((p) => {
      const saidas = movimentacoes.value
        .filter((m) => m.produtoId === p.id && m.tipo === TipoMovimentacao.Saida)
        .reduce((sum, m) => sum + m.quantidadeMovimentada, 0)

      const totalVendas = movimentacoes.value
        .filter((m) => m.produtoId === p.id && m.tipo === TipoMovimentacao.Saida)
        .reduce((sum, m) => sum + m.valorVenda * m.quantidadeMovimentada, 0)

      const totalCustoSaidas = saidas * p.valorFornecedor
      const lucro = totalVendas - totalCustoSaidas

      return {
        ...p,
        quantidadeSaida: saidas,
        lucroTotal: lucro,
      }
    })
  })

  return {
    produtos,
    movimentacoes,
    addProduto,
    updateProduto,
    deleteProduto,
    registrarMovimentacao,
    produtosComStats,
  }
})
