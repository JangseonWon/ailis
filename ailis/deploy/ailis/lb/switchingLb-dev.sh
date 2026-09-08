echo "param : $1 $2 $3"
deploy=$1
while true;
do
  export replicas=$(kubectl -n ailis-dev get deployments --selector=app=${1},deploy=${2} -o json | jq '.items[0].status.replicas')
  export ready=$(kubectl -n ailis-dev get deployments --selector=app=${1},deploy=${2} -o json | jq '.items[0].status.readyReplicas')
  echo "total replicas: ${replicas}, ready replicas: ${ready}"
  if [ "$ready" -eq "$replicas" ]; then
    echo 'ready!!!'
    sed "s/REPLACE_TAG/${2}/g" ~/workspace/k8s-deploy/ailis-dev/auto-service-temp/${3}.template > ~/workspace/k8s-deploy/ailis-dev/${3}.yaml
    kubectl apply -f ~/workspace/k8s-deploy/ailis-dev/${3}.yaml
    kubectl -n ailis-dev delete deployment --selector=app=${1},deploy!=${2}
    break
  else
    sleep 1
  fi
done

