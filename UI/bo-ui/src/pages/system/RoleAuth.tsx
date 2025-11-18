import { RoleResponse } from '@/core/dto/system/role.dto'
import {
  ApiDataTable,
  FormCheckboxGroups,
  PageContent,
  PageTitle,
} from '@components/index'
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import { useRoleManagement } from '@hooks/system/role/useRoleManagement'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useCallback, useEffect, useMemo } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '역할별 권한 설정'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()
  const { roles, setRoles, codes, handleSave } = useRoleManagement()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const { roleNameMap, permissionOptions } = useMemo(() => {
    const roleNameMap = new Map<string, string>()
    if (codes.RO) {
      codes.RO.forEach(code => {
        roleNameMap.set(code.cd, code.cdNm)
      })
    }

    const permissionOptions = codes.AU
      ? codes.AU.map(p => ({
          txt: p.cdNm,
          val: p.cd,
        }))
      : []

    return { roleNameMap, permissionOptions }
  }, [codes])

  const handlePermissionChange = useCallback((newAuthCdList: string[], roleCd: string) => {
    setRoles(currentRoles =>
      currentRoles.map((role) =>
        role.roleCd === roleCd ? { ...role, authCdList: newAuthCdList } : role
      )
    )
  }, [setRoles])

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '역할',
        field: 'roleCd',
        style: { minWidth: '300px', width: '300px' },
        bodyStyle: { textAlign: 'left', paddingLeft: '10px' },
        bodyClassName: 'bg-layout-bg',
        body: (rowData: RoleResponse) => {
          return roleNameMap.get(rowData.roleCd) || rowData.roleCd
        },
      },
      {
        header: '권한',
        field: 'authCdList',
        bodyStyle: { textAlign: 'left', padding: '25px 0px' },
        body: (rowData: RoleResponse) => (
          <FormCheckboxGroups
            key={rowData.roleCd} // Add key prop for stable identity
            id={`role-auth-${rowData.roleCd}`}
            inputData={permissionOptions}
            value={rowData.authCdList}
            onChange={e => handlePermissionChange(e.value, rowData.roleCd)}
            isFnAll
            isGrid
          />
        ),
      },
    ],
    [roleNameMap, permissionOptions, handlePermissionChange]
  )

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTable
            dataKey="roleAuthMpgId" // Add dataKey for unique row identification
            apiData={roles}
            columns={dtColumns}
            emptyMessage={customEmptyMessage()}
            title='관리자 역할별 권한 설정'
            topBtns={[{ key: 'save', action: () => handleSave(roles) }]}
            isHideTotal
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
