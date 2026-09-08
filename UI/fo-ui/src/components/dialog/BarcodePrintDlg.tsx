import type { TstItemListResponse } from '@/core/dto/testRequest.dto'
import type { DlgProps } from '@/types/common.ts'
import JsPDF from 'jspdf'
import generateBarcode from 'jspdf-barcode'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { nanumGothicBase64 } from './nanumGothicBase64'

interface BarcodePrintDlgProps extends DlgProps {
  items: TstItemListResponse[]
}

export default function BarcodePrintDlg({ visible, setVisible, items }: BarcodePrintDlgProps) {
  const { t } = useTranslation('page/TestRequest')
  const [copyCounts, setCopyCounts] = useState<Record<string, number>>({})

  useEffect(() => {
    if (!visible) {
      setCopyCounts({})
    }
  }, [visible])

  const getCount = (id: string) => copyCounts[id] ?? 1

  const handleChangeCount = (id: string, delta: number) => {
    setCopyCounts((prev) => {
      const next = (prev[id] ?? 1) + delta
      return { ...prev, [id]: next > 0 ? next : 1 }
    })
  }

  const formatBarcode = (barcode: string) => {
    return `${barcode.slice(0, 8)}-${barcode.slice(8, 11)}-${barcode.slice(11)}`;
  };

  const formatShortBarcode = (barcode: string) => {
    const datePart = barcode.slice(0, 8);

    const startDate = Date.UTC(2026, 0, 1);
    const currentDate = Date.UTC(
      parseInt(datePart.slice(0, 4)),
      parseInt(datePart.slice(4, 6)) - 1,
      parseInt(datePart.slice(6, 8))
    );
    const dayDifference = Math.floor(
      (currentDate - startDate) / (1000 * 60 * 60 * 24)
    );
    const dayDiffStr = String(dayDifference).padStart(4, '0');
    const remainingPart = barcode.slice(8);
    return `${dayDiffStr}${remainingPart}`;
  }

  const handlePrint = () => {
    const doc = new JsPDF()
    const xStart = 20;
    const yStart = 33;
    const xGap = 66;
    const yGap = 34;
    let currentX = xStart;
    let currentY = yStart;
    let printCount = 0;
    doc.addFileToVFS("NanumGothic.ttf", nanumGothicBase64);
    doc.addFont('NanumGothic.ttf', 'NanumGothic', 'normal');
    doc.setFont('NanumGothic');

    items.forEach((item, index) => {
      const copies = getCount(item.tstItemId);
      const tstReqDt = item.tstReqDt.replace(/-/g, '').slice(0, 8)
      const barcodeRaw = `${tstReqDt}${String(item.tstReqNo)}`
      const barcode = formatBarcode(barcodeRaw)
      const shortBarcode = formatShortBarcode(barcodeRaw)
      const patientName = item.patNm ?? '';
      const sampleType = item.spcmNm ?? '';

      for (let copy = 0; copy < copies; copy++) {
        doc.saveGraphicsState();
        doc.setFontSize(7)
        doc.text(`${shortBarcode}`, currentX + 9, currentY - 5);
        doc.setFontSize(10)
        doc.text(`${barcode}`, currentX, currentY);
        doc.setFontSize(7)
        doc.text(doc.splitTextToSize(`${patientName} [${sampleType}]`, 35), currentX, currentY + 4)
        generateBarcode(doc, shortBarcode, {
          x: currentX-3,
          y: currentY-8,
          fontSize: 35,
          textColor: "black"
        });
        doc.restoreGraphicsState();
        doc.saveGraphicsState();
        doc.setFontSize(7)
        doc.text(`${shortBarcode}`, currentX+9, currentY + yGap - 5);
        doc.setFontSize(10)
        doc.text(`${barcode}`, currentX, currentY + yGap);
        doc.setFontSize(7)
        doc.text(`${patientName} [${sampleType}]`, currentX, currentY + yGap + 3);
        generateBarcode(doc, shortBarcode, {
          x: currentX-3,
          y: currentY + yGap - 8,
          fontSize: 35,
          textColor: "black"
        });
        doc.restoreGraphicsState();
        currentX += xGap;
        printCount++;

        if (printCount % 3 === 0) {
          currentX = xStart;
          currentY += yGap * 2;
        }
        if (printCount % 12 === 0 && (index !== items.length - 1 || copy !== copies - 1)) {
          currentX = xStart;
          currentY = yStart;
          doc.addPage();
        }

      }

    });
    const pdfBlob = doc.output("blob");
    const pdfUrl = URL.createObjectURL(pdfBlob);
    window.open(pdfUrl, "_blank");
  };

  return (
    <Dialog
      header={t('barcode.title')}
      visible={visible}
      style={{ width: '800px' }}
      onHide={() => setVisible(false)}
    >
      <div className='space-y-4'>
        <div className='flex justify-end'>
          <Button onClick={handlePrint}>{t('barcode.print')}</Button>
        </div>
        <table className='w-full border-collapse text-sm'>
          <thead>
            <tr className='border-b' style={{ backgroundColor: '#72B02C' }}>
              <th className='p-2 text-center text-white' style={{ width: '90px' }}>
                {t('barcode.col.copies')}
              </th>
              <th className='p-2 text-center text-white'>{t('col.requestDate')}</th>
              <th className='p-2 text-center text-white'>{t('col.requestNo')}</th>
              <th className='p-2 text-center text-white'>{t('col.patientName')}</th>
              <th className='p-2 text-center text-white'>{t('col.testName')}</th>
              <th className='p-2 text-center text-white'>{t('col.specimenName')}</th>
            </tr>
          </thead>
          <tbody>
            {items.length > 0 ? (
              items.map((item) => (
                <tr key={item.tstItemId} className='border-b'>
                  <td className='p-2'>
                    <div className='flex items-center justify-center gap-2'>
                      <button
                        className='flex h-6 w-6 items-center justify-center rounded-full border'
                        onClick={() => handleChangeCount(item.tstItemId, -1)}
                      >
                        -
                      </button>
                      <span>{getCount(item.tstItemId)}</span>
                      <button
                        className='flex h-6 w-6 items-center justify-center rounded-full border'
                        onClick={() => handleChangeCount(item.tstItemId, 1)}
                      >
                        +
                      </button>
                    </div>
                  </td>
                  <td className='p-2 text-center'>{item.tstReqDt}</td>
                  <td className='p-2 text-center'>{item.tstReqNo}</td>
                  <td className='p-2 text-center'>{item.patNm}</td>
                  <td className='p-2 text-center'>{item.tstNm}</td>
                  <td className='p-2 text-center'>{item.spcmNm}</td>
                </tr>
              ))
            ) : (
              <tr>
                <td colSpan={6} className='p-4 text-center text-gray-500'>
                  {t('barcode.noData')}
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </Dialog>
  )
}
