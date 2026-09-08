helm install nfs-redis nfs-subdir-external-provisioner/nfs-subdir-external-provisioner \
  --set nfs.server=172.19.208.203 \
  --set nfs.path=/ailis/redis-ot \
  --set storageClass.name=nfs-redis-sc

helm install nfs-kafka nfs-subdir-external-provisioner/nfs-subdir-external-provisioner \
  --set nfs.server=172.19.208.203 \
  --set nfs.path=/ailis/kafka-prod \
  --set storageClass.name=nfs-kafka-sc

helm install nfs-ailis nfs-subdir-external-provisioner/nfs-subdir-external-provisioner \
  --set nfs.server=172.19.208.203 \
  --set nfs.path=/ailis/ailis-storage \
  --set storageClass.name=nfs-ailis-sc \
  --set nfs.mountOptions[0]=nfsvers=3 \
  --set nfs.mountOptions[1]=nolock
