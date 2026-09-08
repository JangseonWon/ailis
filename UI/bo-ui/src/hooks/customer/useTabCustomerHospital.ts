import {CustResponse} from '@/core/dto/customer/customer.dto'
import {useCallback, useEffect, useState} from "react";
import hospitalService from "@/core/services/customer/hospital.service";
import {
    HospitalDetailResponse,
    HospitalDeviceResponse,
    HospitalMediSbjtResponse
} from "@/core/dto/customer/hospital.dto";
import {ColumnProps} from "primereact/column";
import {cstmClmnRowIndex} from "@components/shared/datatable/customTemplate";
import dayjs from "dayjs";
import { useSystemCode } from '@hooks/shared/useSystemCode'

interface UseTabCustomerHospitalProps {
    customerData: CustResponse | null
}

export const useTabCustomerHospital = ({ customerData }: UseTabCustomerHospitalProps) => {
    const careInstId = customerData?.careInstId || ''

    const { getSystemCodeName } = useSystemCode(['ASRT'])

    const [hospitalDetail, setHospitalDetail] = useState<HospitalDetailResponse>();
    const [hospitalMediSbjt, setHospitalMediSbjt] = useState<HospitalMediSbjtResponse>();
    const [hospitalDevice, setHospitalDevice] = useState<HospitalDeviceResponse>();

    const [error, setError] = useState<string | null>(null);

    const fetchHospitalDetail = useCallback(async () => {
        if (!careInstId) return
        setError(null)
        try {
            const response = await hospitalService.getHospitalDetail(careInstId)

            if (response) {
                setHospitalDetail(response.data);
            } else {
                setHospitalDetail(undefined);
            }
        } catch (err: any) {
            setError(err.message)
            setHospitalDetail(undefined);
        }
    }, [careInstId]);

    const fetchHospitalMediSbjt = useCallback(async () => {
        if (!careInstId) return
        setError(null)
        try {
            const response = await hospitalService.getHospitalMediSbjt(careInstId)

            if (response) {
                setHospitalMediSbjt(response.data);
            } else {
                setHospitalMediSbjt(undefined);
            }
        } catch (err: any) {
            setError(err.message)
            setHospitalMediSbjt(undefined);
        }
    }, [careInstId]);

    const fetchHospitalDevice = useCallback(async () => {
        if (!careInstId) return
        setError(null)
        try {
            const response = await hospitalService.getHospitalDevice(careInstId)

            if (response) {
                setHospitalDevice(response.data);
            } else {
                setHospitalDevice(undefined);
            }
        } catch (err: any) {
            setError(err.message)
            setHospitalDevice(undefined);
        }
    }, [careInstId]);

    useEffect(() => {
        if (careInstId) {
            fetchHospitalDetail()
            fetchHospitalMediSbjt()
            fetchHospitalDevice()
        }
    }, [careInstId])

    const hospitalDeviceColumn: ColumnProps[] = [
        {
            header: 'NO',
            style: { width: '40px' },
            body: cstmClmnRowIndex,
        },
        {
            header: '장비코드',
            field: 'deviceCd',
            style: { width: '200px' },
        },
        {
            header: '장비명',
            field: 'deviceNm',
            bodyStyle: { textAlign: 'left' },
        },
        {
            header: '장비수',
            field: 'deviceCnt',
            style: { width: '120px' },
        },
        {
            header: '등록일시',
            field: 'updateDtime',
            style: { width: '160px' },
            body: (row: any) =>
              row.updateDtime ? dayjs(row.updateDtime).format('YYYY-MM-DD HH:mm:ss') : '-',
        },
        {
            header: '비고',
            field: 'columns05',
            style: { width: '300px' },
            bodyStyle: { textAlign: 'left' },
        },
    ]

    const hospitalMediSbjtColumn: ColumnProps[] = [
        {
            header: 'NO',
            style: { width: '40px' },
            body: cstmClmnRowIndex,
        },
        {
            header: '진료과목코드',
            field: 'mediSbjtCd',
            style: { width: '200px' },
        },
        {
            header: '진료과목명',
            field: 'mediSbjtNm',
            bodyStyle: { textAlign: 'left' },
        },
        {
            header: '전문의 수',
            field: 'mediSbjtMdspCnt',
            style: { width: '160px' },
        },
        {
            header: '선택진료 의사 수',
            field: 'selcareDrCnt',
            style: { width: '120px' },
        },
        {
            header: '등록일시',
            field: 'updateDtime',
            style: { width: '160px' },
            body: (row: any) =>
              row.updateDtime ? dayjs(row.updateDtime).format('YYYY-MM-DD HH:mm:ss') : '-',
        },
        {
            header: '비고',
            field: 'columns06',
            style: { width: '300px' },
            bodyStyle: { textAlign: 'left' },
        },
    ]

    return {
        hospitalDetail,
        hospitalMediSbjt,
        hospitalDevice,
        error,
        hospitalDeviceColumn,
        hospitalMediSbjtColumn,
        getSystemCodeName,
    }
}