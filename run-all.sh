echo "Starting Kafka Order System..."

run_service() {
    local service_name=$1
    local port=$2

    echo "Starting $service_name on port $port..."

    if [[ "$OSTYPE" == "darwin"* ]]; then
        osascript -e "tell app \"Terminal\" to do script \"cd $(pwd)/$service_name && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=$port\""
    elif [[ "$OSTYPE" == "linux-gnu"* ]]; then
        gnome-terminal -- bash -c "cd $(pwd)/$service_name && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=$port; exec bash"
    else
        start bash -c "cd $(pwd)/$service_name && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=$port"
    fi

    sleep 5
}

echo "Building all microservices..."
for service in order-service payment-service shipping-service notification-service; do
    cd $service
    mvn clean package
    cd ..
done

echo "Starting Kafka with Docker Compose..."
docker-compose up -d

./create-topics.sh

run_service "order-service" 8081
run_service "payment-service" 8082
run_service "shipping-service" 8083
run_service "notification-service" 8084

echo "All services started!"
echo "Kafka UI: http://localhost:8080"
echo "Order Service: http://localhost:8081"
echo "Payment Service: http://localhost:8082"
echo "Shipping Service: http://localhost:8083"
echo "Notification Service: http://localhost:8084"