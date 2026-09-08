import { RoleResponse } from '@/core/dto/system/role.dto'
import {
  ApiDataTable,
  FormCheckboxGroups,
  PageContent,
  PageTitle,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { useRoleManagement } from '@hooks/system/role/useRoleManagement'
import { useAuthUserStore } from '@store/useAuthUserStore'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { Dropdown } from 'primereact/dropdown'
import React, { useCallback, useEffect, useMemo, useState } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '역할별 권한 설정'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()
  const { roles, setRoles, codes, addRole, handleSave, fetchAll } =
    useRoleManagement()
  const { hasAnyAuthorities } = useAuthUserStore()
  const [selectedRoleCd, setSelectedRoleCd] = useState<string | null>(null)

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
    fetchAll()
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

  const unmappedRoleOptions = useMemo(() => {
    if (!codes.RO) return []
    const mappedRoleCds = new Set(roles.map(role => role.roleCd))
    return codes.RO.filter(code => !mappedRoleCds.has(code.cd)).map(code => ({
      label: code.cdNm,
      value: code.cd,
    }))
  }, [codes, roles])

  const handlePermissionChange = useCallback(
    (newAuthCdList: string[], roleCd: string) => {
      setRoles(currentRoles =>
        currentRoles.map(role =>
          role.roleCd === roleCd ? { ...role, authCdList: newAuthCdList } : role
        )
      )
    },
    [setRoles]
  )

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '역할',
        field: 'roleCd',
        style: { minWidth: '300px', width: '300px' },
        bodyStyle: { textAlign: 'left', paddingLeft: '10px' },
        bodyClassName: 'bg-layout-bg',
        body: (rowData: RoleResponse) => {
          const roleNm = roleNameMap.get(rowData.roleCd) || rowData.roleCd
          return rowData.roleAuthMpgId ? roleNm : `${roleNm} (미저장)`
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
          <div className='mb-2 flex items-center justify-end gap-2'>
            <Dropdown
              className='w-64'
              disabled={!hasAnyAuthorities(['AU_SMM'])}
              emptyMessage='추가할 수 있는 역할이 없습니다'
              options={unmappedRoleOptions}
              placeholder='역할 행 추가 (미매핑 역할 선택)'
              value={selectedRoleCd}
              onChange={e => setSelectedRoleCd(e.value)}
            />
            {selectedRoleCd && (
              <Button
                outlined
                severity='secondary'
                onClick={() => {
                  addRole(selectedRoleCd)
                  setSelectedRoleCd(null)
                }}
              >
                추가
              </Button>
            )}
          </div>
          {/* ApiDataTable s */}
          <ApiDataTable
            dataKey='roleCd' // 신규 행은 roleAuthMpgId가 없으므로 유니크한 역할코드로 식별
            apiData={roles}
            columns={dtColumns}
            emptyMessage={customEmptyMessageThin()}
            title='관리자 역할별 권한 설정'
            topBtns={[
              {
                key: 'save',
                action: () => handleSave(roles),
                authorities: ['AU_SMM'],
              },
            ]}
            isHideTotal
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
