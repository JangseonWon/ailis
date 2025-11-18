import { ResourceRegisterCommand, ResourceResponse, ResourceUpdateCommand } from '@/core/dto/system/resource.dto';
import { ResourceType, MethodType } from '@/core/enums/system/resource.enums';
import resourceService from '@/core/services/system/resource.service';
import { usePageManagement } from '@/hooks/shared/usePageManagement';
import { useSystemCode } from '@/hooks/shared/useSystemCode';
import { useCallback, useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';

const initialResource: Partial<ResourceResponse> = {
  resourceNm: '',
  path: '',
  resourceTypeCd: ResourceType.API,
  method: MethodType.GET,
  authCd: 'AU_BS',
  depth: 1,
  useYn: true,
};

export const useFeatureAuthDetailManagement = () => {
  const { resourceId } = useParams<{ resourceId: string }>();
  const navigate = useNavigate();
  const [pageTitle, setPageTitle] = useState('리소스 등록');
  usePageManagement(pageTitle);

  const [resource, setResource] = useState<Partial<ResourceResponse> | null>(initialResource);
  const [isLoading, setIsLoading] = useState(true);

  const { systemCodes } = useSystemCode(['AU']);

  const isEditMode = !!resourceId;

  useEffect(() => {
    if (isEditMode) {
      setPageTitle('리소스 수정');
      const fetchResource = async () => {
        try {
          setIsLoading(true);
          const response = await resourceService.getResource(Number(resourceId));
          setResource(response.data);
        } catch (error) {
          console.error('Failed to fetch resource:', error);
        } finally {
          setIsLoading(false);
        }
      };
      fetchResource();
    } else {
      setPageTitle('리소스 등록');
      setResource(initialResource);
      setIsLoading(false);
    }
  }, [resourceId, isEditMode]);

  const handleChange = useCallback((e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setResource(prev => (prev ? { ...prev, [name]: value } : null));
  }, []);

  const setFieldValue = useCallback((name: keyof ResourceResponse, value: any) => {
    setResource(prev => (prev ? { ...prev, [name]: value } : null));
  }, []);

  const handleNavigateToList = () => {
    navigate('/system/FeatureAuth');
  };

  const handleSave = async () => {
    if (!resource) return;

    try {
      if (isEditMode) {
        const command: ResourceUpdateCommand = {
          resourceNm: resource.resourceNm || '',
          resourceTypeCd: resource.resourceTypeCd as ResourceType,
          path: resource.path || '',
          depth: Number(resource.depth) || 1,
          method: resource.method || '',
          authCd: resource.authCd || '',
          useYn: resource.useYn || false,
        };
        await resourceService.updateResource(Number(resourceId), command);
        alert('리소스가 수정되었습니다.');
      } else {
        const command: ResourceRegisterCommand = {
          resourceNm: resource.resourceNm || '',
          path: resource.path || '',
          resourceTypeCd: resource.resourceTypeCd as ResourceType,
          method: resource.method || '',
          authCd: resource.authCd || '',
          depth: Number(resource.depth) || 1,
          useYn: resource.useYn,
        };
        await resourceService.createResource(command);
        alert('리소스가 등록되었습니다.');
      }
      handleNavigateToList();
    } catch (error) {
      console.error('Failed to save resource:', error);
      alert('저장에 실패했습니다.');
    }
  };

  return {
    pageTitle,
    resource,
    isLoading,
    isEditMode,
    systemCodes,
    handleChange,
    setFieldValue,
    handleSave,
    handleNavigateToList,
  };
};
