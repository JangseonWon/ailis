echo "param : $1 $2 $3 $4"
deploy=$1
while true;
do
  export replicas=$(kubectl -n ailis-${4} get deployments --selector=app=${1},deploy=${2} -o json | jq '.items[0].status.replicas')
  export ready=$(kubectl -n ailis-${4} get deployments --selector=app=${1},deploy=${2} -o json | jq '.items[0].status.readyReplicas')
  echo "total replicas: ${replicas}, ready replicas: ${ready}"
  if [ "$ready" -eq "$replicas" ]; then
    echo 'ready!!!'
    sed -e "s/REPLACE_TAG/${2}/g" -e "s/REPLACE_PROFILE/${4}/g" ~/workspace/ailis-deploy/ailis/auto-service-temp/${3}.template > ~/workspace/ailis-deploy/ailis/${4}/${3}.yaml
    kubectl apply -f ~/workspace/ailis-deploy/ailis/${4}/${3}.yaml
    kubectl -n ailis-${4} delete deployment --selector=app=${1},deploy!=${2}
    break
  else
    sleep 1
  fi
done

