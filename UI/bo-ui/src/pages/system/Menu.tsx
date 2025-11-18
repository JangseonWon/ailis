// ID - COMM_MENU
import { MenuDetailResponse, MenuTreeNode } from '@/core/dto/system/menu.dto'
import { useMenuManagement } from '@/hooks/system/menu/useMenuManagement'
import {
  Form,
  FormBtns,
  FormField,
  FormRow,
  FormText,
  PageContent,
  PageSubTitle,
  PageTitle,
} from '@components/index'
import ApiTreeV2 from '@components/shared/tree/ApiTreeV2'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { TreeNode } from 'primereact/treenode'
import React from 'react'

function Page() {
  const pageTitle = '메뉴관리'
  const {
    selectedMenu,
    refreshKey,
    btnsList,
    menuService,
    selectMenu,
    convertToTreeObj,
    handleTreeLoaded,
    getSystemCodeName,
    expandedKeys,
    setExpandedKeys,
  } = useMenuManagement()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          <div className='w-full gap-x-8 md:grid md:grid-cols-[300px_minmax(300px,1fr)]'>
            {/* treeArea s */}
            <div className='flex h-full flex-col space-y-4'>
              <div className='flex h-[28px] w-full items-end justify-between'>
                <div className='flex gap-4'>
                  <PageSubTitle>메뉴구조</PageSubTitle>
                </div>
              </div>
              <div>
                <ApiTreeV2<undefined, MenuTreeNode>
                  api={menuService.getMenuTree}
                  converter={convertToTreeObj}
                  onSuccess={handleTreeLoaded}
                  onNodeClick={selectMenu}
                  refreshTrigger={refreshKey}
                  selectedNodeKey={selectedMenu?.menuId}
                  params={undefined}
                  expandedKeys={expandedKeys}
                  className='md:min-h-[600px]'
                  onExpandedKeysChange={setExpandedKeys}
                />
              </div>
            </div>
            {/* treeArea e */}

            {/* FormArea s */}
            <div className='space-y-4'>
              <div className='flex h-[28px] w-full items-end justify-between'>
                <div className='flex gap-4'>
                  <PageSubTitle>메뉴 상세</PageSubTitle>
                </div>
                <FormBtns btnsList={btnsList} />
              </div>
              <Form>
                <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
                  <FormField label='메뉴번호'>
                    <FormText>{selectedMenu?.menuId}</FormText>
                  </FormField>
                  <FormField label='메뉴명'>
                    <FormText>{selectedMenu?.menuNm}</FormText>
                  </FormField>
                  <FormField label='리소스'>
                    <FormText>{selectedMenu?.resourcePath}</FormText>
                  </FormField>
                  <FormField label='메뉴아이콘'>
                    <FormText>{selectedMenu?.menuIcon}</FormText>
                  </FormField>
                  <FormField label='사용권한'>
                    <FormText>
                      {getSystemCodeName('AU', selectedMenu?.authCd)}
                    </FormText>
                  </FormField>
                  <FormField label='메뉴설명'>
                    <FormText>{selectedMenu?.menuDesc}</FormText>
                  </FormField>
                </FormRow>
              </Form>
              {/* FormArea e */}
            </div>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
