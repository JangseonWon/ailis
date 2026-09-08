#!/bin/bash

# LIMS 의뢰서/동의서 문서 저장소(Gaia Cluster Object Storage, Ceph RGW) 접속 키를 등록합니다.
#
# 왜 ConfigMap(ailis-config)이 아니라 Secret 인가
#   다른 값들은 ailis-config ConfigMap 에 들어 있지만, 이 키는 환자 개인정보 문서가 들어 있는
#   버킷의 접근 자격증명입니다. ConfigMap 은 kubectl get -o yaml 로 누구나 평문으로 읽히므로
#   sap-secret / mssql-sa-secret 과 같은 Secret 방식을 씁니다.
#
# 발급 요청 시 주의
#   ARIS 는 GetObject / HeadObject 만 사용합니다. 쓰기 권한이 필요 없습니다.
#   가능하면 document/* prefix 로 제한된 읽기 전용 키를 받으십시오.
#   (버킷을 alloseq/ report/ genotype/ 등 다른 시스템과 공유하고 있어,
#    전체 권한 키를 쓰면 우리 서비스로 남의 데이터까지 읽힐 수 있습니다.)

read -p "Enter LIMS S3 access key: " S3_ACCESS_KEY
echo
read -sp "Enter LIMS S3 secret key: " S3_SECRET_KEY
echo

if [ -z "$S3_ACCESS_KEY" ] || [ -z "$S3_SECRET_KEY" ]; then
    echo "access key / secret key 는 비어 있을 수 없습니다."
    exit 1
fi

for NS in ailis-prod ailis-dev; do
    kubectl -n "$NS" delete secret lims-s3-secret --ignore-not-found
    kubectl create secret generic lims-s3-secret \
        --from-literal=access-key="$S3_ACCESS_KEY" \
        --from-literal=secret-key="$S3_SECRET_KEY" \
        --namespace="$NS"
    echo "[$NS] lims-s3-secret 생성 완료"
done

echo
echo "적용 후 req-service 를 재기동해야 값이 반영됩니다."
