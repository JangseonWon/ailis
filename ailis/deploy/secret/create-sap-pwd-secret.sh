#!/bin/bash

# SAP 비밀번호를 입력받아 sap-secret secret을 생성합니다.
read -sp "Enter SAP password: " SAP_PASSWORD
echo

# ailis-prod namespace
kubectl -n ailis-prod delete secret sap-secret --ignore-not-found
kubectl create secret generic sap-secret \
    --from-literal=sap-passwd="$SAP_PASSWORD" \
    --namespace=ailis-prod

# ailis-dev namespace
kubectl -n ailis-dev delete secret sap-secret --ignore-not-found
kubectl create secret generic sap-secret \
    --from-literal=sap-passwd="$SAP_PASSWORD" \
    --namespace=ailis-dev
