export interface Declaration {
  id: string
  declarationNo: string
  status: DeclarationStatus
  purchaseOrderId?: string
  customsCode?: string
  portCode?: string
  ieFlag?: string
  tradeMode?: string
  transportMode?: string
  shipperName?: string
  consigneeName?: string
  consigneeCode?: string
  agentCode?: string
  agentName?: string
  declareDate?: string
  totalValue?: number
  currency?: string
  totalDuty?: number
  totalTax?: number
  totalWeightGross?: number
  totalWeightNet?: number
  totalPackages?: number
  submittedAt?: string
  acceptedAt?: string
  releasedAt?: string
  createdAt?: string
  goodsList?: DeclarationGoods[]
}

export interface DeclarationGoods {
  id?: string
  goodsNo: number
  sku?: string
  itemName: string
  itemNameEn?: string
  hsCode: string
  specification?: string
  quantity: number
  unit: string
  unitPrice: number
  totalPrice: number
  currency?: string
  originCountry?: string
  dutyRate?: number
  dutyAmount?: number
  weightGross?: number
  weightNet?: number
}

export interface DeclarationForm {
  customsCode?: string
  portCode?: string
  ieFlag?: string
  tradeMode?: string
  transportMode?: string
  shipperName?: string
  consigneeName: string
  consigneeCode?: string
  agentCode?: string
  agentName?: string
  declareDate?: string
  totalValue?: number
  currency?: string
  totalWeightGross?: number
  totalWeightNet?: number
  totalPackages?: number
}

export type DeclarationStatus =
  | 'DRAFT'
  | 'SUBMITTED'
  | 'ACCEPTED'
  | 'INSPECTING'
  | 'RELEASED'
  | 'COMPLETED'
  | 'REJECTED'
  | 'HELD'

export interface PageResult<T> {
  content: T[]
  page: number
  size: number
  total: number
  totalPages: number
}

export const STATUS_MAP: Record<DeclarationStatus, { label: string; type: string }> = {
  DRAFT: { label: '草稿', type: 'info' },
  SUBMITTED: { label: '已申报', type: 'warning' },
  ACCEPTED: { label: '已接单', type: '' },
  INSPECTING: { label: '查验中', type: 'warning' },
  RELEASED: { label: '已放行', type: 'success' },
  COMPLETED: { label: '已完结', type: 'success' },
  REJECTED: { label: '已退单', type: 'danger' },
  HELD: { label: '暂扣', type: 'danger' }
}
