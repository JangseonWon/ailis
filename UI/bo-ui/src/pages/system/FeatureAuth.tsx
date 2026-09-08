import {
  ApiDataTableSWR,
  Form,
  FormField,
  FormInput,
  FormRow,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@/components';
import { customEmptyMessageThin } from '@/components/shared/datatable/customTemplate';
import { ResourceResponse } from '@/core/dto/system/resource.dto';
import resourceService from '@/core/services/system/resource.service';
import { useFeatureAuthManagement } from '@hooks/system/resource/useFeatureAuthManagement';
import { TwDivLine, TwPgContentInner } from '@/utils/tw-list-guide';
import { DataTableRowClickEvent } from 'primereact/datatable';
import React from 'react';

function Page() {
  const {
    pageTitle,
    searchParam,
    values,
    dtColumns,
    topBtns,
    selectedResource,
    handleChange,
    handleInitializeSearch,
    submitForm,
    setSelectedResource,
    handleNavigateToDetail,
  } = useFeatureAuthManagement();

  const handleRowClick = (event: DataTableRowClickEvent) => {
    const resource = event.data as ResourceResponse;
    if (resource && resource.resourceId) {
      handleNavigateToDetail(resource.resourceId);
    }
  };

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow>
              <FormField label='리소스명'>
                <FormInput
                  name='resourceNm'
                  value={values.resourceNm}
                  onChange={handleChange}
                  onKeyDown={(e) => e.key === 'Enter' && submitForm()}
                />
              </FormField>
              <FormField label='경로'>
                <FormInput
                  name='path'
                  value={values.path}
                  onChange={handleChange}
                  onKeyDown={(e) => e.key === 'Enter' && submitForm()}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            initialize={handleInitializeSearch}
            submitForm={submitForm}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTableSWR
            api={resourceService.getResourcePage}
            columns={dtColumns}
            dataKey='resourceId'
            emptyMessage={customEmptyMessageThin()}
            params={searchParam}
            selectionMode='single'
            selection={selectedResource}
            onSelectionChange={(e) => setSelectedResource(e.value)}
            onRowClick={handleRowClick}
            topBtns={topBtns}
            isPaginator
            scrollable
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  );
}

export default Page;
