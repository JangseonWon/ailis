import { HeaderParams } from '@/core/dto/shared/shared.dto'
import {
  MenuCreateCommand,
  MenuDetailResponse,
  MenuTreeNode,
  MenuUpdateCommand,
} from '@/core/dto/system/menu.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const menuService = {
  getMenuTree: (
    params?: undefined,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<MenuTreeNode[]>> =>
    api.get(`/api/base/menus`, undefined, headerParams),

  getMyMenuTree: (
    params?: undefined,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<MenuTreeNode[]>> =>
    api.get(`/api/base/menus/my-menu`, undefined, headerParams),

  getMenuDetail: (
    menuId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<MenuDetailResponse>> =>
    api.get(`/api/base/menus/${menuId}`, undefined, headerParams),

  createMenu: (data: MenuCreateCommand, headerParams?: HeaderParams) =>
    api.post(`/api/base/menus`, data, headerParams),

  updateMenu: (
    menuId: string,
    data: MenuUpdateCommand,
    headerParams?: HeaderParams
  ) => api.put(`/api/base/menus/${menuId}`, data, headerParams),

  deleteMenu: (menuId: string, headerParams?: HeaderParams) =>
    api.remove(`/api/base/menus/${menuId}`, undefined, headerParams),
}

export default menuService
