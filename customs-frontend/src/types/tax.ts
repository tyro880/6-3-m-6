export interface TaxCalculationResult {
  id: string
  goodsId: string
  hsCode: string
  originCountry: string
  destinationCountry: string
  goodsValue: number
  goodsCurrency: string
  exchangeRate: number
  goodsValueCny: number
  mfnDutyRate: number
  rcepApplicable: boolean
  appliedDutyRate: number
  dutyAmount: number
  vatRate: number
  vatAmount: number
  consumptionTaxRate: number
  consumptionTaxAmount: number
  totalTax: number
  calculationDate: string
  rcepRuleId?: string
  createdAt: string
}

export interface RcepRule {
  id: string
  hsCodePrefix: string
  originCountry: string
  destinationCountry: string
  preferentialRate: number
  mfnRate?: number
  ruleOfOrigin?: string
  effectiveDate: string
  expiryDate?: string
  rcepAnnex?: string
  isActive: boolean
}

export interface RcepRuleForm {
  hsCodePrefix: string
  originCountry: string
  destinationCountry: string
  preferentialRate: number
  mfnRate?: number
  ruleOfOrigin?: string
  effectiveDate: string
  expiryDate?: string
  rcepAnnex?: string
  isActive: boolean
}

export interface RcepEligibility {
  eligible: boolean
  hsCode: string
  originCountry: string
  preferentialRate: number
  ruleOfOrigin: string
}
