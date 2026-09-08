helm repo add kafka-ui https://provectus.github.io/kafka-ui-charts
helm upgrade kafka-ui kafka-ui/kafka-ui --install -f kafka-ui-values.yaml -n kafka-dev
