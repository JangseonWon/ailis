import {ColumnProps} from "primereact/column";
import custHistoryService from "@/core/services/customer/custHistory.service";

interface Props {
    updateReason?: string;
}
export const useCustomerHistoryViewDlg = ({ updateReason }: Props) => {

    const historyViewColumns: ColumnProps[] = [
        {
            header: '항목',
            field: 'fieldName',
            style: { width: '120px' },
        },
        {
            header: '변경전',
            field: 'oldValue',
            bodyStyle: { textAlign: 'right' },
        },
        {
            header: '변경후',
            field: 'newValue',
            bodyStyle: { textAlign: 'right' },
        },
        {
            header: '수정 사유',
            field: 'updateReason',
            bodyStyle: { textAlign: 'left', whiteSpace: 'normal', wordBreak: 'break-word' },
        },
    ]

    const fetchDetailHistory = (params: { logId: number }) => {
        if (!params?.logId) {
            return Promise.resolve({ data: [] } as any)
        }
        return custHistoryService.getCustDetailHistory(String(params.logId))
    }

    const fetchAndInjectUpdateReason = async (params: { logId: number }) => {
        const response = await fetchDetailHistory(params);
        if (response.data && Array.isArray(response.data)) {
            const modifiedData = response.data.map((item: any) => ({
                ...item,
                updateReason: updateReason || ''
            }));
            return { ...response, data: modifiedData };
        }
        return response;
    }

    return {
        historyViewColumns,
        fetchDetailHistory: fetchAndInjectUpdateReason
    }
}