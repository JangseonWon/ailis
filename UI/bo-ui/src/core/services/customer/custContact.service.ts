import {
  CustContactCommand,
  CustContactResponse,
  CustContactSearchParam,
} from '@/core/dto/customer/custContact.dto';
import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto';
import { api } from '@hooks/shared/api/useApi';
import { AxiosResponse } from 'axios';

const custContactService = {
  getCustContacts: (
    custMstId: string,
    params: PageParams & CustContactSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<CustContactResponse>>> =>
    api.get(
      `/api/sals/custs/contacts?custMstId=${custMstId}`,
      params,
      headerParams
    ),

  getCustContactDetail: (
    custContactId: number,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CustContactResponse>> =>
    api.get(`/api/sals/custs/contacts/${custContactId}`, undefined, headerParams),

  createCustContact: (
    command: CustContactCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CustContactResponse>> =>
    api.post(`/api/sals/custs/contacts`, command, headerParams),

  deleteCustContact: (
    custContactId: number,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> =>
    api.remove(`/api/sals/custs/contacts/${custContactId}`, headerParams),

  updateCustContact: (
    custContactId: number,
    command: CustContactCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CustContactResponse>> =>
    api.put(`/api/sals/custs/contacts/${custContactId}`, command, headerParams),
};

export default custContactService;
