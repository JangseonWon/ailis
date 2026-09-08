import { RequestResponse } from '@/core/dto/bill/customerBill.dto'
import { customerBillService } from '@/core/services/bill/customerBill.service'
import dayjs from 'dayjs'
import React, { useEffect, useMemo, useState } from 'react'
import { useSearchParams } from 'react-router-dom'

// A4 페이지당 최대 행 수 (Test Item List)
const ROWS_PER_PAGE = 25

// 로고 이미지 (빌드 시 번들링됨)
import logoEn from '@assets/images/common/logo_en.png'

/** 인보이스 스타일 */
const styles = `
  * { margin: 0; padding: 0; box-sizing: border-box; }
  body {
    font-family: Georgia, 'Times New Roman', serif;
    font-size: 11px;
    color: #2d2d3a;
    background: #c5ccd6;
    -webkit-print-color-adjust: exact;
    print-color-adjust: exact;
  }
  .page {
    width: 210mm;
    min-height: 297mm;
    margin: 10mm auto;
    background: #fff;
    box-shadow: 0 4px 24px rgba(0,0,0,0.15);
    position: relative;
    overflow: hidden;
  }
  @media print {
    body { background: #fff; }
    .page { margin: 0; box-shadow: none; page-break-after: always; }
    .page:last-child { page-break-after: auto; }
    .no-print { display: none !important; }
  }
  @page { size: A4; margin: 0; }

  .top-border {
    height: 8px;
    background: #fff;
    border-top: 3px solid #1b365d;
    border-bottom: 1px solid #b8960c;
  }
  .page-inner { padding: 14mm 24mm 12mm 24mm; }

  /* Header */
  .header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-bottom: 16px;
    border-bottom: 1px solid #d4d8de;
    margin-bottom: 20px;
  }
  .header-left { display: flex; align-items: center; gap: 14px; }
  .header-left img { height: 32px; }
  .header-left .company-info {
    border-left: 1px solid #d4d8de;
    padding-left: 14px;
  }
  .header-left .company-info .name {
    font-size: 11px; font-weight: bold; color: #1b365d;
    font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
    letter-spacing: 0.5px;
  }
  .header-left .company-info .addr {
    font-size: 8.5px; color: #7a8599; line-height: 1.4;
    font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
  }
  .header-right { text-align: right; }
  .header-right .doc-type {
    font-size: 11px; font-weight: bold; color: #1b365d;
    letter-spacing: 6px; text-transform: uppercase;
    font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
  }

  /* Ornamental */
  .orn-line { display: flex; align-items: center; gap: 12px; margin-bottom: 20px; }
  .orn-line .line { flex: 1; height: 1px; background: #d4d8de; }
  .orn-line .diamond { width: 6px; height: 6px; background: #b8960c; transform: rotate(45deg); }

  /* Invoice Title */
  .inv-title-area { text-align: center; margin-bottom: 24px; }
  .inv-title-area h1 {
    font-size: 30px; font-weight: normal; color: #1b365d;
    letter-spacing: 8px; margin-bottom: 4px;
  }
  .inv-title-area .period { font-size: 13px; color: #7a8599; font-style: italic; }

  /* Info Columns */
  .info-columns { display: grid; grid-template-columns: 1fr 1fr; gap: 40px; margin-bottom: 24px; }
  .info-col .col-label {
    font-size: 9px; font-weight: bold; letter-spacing: 2px;
    text-transform: uppercase; color: #b8960c; margin-bottom: 10px;
    padding-bottom: 4px; border-bottom: 1px solid #edeae0;
    font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
  }
  .info-col .client-name { font-size: 15px; font-weight: bold; color: #1b365d; margin-bottom: 4px; }
  .info-col .client-addr { font-size: 10px; color: #5a6577; line-height: 1.6; }
  .detail-grid {
    display: grid; grid-template-columns: 110px 1fr; row-gap: 5px;
    font-size: 10.5px; font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
  }
  .detail-grid dt { color: #7a8599; font-weight: 600; }
  .detail-grid dd { color: #1b365d; font-weight: 600; }

  /* Table */
  .inv-table {
    width: 100%; border-collapse: collapse; font-size: 11px;
    font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
  }
  .inv-table thead th {
    background: #1b365d; color: #fff; padding: 9px 14px;
    font-weight: 600; font-size: 10px; letter-spacing: 0.5px; border: none;
  }
  .inv-table thead th:first-child { border-radius: 3px 0 0 0; }
  .inv-table thead th:last-child { border-radius: 0 3px 0 0; }
  .inv-table tbody td { padding: 8px 14px; border-bottom: 1px solid #e8eaed; color: #2d2d3a; }
  .inv-table tbody tr:last-child td { border-bottom: 2px solid #1b365d; }
  .text-right { text-align: right; }
  .text-center { text-align: center; }

  /* Total */
  .total-area { display: flex; justify-content: flex-end; margin-top: 2px; margin-bottom: 28px; }
  .total-inner { min-width: 260px; border: 2px solid #1b365d; border-top: none; border-radius: 0 0 3px 3px; overflow: hidden; }
  .total-inner .sub-row {
    display: flex; justify-content: space-between; padding: 5px 16px;
    font-size: 10px; color: #7a8599; background: #f7f8fa;
    font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
  }
  .total-inner .grand-row {
    display: flex; justify-content: space-between; align-items: baseline;
    padding: 10px 16px; background: #1b365d;
  }
  .grand-row .label {
    font-size: 10px; color: #a0b0cc; text-transform: uppercase;
    letter-spacing: 2px; font-weight: 600;
    font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
  }
  .grand-row .amount { font-size: 22px; font-weight: 700; color: #fff; font-family: Georgia, serif; }
  .grand-row .currency {
    font-size: 11px; color: #b8960c; margin-left: 6px;
    font-family: 'Segoe UI', Helvetica, Arial, sans-serif; font-weight: 600;
  }

  /* Payment */
  .payment-section {
    display: grid; grid-template-columns: 1fr 1px 1fr; gap: 0;
    margin-bottom: 20px; border: 1px solid #e0e2e6; border-radius: 4px; overflow: hidden;
  }
  .pay-col { padding: 14px 18px; }
  .pay-divider { background: #e0e2e6; }
  .pay-col .pay-title {
    font-size: 9px; font-weight: bold; letter-spacing: 1.5px;
    text-transform: uppercase; color: #1b365d; margin-bottom: 8px;
    font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
  }
  .pay-col p, .pay-col li {
    font-size: 9.5px; line-height: 1.7; color: #5a6577;
    font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
  }
  .pay-col ul { list-style: none; }
  .pay-col .b { font-weight: 600; color: #2d2d3a; }

  /* Footer */
  .page-footer { position: absolute; bottom: 0; left: 0; right: 0; }
  .footer-inner {
    display: flex; justify-content: space-between; align-items: center;
    padding: 8px 24mm; font-size: 8px; color: #7a8599;
    font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
    border-top: 1px solid #d4d8de;
  }
  .footer-inner .cap-badge {
    padding: 2px 8px; border: 1px solid #b8960c; border-radius: 2px;
    font-size: 7.5px; color: #b8960c; letter-spacing: 1px; font-weight: 700;
  }
  .footer-bottom {
    height: 4px;
    background: linear-gradient(90deg, #1b365d, #1b365d 70%, #b8960c 70%, #b8960c);
  }

  /* Page 2 */
  .p2-header {
    display: flex; justify-content: space-between; align-items: flex-end;
    margin-bottom: 6px; padding-bottom: 12px; border-bottom: 2px solid #1b365d;
  }
  .p2-header .left h1 { font-size: 22px; font-weight: normal; color: #1b365d; letter-spacing: 3px; }
  .p2-header .left .sub { font-size: 11px; color: #7a8599; font-style: italic; margin-top: 2px; }
  .p2-header .right { text-align: right; font-family: 'Segoe UI', Helvetica, Arial, sans-serif; }
  .p2-header .right .client-label {
    font-size: 8px; text-transform: uppercase; letter-spacing: 1.5px;
    color: #b8960c; font-weight: 700;
  }
  .p2-header .right .client-name { font-size: 14px; font-weight: 700; color: #1b365d; }

  .inv-table.detail thead th { font-size: 9px; padding: 7px 8px; }
  .inv-table.detail tbody td { padding: 5px 8px; font-size: 10px; }
  .inv-table.detail tbody tr:nth-child(even) { background: #fafbfc; }
  .inv-table.detail tbody tr:last-child td { border-bottom: 2px solid #1b365d; }

  .cell-dateid {
    font-size: 9.5px; white-space: nowrap;
    font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
  }
  .cell-dateid .sep { color: #c0c4cc; margin: 0 4px; }
  .rn { color: #7a8599; font-size: 9px; }

  .detail-total-area { display: flex; justify-content: flex-end; margin-top: 2px; }
  .detail-total-box {
    display: flex; align-items: baseline; gap: 20px; padding: 10px 20px;
    background: #1b365d; border-radius: 0 0 3px 3px; min-width: 220px;
    justify-content: flex-end;
  }
  .detail-total-box .dt-label {
    font-size: 9px; color: #a0b0cc; text-transform: uppercase;
    letter-spacing: 2px; font-weight: 600;
    font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
  }
  .detail-total-box .dt-amount { font-size: 18px; font-weight: 700; color: #fff; }
  .detail-total-box .dt-currency {
    font-size: 10px; color: #b8960c; margin-left: 4px; font-weight: 600;
    font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
  }

  .print-btn-wrap { text-align: center; margin: 16px 0; }
  .print-btn-wrap button {
    padding: 10px 32px; font-size: 13px; font-weight: 600;
    font-family: Georgia, serif; background: #1b365d; color: #fff;
    border: 1px solid #b8960c; border-radius: 3px; cursor: pointer;
    letter-spacing: 2px;
  }
  .print-btn-wrap button:hover { background: #142a4a; }
`

/** Test Item 요약 (Page 1용) */
interface TestItemSummary {
  tstNm: string
  qty: number
  unitPrice: number
  amount: number
}

function OverseasInvoicePrint() {
  const [searchParams] = useSearchParams()
  const [requestData, setRequestData] = useState<RequestResponse[]>([])
  const [loading, setLoading] = useState(true)

  // URL params
  const custCds = searchParams.get('custCd')?.split('_') ?? []
  const startDt = searchParams.get('startDt') ?? ''
  const endDt = searchParams.get('endDt') ?? ''
  const closingCd = searchParams.get('closingCd') ?? ''
  const tstReqDivCd = searchParams.get('tstReqDivCd') ?? ''
  const crcyCd = searchParams.get('crcyCd') ?? ''

  useEffect(() => {
    if (custCds.length === 0) return
    const fetchData = async () => {
      try {
        const response = await customerBillService.getRequestListAll({
          custCd: custCds[0],
          startDt,
          endDt,
          closingCd: closingCd || undefined,
          tstReqDivCd: tstReqDivCd || undefined,
          crcyCd: crcyCd || undefined,
          includeCancelled: true,
        })
        setRequestData(response.data)
      } catch (e) {
        console.error('Invoice data fetch failed:', e)
      } finally {
        setLoading(false)
      }
    }
    fetchData()
  }, [])

  // 통화코드 표시명
  const currencyDisplay = useMemo(() => {
    const cd = requestData[0]?.crcyCd ?? crcyCd
    const map: Record<string, string> = {
      CRCY_USD: 'USD',
      CRCY_EUR: 'EUR',
      CRCY_JPY: 'JPY',
      CRCY_KRW: 'KRW',
    }
    return map[cd] ?? cd?.replace('CRCY_', '') ?? 'USD'
  }, [requestData, crcyCd])

  // 거래처명
  const custNm = requestData[0]?.custNm ?? ''

  // Invoice Date (해당월 말일)
  const invoiceDate = useMemo(() => {
    const end = dayjs(endDt)
    return end.endOf('month')
  }, [endDt])

  const invoiceDateDisplay = invoiceDate.format('DD-MMM-YYYY')
  const periodDisplay = invoiceDate.format('MMMM, YYYY')

  // Invoice No: GCG-INT- + custCd + yyMM
  const invoiceNo = useMemo(() => {
    const custCd = custCds[0] ?? ''
    const yyMM = invoiceDate.format('YYMM')
    return `GCG-INT-${custCd}-${yyMM}`
  }, [custCds, invoiceDate])

  // Test Item 요약 (Page 1)
  const testItemSummary: TestItemSummary[] = useMemo(() => {
    const map = new Map<string, TestItemSummary>()
    requestData.forEach(row => {
      const key = row.tstNm ?? row.tstCd
      const existing = map.get(key)
      if (existing) {
        existing.qty += 1
        existing.amount += row.demandCharge
      } else {
        map.set(key, {
          tstNm: key,
          qty: 1,
          unitPrice: row.demandCharge,
          amount: row.demandCharge,
        })
      }
    })
    return Array.from(map.values())
  }, [requestData])

  const totalAmount = useMemo(
    () => requestData.reduce((sum, r) => sum + r.demandCharge, 0),
    [requestData]
  )

  // Page 2+ 페이지 분할
  const detailPages = useMemo(() => {
    const pages: RequestResponse[][] = []
    for (let i = 0; i < requestData.length; i += ROWS_PER_PAGE) {
      pages.push(requestData.slice(i, i + ROWS_PER_PAGE))
    }
    return pages.length > 0 ? pages : [[]]
  }, [requestData])

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '100px', fontSize: '16px', color: '#7a8599' }}>
        Loading...
      </div>
    )
  }

  return (
    <>
      <style dangerouslySetInnerHTML={{ __html: styles }} />

      {/* Print Button */}
      <div className="print-btn-wrap no-print">
        <button onClick={() => window.print()}>PRINT</button>
      </div>

      {/* ==================== PAGE 1: INVOICE ==================== */}
      <div className="page">
        <div className="top-border" />
        <div className="page-inner">
          {/* Header */}
          <div className="header">
            <div className="header-left">
              <img src={logoEn} alt="GC Genome" />
              <div className="company-info">
                <div className="name">GC Genome Corporation</div>
                <div className="addr">
                  107, Ihyeonro 30beon-gil, Giheung-gu,
                  <br />
                  Yongin-Si, Gyeonggi-do, Republic of Korea
                </div>
              </div>
            </div>
            <div className="header-right">
              <div className="doc-type">Invoice</div>
            </div>
          </div>

          {/* Ornamental Divider */}
          <div className="orn-line">
            <div className="line" />
            <div className="diamond" />
            <div className="line" />
          </div>

          {/* Invoice Title */}
          <div className="inv-title-area">
            <h1>INVOICE</h1>
            <div className="period">{periodDisplay}</div>
          </div>

          {/* Info Columns */}
          <div className="info-columns">
            <div className="info-col">
              <div className="col-label">Bill To</div>
              <div className="client-name">{custNm}</div>
              <div className="client-addr">
                {/* 주소는 추후 scs_cust_mst에서 가져올 예정 */}
              </div>
            </div>
            <div className="info-col">
              <div className="col-label">Invoice Details</div>
              <dl className="detail-grid">
                <dt>Invoice No.</dt>
                <dd>{invoiceNo}</dd>
                <dt>Client Code</dt>
                <dd>{custCds[0]}</dd>
                <dt>Invoice Date</dt>
                <dd>{invoiceDateDisplay}</dd>
                <dt>Due Date</dt>
                <dd>{/* Due Date - 장선님 협의 후 구현 */}</dd>
              </dl>
            </div>
          </div>

          {/* Summary Table */}
          <table className="inv-table">
            <thead>
              <tr>
                <th className="text-left" style={{ width: '48%' }}>
                  Test Item
                </th>
                <th style={{ width: '10%' }}>Q'ty</th>
                <th className="text-right" style={{ width: '18%' }}>
                  Unit Price
                </th>
                <th className="text-right" style={{ width: '18%' }}>
                  Amount
                </th>
              </tr>
            </thead>
            <tbody>
              {testItemSummary.map((item, idx) => (
                <tr key={idx}>
                  <td>{item.tstNm}</td>
                  <td className="text-center">{item.qty}</td>
                  <td className="text-right">
                    {item.unitPrice.toLocaleString()}
                  </td>
                  <td className="text-right">
                    {item.amount.toLocaleString()}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>

          {/* Total */}
          <div className="total-area">
            <div className="total-inner">
              <div className="sub-row">
                <span>Items</span>
                <span>
                  {testItemSummary.length} types &middot;{' '}
                  {requestData.length} tests
                </span>
              </div>
              <div className="grand-row">
                <span className="label">Total Amount</span>
                <span>
                  <span className="amount">
                    {totalAmount.toLocaleString()}
                  </span>
                  <span className="currency">{currencyDisplay}</span>
                </span>
              </div>
            </div>
          </div>

          {/* Payment */}
          <div className="payment-section">
            <div className="pay-col">
              <div className="pay-title">Payment Reference</div>
              <p>
                When making payments, please quote our{' '}
                <span className="b">Invoice No.</span>
              </p>
              <p style={{ marginTop: '4px' }}>
                <strong>
                  The remitter's name must match the company name or the
                  registered representative's name shown on the business
                  registration certificate.
                </strong>
              </p>
            </div>
            <div className="pay-divider" />
            <div className="pay-col">
              <div className="pay-title">Bank Transfer</div>
              <ul>
                <li>
                  <span className="b">Beneficiary:</span> Green Cross Genome
                  Corp.
                </li>
                <li>
                  <span className="b">Account No.:</span> 390-910001-62638
                </li>
                <li>
                  <span className="b">Bank:</span> KEB (Korea Exchange Bank)
                  Hana Bank
                </li>
                <li>
                  <span className="b">SWIFT:</span> KOEXKRSE
                </li>
                <li
                  style={{
                    fontSize: '8.5px',
                    color: '#94a0b0',
                    marginTop: '3px',
                  }}
                >
                  95, Guseong-ro, Giheung-gu, Yongin-si, Gyeonggi-do, Republic
                  of Korea
                </li>
              </ul>
            </div>
          </div>
        </div>

        {/* Footer */}
        <div className="page-footer">
          <div className="footer-inner">
            <span>accountgcg@gccorp.com &nbsp;&middot;&nbsp; gc-genome.com</span>
            <span className="cap-badge">CAP ACCREDITED</span>
          </div>
          <div className="footer-bottom" />
        </div>
      </div>

      {/* ==================== PAGE 2+: TEST ITEM LIST ==================== */}
      {detailPages.map((pageRows, pageIdx) => {
        const isLastPage = pageIdx === detailPages.length - 1
        const globalOffset = pageIdx * ROWS_PER_PAGE

        return (
          <div className="page" key={pageIdx}>
            <div className="top-border" />
            <div className="page-inner">
              {/* Header */}
              <div className="p2-header">
                <div className="left">
                  <h1>Test Item List</h1>
                  <div className="sub">
                    {startDt} ~ {endDt}
                  </div>
                </div>
                <div className="right">
                  <div className="client-label">Client</div>
                  <div className="client-name">{custNm}</div>
                </div>
              </div>

              {/* Ornamental Divider */}
              <div className="orn-line" style={{ marginTop: '10px' }}>
                <div className="line" />
                <div className="diamond" />
                <div className="line" />
              </div>

              {/* Detail Table */}
              <table className="inv-table detail">
                <thead>
                  <tr>
                    <th style={{ width: '4%' }}>No</th>
                    <th style={{ width: '24%' }}>Date / Patient ID</th>
                    <th>Patient Name</th>
                    <th style={{ width: '7%' }}>Code</th>
                    <th>Test Item</th>
                    <th className="text-right" style={{ width: '9%' }}>
                      Price
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {pageRows.map((row, idx) => {
                    const rowNum = globalOffset + idx + 1
                    const barcode = `${row.tstReqDt?.replace(/-/g, '')}-${row.tstReqNo}`
                    return (
                      <tr key={idx}>
                        <td className="text-center">
                          <span className="rn">{rowNum}</span>
                        </td>
                        <td className="cell-dateid">
                          {row.tstReqDt}
                          <span className="sep">&middot;</span>
                          {barcode}
                        </td>
                        <td>{row.patNm}</td>
                        <td className="text-center">{row.tstCd}</td>
                        <td>{row.tstNm}</td>
                        <td className="text-right">
                          {row.demandCharge.toLocaleString()}
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>

              {/* Total - 마지막 페이지에만 */}
              {isLastPage && (
                <div className="detail-total-area">
                  <div className="detail-total-box">
                    <span className="dt-label">Total</span>
                    <span>
                      <span className="dt-amount">
                        {totalAmount.toLocaleString()}
                      </span>
                      <span className="dt-currency">{currencyDisplay}</span>
                    </span>
                  </div>
                </div>
              )}
            </div>

            {/* Footer */}
            <div className="page-footer">
              <div className="footer-inner">
                <span>
                  accountgcg@gccorp.com &nbsp;&middot;&nbsp; gc-genome.com
                </span>
                <span className="cap-badge">CAP ACCREDITED</span>
              </div>
              <div className="footer-bottom" />
            </div>
          </div>
        )
      })}
    </>
  )
}

export default OverseasInvoicePrint
