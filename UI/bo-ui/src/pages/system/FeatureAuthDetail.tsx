import {
  Form,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageFormBtns,
  PageTitle,
} from '@/components/index';
import { ResourceType, MethodType } from '@/core/enums/system/resource.enums';
import { useFeatureAuthDetailManagement } from '@hooks/system/resource/useFeatureAuthDetailManagement';
import { TwPgContentInner } from '@/utils/tw-list-guide';
import React from 'react';

function Page() {
  const {
    pageTitle,
    resource,
    isLoading,
    isEditMode,
    systemCodes,
    handleChange,
    setFieldValue,
    handleSave,
    handleDelete,
    handleNavigateToList,
  } = useFeatureAuthDetailManagement();

  const resourceTypeOptions = [
    { label: 'API', value: ResourceType.API },
    { label: 'PAGE', value: ResourceType.PAGE },
  ];

  const methodTypeOptions = Object.values(MethodType).map(type => ({ label: type, value: type }));

  if (isLoading) {
    return <div>Loading...</div>;
  }

  if (!resource) {
    return <div>Resource not found.</div>;
  }

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          <Form>
            <FormRow>
              {isEditMode && (
                <FormField label='리소스 ID'>
                  <FormInput value={resource.resourceId?.toString() || ''} disabled />
                </FormField>
              )}
              <FormField label='리소스명' required>
                <FormInput name='resourceNm' value={resource.resourceNm || ''} onChange={handleChange} />
              </FormField>
              <FormField label='유형' required>
                <FormSelect
                  name='resourceTypeCd'
                  value={resource.resourceTypeCd || ResourceType.API}
                  options={resourceTypeOptions}
                  onChange={(e) => setFieldValue('resourceTypeCd', e.value)}
                  optionLabel="label"
                />
              </FormField>
              <FormField label='경로 (Path)' required>
                <FormInput name='path' value={resource.path || ''} onChange={handleChange} />
              </FormField>
              <FormField label='메서드' required>
                <FormSelect
                  name='method'
                  value={resource.method}
                  options={methodTypeOptions}
                  onChange={(e) => setFieldValue('method', e.value)}
                  optionLabel="label"
                />
              </FormField>
              <FormField label='사용권한' required>
                <FormSelect
                  name='authCd'
                  value={(systemCodes.AU || []).find(c => c.cd === resource.authCd)}
                  options={systemCodes.AU || []}
                  onChange={(e) => setFieldValue('authCd', e.value.cd)}
                  optionLabel="cdNm"
                  dataKey="cd"
                />
              </FormField>
              <FormField label='계층 (Depth)' required>
                <FormInput
                  name='depth'
                  type='number'
                  value={(resource.depth || 1).toString()}
                  onChange={handleChange}
                />
              </FormField>
            </FormRow>
          </Form>
        </TwPgContentInner>

        <PageFormBtns
          btnsList={[
            { key: 'cancel', action: handleNavigateToList, txt: '목록' },
            ...(isEditMode ? [{ key: 'del' as const, action: handleDelete }] : []),
            { key: isEditMode ? 'edit' : 'save', action: handleSave },
          ]}
        />
      </PageContent>
    </>
  );
}

export default Page;
