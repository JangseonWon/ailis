import {AxiosResponse} from "axios";
import {api} from "@hooks/shared/api/useApi";
import {
    TestReferenceByGroup,
    TestReferenceGroupItemReq,
    TestReferenceGroupItemRes,
    TestReferenceGroupReq,
    TestReferenceGroupRes
} from "@/core/dto/tst/testReferenceGroup.dto";
import {HeaderParams} from "@/core/dto/shared/shared.dto";
import {TestReferenceResponse} from "@/core/dto/tst/tstReference.dto";

const testReferenceGroupService = {
    // 검사 참조그룹  그룹 조회
    getGroups: (): Promise<AxiosResponse<TestReferenceGroupRes[]>> => {
        return api.get('/api/tst/bbs/tst-ref-group')
    },

    // 검사 참조그룹 상세 조회
    getGroup: (
        id: string
    ): Promise<AxiosResponse<TestReferenceGroupRes>> => {
        return api.get(`/api/tst/bbs/tst-ref-group/${id}`)
    },

    // 검사 참조그룹 생성
    registerGroup: (
        params: TestReferenceGroupReq
    ):Promise<AxiosResponse<void>> => {
        return api.post('/api/tst/bbs/tst-ref-group', params)
    },

    // 검사 참조그룹 수정
    updateGroup: (
        params: TestReferenceGroupReq,
    ): Promise<AxiosResponse<void>> => {
        return api.put(`/api/tst/bbs/tst-ref-group/${params.refGroupCd}`, params)
    },

    // 검사 참조그룹 삭제
    deleteGroup: (
        id: string
    ): Promise<AxiosResponse<void>> => {
        return api.remove(`/api/tst/bbs/tst-ref-group/${id}`)
    },

    // 검사 참조그룹별 항목 조회
    getGroupItemsByGroup: (
        refGroupCd: string
    ): Promise<AxiosResponse<TestReferenceGroupItemRes[]>> => {
        return api.get(`/api/tst/bbs/tst-ref-group-item`, { refGroupCd: refGroupCd })
    },

    // 검사 참조그룹 항목 생성
    registerGroupItem: (
        params: TestReferenceGroupItemReq
    ): Promise<AxiosResponse<void>> => {
        return api.post('/api/tst/bbs/tst-ref-group-item', params)
    },

    // 검사 참조그룹 항목 삭제
    deleteGroupItem: (
        id: string
    ): Promise<AxiosResponse<void>> => {
        return api.remove(`/api/tst/bbs/tst-ref-group-item/${id}`)
    },

    // 그룹에 포함된 항목 제거한 참조항목 목록 조회
    getReferenceByRefGroupCd: (
        params: TestReferenceByGroup,
    ): Promise<AxiosResponse<TestReferenceResponse[]>> => {
        return api.get(`/api/tst/bbs/tst-ref/group-by`, params)
    }

}

export default testReferenceGroupService