kubectl create namespace ingress-nginx --dry-run=client -o yaml | kubectl apply -f -
