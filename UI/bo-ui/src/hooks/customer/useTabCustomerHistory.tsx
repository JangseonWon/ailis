import {CustResponse} from '@/core/dto/customer/customer.dto'
import React from "react";
import {ColumnProps} from "primereact/column";
import {cstmClmnRowIndex} from "@components/shared/datatable/customTemplate";
import custHistoryService from "@/core/services/customer/custHistory.service";
import {Button} from "primereact/button";
import useDialog from "@hooks/shared/useDialog";
import {DialogType} from "@enums/shared/common.enums";
import dayjs from "dayjs";
import {CustomerHistoryResponse} from "@/core/dto/customer/customerHistory.dto";

interface UseTabCustomerContractProps {
    customerData: CustResponse | null
    onUpdateSuccess?: () => void
}

export const useTabCustomerHistory = ({ customerData }: UseTabCustomerContractProps) => {
    const custMstId = customerData?.custMstId || ''
    const CustomerHistoryViewDlg = useDialog(DialogType.CustomerHistoryViewDlg)

    const historyColumns: ColumnProps[] = [
        {
            header: 'NO',
            style: { width: '36px' },
            body: cstmClmnRowIndex,
        },
        {
            header: '수정일시',
            field: 'editAt',
            style: { width: '160px' },
            body: (rowData: CustomerHistoryResponse) => {
                if (rowData.editAt) {
                    return dayjs(rowData.editAt).format('YYYY-MM-DD HH:mm:ss')
                }
                return ''
            },
        },
        {
            header: '수정자',
            field: 'editBy',
            style: { width: '120px' },
        },
        {
            header: '수정사유',
            field: 'updateReason',
            style: { width: '300px' },
            bodyStyle: { textAlign: 'left' },
            className: 'truncate',
        },
        {
            header: '수정항목 및 내용',
            field: 'editContents',
            style: { width: '900px' },
            bodyStyle: { textAlign: 'left' },
            className: 'truncate',
        },
        {
            header: '',
            field: 'button',
            style: { width: '60px' },
            bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
            body: (rowData: CustomerHistoryResponse) => (
                <div className='flex items-center gap-[8px]'>
                    <Button
                        severity='danger'
                        outlined
                        onClick={() => CustomerHistoryViewDlg.openDialog({ data: rowData })}
                    >
                        상세
                    </Button>
                </div>
            ),
        },
    ]

    return {
        custHistoryService,
        historyColumns,
        searchParam: { custMstId }
    }
}