#!/bin/bash

# Load Testing Script for Java Webapp
# This script generates continuous traffic to test monitoring

echo "🚀 Starting Load Test..."
echo "Target: http://localhost:8080"
echo "Duration: Continuous (Press Ctrl+C to stop)"
echo ""

# Counter for requests
count=0

# Array of sample names
names=("Alice" "Bob" "Charlie" "David" "Emma" "Frank" "Grace" "Henry" "Ivy" "Jack")

# Continuous loop
while true; do
    # Get random name from array
    random_name=${names[$RANDOM % ${#names[@]}]}
    
    # Make request
    response=$(curl -s -w "%{http_code}" "http://localhost:8080/?name=$random_name")
    http_code=${response: -3}
    
    # Increment counter
    ((count++))
    
    # Print status every 10 requests
    if [ $((count % 10)) -eq 0 ]; then
        echo "✓ Sent $count requests (Last: $random_name - HTTP $http_code)"
    fi
    
    # Random sleep between 0.1 and 0.5 seconds
    sleep_time=$(awk -v min=0.1 -v max=0.5 'BEGIN{srand(); print min+rand()*(max-min)}')
    sleep $sleep_time
done