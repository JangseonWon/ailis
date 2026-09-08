kubectl create namespace ailis-prod --dry-run=client -o yaml | kubectl apply -f -
kubectl create namespace ailis-dev --dry-run=client -o yaml | kubectl apply -f -
