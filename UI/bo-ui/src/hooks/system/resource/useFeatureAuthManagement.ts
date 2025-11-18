import { FormBtn } from '@/components';
import { EditorColumnProps } from '@/core/dto/shared/shared.dto';
import { ResourceResponse, ResourceSearchParam } from '@/core/dto/system/resource.dto';
import { cstmClmnRowIndex } from '@/components/shared/datatable/customTemplate';
import { usePageManagement } from '@/hooks/shared/usePageManagement';
import { useSearchForm } from '@/hooks/shared/useSearchForm';
import { useCallback, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useSystemCode } from '@/hooks/shared/useSystemCode';

const initialSearchValues: ResourceSearchParam = {
  resourceNm: '',
  path: '',
  useYn: true,
};

export const useFeatureAuthManagement = () => {
  const { pageTitle } = usePageManagement('기능 권한 관리');
  const navigate = useNavigate();
  const [selectedResource, setSelectedResource] = useState<ResourceResponse | null>(null);

  const { getSystemCodeName } = useSystemCode(['AU']);

  const { searchParam, values, handleChange, handleReset, submitForm } = useSearchForm(
    initialSearchValues,
    (submittedValues) => {
      console.log('Search submitted:', submittedValues);
    }
  );

  const dtColumns: EditorColumnProps[] = useMemo(
    () => [
      { header: 'NO', style: { width: '5%' }, body: cstmClmnRowIndex },
      { header: '리소스명', field: 'resourceNm', style: { width: '20%' }, bodyStyle: { textAlign: 'left' } },
      { header: '유형', field: 'resourceTypeCd', style: { width: '10%' } },
      { header: '경로', field: 'path', style: { width: '25%' }, bodyStyle: { textAlign: 'left' } },
      { header: '메서드', field: 'method', style: { width: '10%' } },
      {
        header: '권한',
        field: 'authCd',
        style: { width: '10%' },
        body: (rowData: ResourceResponse) => getSystemCodeName('AU', rowData.authCd),
      },
      { header: '계층', field: 'depth', style: { width: '5%' } },
      { header: '등록자', field: 'creator', style: { width: '10%' } },
      {
        header: '등록일시',
        field: 'createDtime',
        style: { width: '15%' },
        body: (rowData: ResourceResponse) => new Date(rowData.createDtime).toLocaleString(),
      },
    ],
    [getSystemCodeName]
  );

  const handleNavigateToDetail = useCallback((resourceId?: number) => {
    const path = resourceId ? `/system/ResourceDetail/${resourceId}` : '/system/ResourceDetail';
    navigate(path);
  }, [navigate]);

  const topBtns: FormBtn[] = useMemo(
    () => [
      {
        key: 'add',
        action: () => handleNavigateToDetail(),
      },
    ],
    [handleNavigateToDetail]
  );

  const handleInitializeSearch = handleReset;

  return {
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
  };
};
