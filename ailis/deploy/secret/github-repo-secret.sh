kubectl -n ailis-prod create secret generic config-ssh-key --from-file=ssh-private-key=./ailis-prod-conf-repo-key
kubectl -n ailis-dev create secret generic config-ssh-key --from-file=ssh-private-key=./ailis-prod-conf-repo-key
