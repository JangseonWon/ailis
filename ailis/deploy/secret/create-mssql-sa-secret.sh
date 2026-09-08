#!/bin/bash

read -sp "Enter MSSQL SA password: " SA_PASSWORD
echo

# kafka-prod namespace
kubectl -n kafka-prod delete secret mssql-sa-secret --ignore-not-found
kubectl create secret generic mssql-sa-secret \
    --from-literal=password="$SA_PASSWORD" \
    --namespace=kafka-prod
