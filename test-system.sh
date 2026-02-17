echo "Testing Kafka Order System..."

create_test_order() {
    local user_id=$1
    local product=$2

    curl -X POST http://localhost:8081/api/orders \
        -H "Content-Type: application/json" \
        -d '{
            "userId": '"$user_id"',
            "productName": "'"$product"'",
            "quantity": 1,
            "price": 99.99
        }' | json_pp
}

echo "Creating multiple test orders..."

for i in {1..5}; do
    echo "Creating order $i..."
    create_test_order $i "Product_$i"
    echo
    sleep 1
done

echo "Test complete!"