
kubectl -n ailis-prod delete secret ecr-secret
kubectl create secret docker-registry ecr-secret \
    --docker-server=https://419958373528.dkr.ecr.ap-northeast-2.amazonaws.com \
    --docker-username=AWS \
    --docker-password="`aws ecr --region=ap-northeast-2 get-authorization-token --output text --query authorizationData[].authorizationToken | base64 -d | cut -d: -f2`" \
    --docker-email="sungty@gccorp.com" \
    --namespace=ailis-prod

kubectl -n ailis-dev delete secret ecr-secret
kubectl create secret docker-registry ecr-secret \
    --docker-server=https://419958373528.dkr.ecr.ap-northeast-2.amazonaws.com \
    --docker-username=AWS \
    --docker-password="`aws ecr --region=ap-northeast-2 get-authorization-token --output text --query authorizationData[].authorizationToken | base64 -d | cut -d: -f2`" \
    --docker-email="sungty@gccorp.com" \
    --namespace=ailis-dev

kubectl -n jenkins delete secret ecr-secret
kubectl create secret docker-registry ecr-secret \
    --docker-server=https://419958373528.dkr.ecr.ap-northeast-2.amazonaws.com \
    --docker-username=AWS \
    --docker-password="`aws ecr --region=ap-northeast-2 get-authorization-token --output text --query authorizationData[].authorizationToken | base64 -d | cut -d: -f2`" \
    --docker-email="sungty@gccorp.com" \
    --namespace=jenkins

